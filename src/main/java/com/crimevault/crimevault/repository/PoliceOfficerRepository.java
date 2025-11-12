package com.crimevault.crimevault.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.crimevault.crimevault.model.PoliceOfficer;

public interface PoliceOfficerRepository extends JpaRepository<PoliceOfficer, Long>, JpaSpecificationExecutor<PoliceOfficer> {
}
