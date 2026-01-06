package com.complisutra.OrganizationEntity.app.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.complisutra.OrganizationEntity.app.domain.entity.OrgEntityCirculars;

public interface OrgEntityCircularsRepository extends JpaRepository<OrgEntityCirculars, Integer> {
	
	@Query(value = "SELECT * FROM orgnetity_circulars "
			+ "WHERE id=:orgCircularId",
			nativeQuery = true)
	Optional<OrgEntityCirculars> findByCircularId(Integer orgCircularId);
	
	@Query(value = "SELECT * FROM orgnetity_circulars "
			+ "WHERE circular_title=:circularTitle",
			nativeQuery = true)
	Optional<OrgEntityCirculars> findByCircularName(String circularTitle);
	
	@Query(value = "SELECT * FROM orgnetity_circulars "
            + "WHERE id = (SELECT MAX(id) FROM orgnetity_circulars WHERE year_id = :yearId AND org_id = :orgId)", 
            nativeQuery = true)
Optional<OrgEntityCirculars> fetchByyearIdAndorgId(Integer orgId,Integer yearId);
	
	@Query(value = "SELECT * FROM orgnetity_circulars "
			+ "WHERE year_id=:yearId AND org_id=:orgId",
			nativeQuery = true)
	List<OrgEntityCirculars> findByYearIdAndOrgId(Integer yearId,Integer orgId);
	
	@Query(value = "SELECT * FROM orgnetity_circulars "
			+ "WHERE circular_number=:circularId AND org_id=:orgId",
			nativeQuery = true)
	List<OrgEntityCirculars> findByCircularNumberAndOrgId(String circularId, Integer orgId);
	
	@Query(value = "SELECT * FROM orgnetity_circulars "
			+ "WHERE main_circular=:mainCir",
			nativeQuery = true)
	Optional<OrgEntityCirculars> findByMainCircular(Integer mainCir);
	

}
