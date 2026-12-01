package com.tokenledger.apikey.entity;

import com.tokenledger.tenant.entity.Organization;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "api_keys")
public class ApiKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String keyHash;

    @Column(nullable = false, length = 12)
    private String keyPrefix;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApiKeyEnvironment environment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApiKeyStatus status;

    @Column(nullable = false)
    private Integer requestsPerMinute;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant expiresAt;

    private Instant revokedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    protected ApiKey() {
    }

    public ApiKey(
        String keyHash,
        String keyPrefix,
        String name,
        ApiKeyEnvironment environment,
        Integer requestsPerMinute,
        Instant expiresAt,
        Organization organization) {

    this.keyHash = keyHash;
    this.keyPrefix = keyPrefix;
    this.name = name;
    this.environment = environment;
    this.requestsPerMinute = requestsPerMinute;
    this.expiresAt = expiresAt;
    this.organization = organization;
    this.status = ApiKeyStatus.ACTIVE;
}
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getKeyHash() {
        return keyHash;
    }

    public String getKeyPrefix() {
        return keyPrefix;
    }

    public String getName() {
        return name;
    }

    public ApiKeyEnvironment getEnvironment() {
        return environment;
    }

    public ApiKeyStatus getStatus() {
        return status;
    }

    public Integer getRequestsPerMinute() {
        return requestsPerMinute;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void revoke() {
        this.status = ApiKeyStatus.REVOKED;
        this.revokedAt = Instant.now();
    }
    public void expire() {
    this.status = ApiKeyStatus.EXPIRED;
}
    public boolean isExpired() {
    return expiresAt != null && !expiresAt.isAfter(Instant.now());
}
}