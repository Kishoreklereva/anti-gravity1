package com.complisutra.circularentity.app.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.complisutra.circularentity.app.domain.entity.CircularType;
import com.complisutra.circularentity.app.domain.entity.EntityOption;

public interface CircularTypeRepository extends JpaRepository<CircularType, Integer> {
	 @Query(value = "SELECT * FROM circular_types  " +
	            "WHERE entity_id =:id",
	            nativeQuery = true)
    boolean existsByCircularTypeId(int id);
	 
	 @Query(value = "SELECT * FROM circular_types  " +
	            "WHERE entity_name =:entityName",
	            nativeQuery = true)
	 List<CircularType> findByName(String entityName);
	 
	 @Query(value = "SELECT * FROM circular_types  " +
	            "WHERE entity_name =:entityName",
	            nativeQuery = true)
	 Optional<CircularType> findByEntityName(String entityName);
	 
	
}
