package com.outbox.application;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Every method here takes a userId, without exception. That uniformity is the
 * point: a query with no owner filter is indistinguishable from a correct one
 * when you only have a single account, so the rule has to be structural rather
 * than remembered.
 */
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    /**
     * "join fetch a.company" avoids the N+1 problem: without it, rendering 200
     * rows fires 1 query for the applications and 200 more for company names.
     */
    @Query("""
           select a from JobApplication a
           join fetch a.company
           where a.user.id = :userId
           order by a.dateApplied desc nulls last, a.id desc
           """)
    List<JobApplication> findAllForLedger(@Param("userId") Long userId);

    @Query("""
           select a from JobApplication a
           join fetch a.company
           where a.user.id = :userId and a.tier = :tier
           order by a.dateApplied desc nulls last, a.id desc
           """)
    List<JobApplication> findByTierForLedger(@Param("userId") Long userId,
                                             @Param("tier") Tier tier);

    @Query("""
           select a from JobApplication a
           join fetch a.company
           where a.user.id = :userId and a.currentStatus in :statuses
           order by a.dateApplied desc nulls last, a.id desc
           """)
    List<JobApplication> findByStatusesForLedger(@Param("userId") Long userId,
                                                 @Param("statuses") Collection<ApplicationStatus> statuses);

    /** Owner is part of the lookup, so a guessed id returns empty rather than data. */
    @Query("""
           select a from JobApplication a
           join fetch a.company
           where a.id = :id and a.user.id = :userId
           """)
    Optional<JobApplication> findByIdForUser(@Param("id") Long id, @Param("userId") Long userId);

    long countByUserIdAndCurrentStatusIn(Long userId, Collection<ApplicationStatus> statuses);

    long countByUserIdAndDateAppliedGreaterThanEqual(Long userId, LocalDate from);
}
