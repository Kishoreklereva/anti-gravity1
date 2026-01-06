package com.complisutra.process.app.domain.repository;

import com.complisutra.process.app.domain.entity.Process;
import com.complisutra.process.app.domain.entity.SubProcess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubProcessRepository extends JpaRepository<SubProcess,Integer> {

    Optional<SubProcess> findBySubProcessNameAndIsActive(String subProcessName,boolean isActive);

    @Query(value = "SELECT * FROM sub_process " +
            "WHERE is_active = :isActive " +
            "AND (:subProcessName IS NULL OR process_name = :subProcessName) " ,
            nativeQuery = true)
    Optional<List<Process>> findByIsActiveAndSubProcessName(boolean isActive, String subProcessName);


    List<SubProcess> findByProcessID(int processID);
    @Query(value = "SELECT * FROM sub_process " +
            "WHERE is_active = :isActive " +
            "AND (:processID IS NULL OR process_id = :processID) " ,
            nativeQuery = true)
    List<SubProcess> findByProcessIDAndIsActive(int processID,boolean isActive);
}
