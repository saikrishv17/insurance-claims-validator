package com.saikrishv.claims.validation;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class Finding {

    @Column(name = "rule_code", nullable = false, length = 40)
    private String rule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Severity severity;

    @Column(nullable = false, length = 300)
    private String message;

    protected Finding() {
    }

    public Finding(String rule, Severity severity, String message) {
        this.rule = rule;
        this.severity = severity;
        this.message = message;
    }

    public static Finding error(String rule, String message) {
        return new Finding(rule, Severity.ERROR, message);
    }

    public static Finding warning(String rule, String message) {
        return new Finding(rule, Severity.WARNING, message);
    }

    public String getRule() {
        return rule;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Finding f
                && rule.equals(f.rule) && severity == f.severity && message.equals(f.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rule, severity, message);
    }

    @Override
    public String toString() {
        return severity + " " + rule + ": " + message;
    }
}
