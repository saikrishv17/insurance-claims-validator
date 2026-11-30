package com.saikrishv.claims.claim;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(@NotNull ClaimStatus decision, @Size(max = 500) String note) {
}
