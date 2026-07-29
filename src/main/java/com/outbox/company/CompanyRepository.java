package com.outbox.company;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    /** Scoped to the owner: two users may each have their own "Acme". */
    Optional<Company> findByUserIdAndNameIgnoreCase(Long userId, String name);
}
