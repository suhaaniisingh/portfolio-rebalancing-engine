package com.portfolio.engine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** A compliance violation as recorded in the audit log. Stored in its own table, owned by an AuditEntry. */
@Embeddable
public class AuditViolation {

    @Column(nullable = false, updatable = false)
    private String ruleName;

    @Column(nullable = false, updatable = false, length = 500)
    private String message;

    protected AuditViolation() {
        // required by JPA
    }

    public AuditViolation(String ruleName, String message) {
        this.ruleName = ruleName;
        this.message = message;
    }

    public String getRuleName() {
        return ruleName;
    }

    public String getMessage() {
        return message;
    }
}
