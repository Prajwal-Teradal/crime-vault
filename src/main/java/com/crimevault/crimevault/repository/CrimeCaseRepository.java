package com.crimevault.crimevault.repository;

import com.crimevault.crimevault.model.CrimeCase;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CrimeCaseRepository extends JpaRepository<CrimeCase, Long>, JpaSpecificationExecutor<CrimeCase> {
    List<CrimeCase> findByTitleContainingIgnoreCase(String title);
    List<CrimeCase> findByStatus(String status);
    List<CrimeCase> findByCrimeTypeContainingIgnoreCase(String crimeType);

    @EntityGraph(attributePaths = {"assignedPoliceOfficer", "associatedCriminals", "victims", "courtHearings", "evidence"})
    Optional<CrimeCase> findWithDetailsById(Long id);
}

