
package com.tokenledger.usage.repository;

import com.tokenledger.usage.entity.AIUsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AIUsageRepository
        extends JpaRepository<AIUsageRecord, Long> {

    List<AIUsageRecord> findByOrganizationId(Long organizationId);

    List<AIUsageRecord> findByApiKeyId(Long apiKeyId);
}
