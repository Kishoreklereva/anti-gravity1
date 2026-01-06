package com.complisutra.circular.app.domain.repository;

import com.complisutra.circular.app.domain.entity.Regulation;
import com.complisutra.process.app.domain.entity.SubProcess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IRegulationRepository extends JpaRepository<Regulation, Integer> {


    @Query(value = "SELECT * FROM regulation  " +
            "WHERE circular_id =:circularID and is_active=TRUE",
            nativeQuery = true)
    List<Regulation> findRegulationsByCircularID(int circularID);

    List<Regulation> findByCircularID(int circularID);

    @Modifying(clearAutomatically = true)
    @Query("update Regulation r set r.isActive=FALSE where r.circularID=:id")
    int inActiveRegulationUsingCircularID(int id);

}
