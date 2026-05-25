package com.complisutra.rcsa.repository;

import com.complisutra.rcsa.entity.RcsaResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RcsaResultRepository
        extends JpaRepository<RcsaResult, Long> {

}
