package com.complisutra.circularentity.app.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.complisutra.circularentity.app.domain.entity.EntityOption;



public interface EntityOptionRepository extends JpaRepository<EntityOption, Integer> {

	 @Query(value = "SELECT * FROM entity_options WHERE entity_id = :entityId  " +
			 "ORDER BY CASE WHEN option_id = 1 THEN 0 ELSE 1 END, option_id ASC",
	            nativeQuery = true)
	List<EntityOption> findFilteredAndSorted(Integer entityId);

	 
	 @Query(value = "SELECT * FROM entity_options "+
	                 "WHERE option_id =:optionId",
	                 nativeQuery = true)
	 Optional<EntityOption> findById(Integer optionId);
	 
	 @Query(value = "SELECT * FROM entity_options  " +
	            "WHERE entity_id =:circularTypeId AND option_name=:optionName",
	            nativeQuery = true)
	 List<EntityOption> findByCircularTypeAndOptionName(Integer circularTypeId, String optionName);
	 
	 @Query(value = "SELECT * FROM entity_options  " +
	            "WHERE option_name=:optionName",
	            nativeQuery = true)
      Optional<EntityOption> findByEntityName(String optionName);

	 @Query(value = "SELECT * FROM entity_options  " +
	            "WHERE option_name=:optionName AND entity_id = :entityId",
	            nativeQuery = true)
   Optional<EntityOption> findByEntityNameAndEntity(String optionName,int entityId);
	 
	 Optional<EntityOption> findByOptionName(String optionName);
}
