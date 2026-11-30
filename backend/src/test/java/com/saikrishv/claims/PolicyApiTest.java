package com.saikrishv.claims;

import static org.hamcrest.Matchers.hasItem;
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
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PolicyApiTest {

    @Autowired
    MockMvc mvc;

    static final String NEW_POLICY = """
            {"policyNumber": "pol-2001", "holderName": "Ana Silva", "startDate": "2026-01-01",
             "endDate": "2026-12-31", "coverageLimit": 25000}
            """;

    @Test
    void listsSeededPolicies() throws Exception {
        mvc.perform(get("/api/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].policyNumber", hasItem("POL-1001")));
    }

    @Test
    void createsPolicyAndRejectsDuplicates() throws Exception {
        mvc.perform(post("/api/policies").contentType(MediaType.APPLICATION_JSON).content(NEW_POLICY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.policyNumber").value("POL-2001"))
                .andExpect(jsonPath("$.remainingCoverage").value(25000));

        mvc.perform(post("/api/policies").contentType(MediaType.APPLICATION_JSON).content(NEW_POLICY))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsEndDateBeforeStartDate() throws Exception {
        String body = NEW_POLICY.replace("2026-12-31", "2025-12-31");
        mvc.perform(post("/api/policies").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownPolicyIs404() throws Exception {
        mvc.perform(get("/api/policies/NOPE")).andExpect(status().isNotFound());
    }
}
