package com.crimevault.crimevault.repository;

import com.crimevault.crimevault.model.Evidence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EvidenceRepository extends JpaRepository<Evidence, Long>, JpaSpecificationExecutor<Evidence> {
    List<Evidence> findByAssociatedCrimeCaseId(Long caseId);
    List<Evidence> findByType(String type);
}

