package com.crimevault.crimevault.repository;

import com.crimevault.crimevault.model.Victim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VictimRepository extends JpaRepository<Victim, Long>, JpaSpecificationExecutor<Victim> {
    List<Victim> findByNameContainingIgnoreCase(String name);
}

