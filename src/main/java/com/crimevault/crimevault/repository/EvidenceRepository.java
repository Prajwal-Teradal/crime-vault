package com.crimevault.crimevault.repository;

import com.crimevault.crimevault.model.Evidence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EvidenceRepository extends JpaRepository<Evidence, Long> {
    List<Evidence> findByAssociatedCrimeCaseId(Long caseId);
    List<Evidence> findByType(String type);
}

