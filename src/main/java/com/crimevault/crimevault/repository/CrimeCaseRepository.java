package com.crimevault.crimevault.repository;

import com.crimevault.crimevault.model.CrimeCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CrimeCaseRepository extends JpaRepository<CrimeCase, Long> {
    List<CrimeCase> findByTitleContainingIgnoreCase(String title);
    List<CrimeCase> findByStatus(String status);
    List<CrimeCase> findByCrimeTypeContainingIgnoreCase(String crimeType);
}

