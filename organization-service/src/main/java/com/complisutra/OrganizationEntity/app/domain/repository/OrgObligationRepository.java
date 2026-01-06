package com.complisutra.OrganizationEntity.app.domain.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.complisutra.OrganizationEntity.app.domain.entity.OrgObligation;

public interface OrgObligationRepository extends JpaRepository<OrgObligation, Integer> {
	
	    @Query(value = "SELECT * FROM org_obligation "
	    		+ "WHERE org_circular_id=:circularId AND obligation_title=:obligationTitle",
	    		nativeQuery = true)
	    List<OrgObligation> findByCircularIdAndObligationTitle(Integer circularId, String obligationTitle);
	    
	    @Query(value = "SELECT * FROM org_obligation "
	    		+ "WHERE org_circular_id=:circularId",
	    		nativeQuery = true)
	    List<OrgObligation> findByCircularId(Integer circularId);
	    
	    @Query(value = "SELECT * FROM org_obligation "
	    		+ "WHERE obligation_title=:obligationTitle",
	    		nativeQuery = true)
	    List<OrgObligation> findByObligationTitle(String obligationTitle);
	    
	    @Query(value = "SELECT status, COUNT(*) as count "
	            + "FROM org_obligation "
	            + "WHERE org_circular_id = :id "
	            + "GROUP BY status",
	            nativeQuery = true)
	    List<Object[]> countObligationsByStatus(Integer id);
	    
//	    @Query(value = "SELECT * FROM org_obligation "
//	    		+ "WHERE org_circular_id=:id AND obligation=:obligation",
//	    		nativeQuery = true)
//	    OrgObligation findByEntityCircularAndObligation(Integer id,String obligation);
	    
	    
	    @Query(value = "SELECT * FROM org_obligation "
	             + "WHERE org_circular_id=:id AND obligation=:obligation",
	             nativeQuery = true)
	List<OrgObligation> findByEntityCircularAndObligation(Integer id, String obligation);



}
