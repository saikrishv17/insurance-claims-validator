package com.saikrishv.claims.claim;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest(properties = "app.today=2026-06-01")
@AutoConfigureMockMvc
@Transactional
class ClaimApiTest {

    @Autowired
    MockMvc mvc;

    ResultActions submit(String policy, String date, String amount) throws Exception {
        String body = """
                {"policyNumber": "%s", "claimantName": "Test Claimant",
                 "serviceDate": "%s", "amount": %s, "description": "Office visit"}
                """.formatted(policy, date, amount);
        return mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    long idOf(ResultActions result) throws Exception {
        Number id = JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    ResultActions review(long id, String decision) throws Exception {
        return mvc.perform(post("/api/claims/{id}/review", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"decision\": \"" + decision + "\", \"note\": \"checked receipts\"}"));
    }

    @Test
    void cleanClaimIsApproved() throws Exception {
        submit("POL-1001", "2026-05-01", "1200.00")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.policyNumber").value("POL-1001"))
                .andExpect(jsonPath("$.findings", hasSize(0)));
    }

    @Test
    void inactivePolicyIsRejected() throws Exception {
        submit("POL-1004", "2025-06-15", "300")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.findings[*].rule", hasItem("POLICY_INACTIVE")));
    }

    @Test
    void futureAndOutOfCoverageDatesAreRejected() throws Exception {
        submit("POL-1001", "2026-07-01", "100")
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.findings[*].rule", hasItem("FUTURE_SERVICE_DATE")));
        submit("POL-1003", "2026-02-01", "100")
                .andExpect(jsonPath("$.findings[*].rule", hasItem("OUTSIDE_COVERAGE")));
    }

    @Test
    void highAmountGoesToReviewAndCanBeApprovedOnce() throws Exception {
        ResultActions created = submit("POL-1001", "2026-05-10", "7500.00")
                .andExpect(jsonPath("$.status").value("NEEDS_REVIEW"))
                .andExpect(jsonPath("$.findings[0].rule").value("HIGH_AMOUNT"));
        long id = idOf(created);

        review(id, "APPROVED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.reviewerNote").value("checked receipts"));

        review(id, "REJECTED").andExpect(status().isConflict());
    }

    @Test
    void repeatedClaimIsFlaggedAsDuplicate() throws Exception {
        submit("POL-1002", "2026-04-02", "250.00").andExpect(jsonPath("$.status").value("APPROVED"));
        submit("POL-1002", "2026-04-02", "250")
                .andExpect(jsonPath("$.status").value("NEEDS_REVIEW"))
                .andExpect(jsonPath("$.findings[*].rule", hasItem("POSSIBLE_DUPLICATE")));
    }

    @Test
    void amountOverRemainingCoverageIsRejected() throws Exception {
        submit("POL-1003", "2026-04-01", "4000").andExpect(jsonPath("$.status").value("APPROVED"));
        submit("POL-1003", "2026-04-02", "4000").andExpect(jsonPath("$.status").value("APPROVED"));
        submit("POL-1003", "2026-04-03", "4000").andExpect(jsonPath("$.status").value("APPROVED"));
        submit("POL-1003", "2026-04-04", "4000")
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.findings[*].rule", hasItem("COVERAGE_LIMIT")));

        mvc.perform(get("/api/policies/POL-1003"))
                .andExpect(jsonPath("$.remainingCoverage").value(3000.00));
    }

    @Test
    void listCanFilterByStatus() throws Exception {
        submit("POL-1001", "2026-05-01", "100");
        submit("POL-1004", "2025-06-15", "100");

        mvc.perform(get("/api/claims").param("status", "REJECTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].policyNumber").value("POL-1004"));
        mvc.perform(get("/api/claims")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void invalidInputReturnsFieldErrors() throws Exception {
        mvc.perform(post("/api/claims").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"policyNumber\": \"POL-1001\", \"claimantName\": \"\", \"amount\": -5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.claimantName").exists())
                .andExpect(jsonPath("$.fieldErrors.serviceDate").exists())
                .andExpect(jsonPath("$.fieldErrors.amount").exists());
    }

    @Test
    void unknownPolicyAndClaimAreHandled() throws Exception {
        submit("POL-9999", "2026-05-01", "100").andExpect(status().isBadRequest());
        mvc.perform(get("/api/claims/9999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/claims").param("status", "BOGUS")).andExpect(status().isBadRequest());
    }
}
