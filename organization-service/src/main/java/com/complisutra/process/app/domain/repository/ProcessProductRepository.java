package com.complisutra.process.app.domain.repository;


import com.complisutra.process.app.domain.entity.ProcessProductMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ProcessProductRepository extends JpaRepository<ProcessProductMapping,Integer> {

    List<ProcessProductMapping> findByProcessID(int processID);
    @Modifying
    @Query("delete from ProcessProductMapping u where u.processID = ?1")
    @Transactional
    void deleteProductByProcessID(int processID);

    @Modifying
    @Query("delete from ProcessProductMapping u where u.circularID = ?1")
    @Transactional
    void deleteProductByCircularID(int circularID);

    List<ProcessProductMapping> findByCircularID(int circularID);

}
