
package com.tokenledger.usage.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;

@Entity
@Table(name = "ai_usage_records")
public class AIUsageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long organizationId;

    @Column(nullable = false)
    private Long apiKeyId;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(nullable = false)
    private Integer promptTokens;

    @Column(nullable = false)
    private Integer completionTokens;

    @Column(nullable = false)
    private Integer totalTokens;

    @Column(nullable = false, precision = 20, scale = 12)
    private BigDecimal cost;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected AIUsageRecord() {
    }

    public AIUsageRecord(
        Long organizationId,
        Long apiKeyId,
        String model,
        Integer promptTokens,
        Integer completionTokens,
        Integer totalTokens,
        BigDecimal cost
) {
    this.organizationId = organizationId;
    this.apiKeyId = apiKeyId;
    this.model = model;
    this.promptTokens = promptTokens;
    this.completionTokens = completionTokens;
    this.totalTokens = totalTokens;
    this.cost = cost;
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

    public Long getApiKeyId() {
        return apiKeyId;
    }

    public String getModel() {
        return model;
    }

    public Integer getPromptTokens() {
        return promptTokens;
    }

    public Integer getCompletionTokens() {
        return completionTokens;
    }

    public Integer getTotalTokens() {
        return totalTokens;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
    public BigDecimal getCost() {
    return cost;
}
}
