package com.saikrishv.claims.validation;

import java.util.Optional;

public interface ClaimRule {

    Optional<Finding> check(ClaimSubmission submission);
}
