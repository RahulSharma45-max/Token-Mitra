
package com.tokenledger.usage.repository;

import com.tokenledger.usage.entity.AIUsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.time.Instant;

public interface AIUsageRepository
        extends JpaRepository<AIUsageRecord, Long> {

    List<AIUsageRecord> findByOrganizationId(Long organizationId);

    List<AIUsageRecord> findByApiKeyId(Long apiKeyId);
    @Query("""
    SELECT COALESCE(SUM(u.promptTokens), 0)
    FROM AIUsageRecord u
    WHERE u.organizationId = :organizationId
""")
Long sumPromptTokensByOrganizationId(
        @Param("organizationId") Long organizationId
);

@Query("""
    SELECT COALESCE(SUM(u.completionTokens), 0)
    FROM AIUsageRecord u
    WHERE u.organizationId = :organizationId
""")
Long sumCompletionTokensByOrganizationId(
        @Param("organizationId") Long organizationId
);

@Query("""
    SELECT COALESCE(SUM(u.totalTokens), 0)
    FROM AIUsageRecord u
    WHERE u.organizationId = :organizationId
""")
Long sumTotalTokensByOrganizationId(
        @Param("organizationId") Long organizationId
);
@Query("""
    SELECT COUNT(u)
    FROM AIUsageRecord u
    WHERE u.organizationId = :organizationId
""")
Long countRequestsByOrganizationId(
        @Param("organizationId") Long organizationId
);
@Query("""
    SELECT u.model AS model,
           COUNT(u) AS totalRequests,
           SUM(u.totalTokens) AS totalTokens,
           COALESCE(SUM(u.cost), 0) AS totalCost
    FROM AIUsageRecord u
    WHERE u.organizationId = :organizationId
    GROUP BY u.model
""")
List<Map<String, Object>> getUsageGroupedByModel(
        @Param("organizationId") Long organizationId
);
@Query("""
    SELECT COALESCE(SUM(u.cost), 0)
    FROM AIUsageRecord u
    WHERE u.organizationId = :organizationId
""")
BigDecimal sumCostByOrganizationId(
        @Param("organizationId") Long organizationId
);
@Query("""
    SELECT COALESCE(SUM(u.cost), 0)
    FROM AIUsageRecord u
    WHERE u.organizationId = :organizationId
      AND u.createdAt >= :start
      AND u.createdAt < :end
""")
BigDecimal sumCostByOrganizationIdAndDateRange(
        @Param("organizationId") Long organizationId,
        @Param("start") Instant start,
        @Param("end") Instant end
);
}
