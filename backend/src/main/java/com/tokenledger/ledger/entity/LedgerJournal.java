
package com.tokenledger.ledger.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "ledger_journals",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_ledger_journal_reference",
            columnNames = {"organization_id", "reference_id"}
        )
    }
)
public class LedgerJournal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "reference_id", nullable = false, length = 150)
    private String referenceId;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected LedgerJournal() {}

    public LedgerJournal(
            Long organizationId,
            String referenceId,
            String description
    ) {
        this.organizationId = organizationId;
        this.referenceId = referenceId;
        this.description = description;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
