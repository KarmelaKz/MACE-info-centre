package com.mace.info_centre.Stats;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatsRepository extends JpaRepository<Stats, Long> {
    long countByIsAdminVisitFalse();
    long countByIsAdminVisitTrue();
    Optional<Stats> findFirstByIpAddressOrderByVisitTimeStampDesc(String ipAddress);
}
