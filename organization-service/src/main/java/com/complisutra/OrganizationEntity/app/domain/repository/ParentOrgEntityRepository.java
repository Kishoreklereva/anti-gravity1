package com.complisutra.OrganizationEntity.app.domain.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.complisutra.OrganizationEntity.app.domain.entity.ParentOrgEntity;

import java.util.List;

	@Repository
	public interface ParentOrgEntityRepository extends JpaRepository<ParentOrgEntity, Integer> {

	    // Custom query to find all entities by parentOrgId
	    List<ParentOrgEntity> findByParentOrgId(Integer parentOrgId);
	    
	    @Modifying
	    @Query("DELETE FROM ParentOrgEntity p WHERE p.parentOrgId = :parentOrgId AND p.entityId IN :entityIds")
	    @Transactional
	    void deleteByParentOrgIdAndEntityIdIn(Integer parentOrgId, List<Integer> entityIds);

	}

