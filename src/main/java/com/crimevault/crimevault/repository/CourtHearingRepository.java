package com.crimevault.crimevault.repository;

import com.crimevault.crimevault.model.CourtHearing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CourtHearingRepository extends JpaRepository<CourtHearing, Long>, JpaSpecificationExecutor<CourtHearing> {
    List<CourtHearing> findByCrimeCaseId(Long caseId);
    List<CourtHearing> findByStatus(String status);
}

