package com.saikrishv.claims.claim;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService service;

    public ClaimController(ClaimService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClaimResponse> list(@RequestParam(required = false) ClaimStatus status) {
        return service.list(status);
    }

    @GetMapping("/{id}")
    public ClaimResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submit(@Valid @RequestBody ClaimRequest request) {
        return service.submit(request);
    }

    @PostMapping("/{id}/review")
    public ClaimResponse review(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return service.review(id, request);
    }
}
