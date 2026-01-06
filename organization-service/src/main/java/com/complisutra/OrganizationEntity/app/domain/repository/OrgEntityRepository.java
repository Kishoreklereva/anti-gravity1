package com.complisutra.OrganizationEntity.app.domain.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.complisutra.OrganizationEntity.app.domain.entity.OrgEntity;

@Repository
public interface OrgEntityRepository extends JpaRepository<OrgEntity, Integer> {
    // Find all OrgEntities by OrgId
    List<OrgEntity> findByOrgId(Integer orgId);
    

    @Modifying
    @Query("DELETE FROM OrgEntity o WHERE o.orgId IN :orgId AND o.entityId IN :entityIds")
    @Transactional
    void deleteByOrgEntityById(List<Integer> entityIds,List<Integer> orgId);
    
    @Modifying
    @Query("DELETE FROM OrgEntity o WHERE o.orgId =:orgId AND o.entityId IN :entityIds")
    @Transactional
    void deleteByOrgEntityByoneId(List<Integer> entityIds,Integer orgId);

    @Modifying
    @Query("DELETE FROM OrgEntity o WHERE o.orgId =:orgId")
    @Transactional
    void deleteByOrgEntityByorgId(Integer orgId);
}
