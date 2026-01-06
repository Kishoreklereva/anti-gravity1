package com.complisutra.circularentity.app.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.complisutra.circularentity.app.domain.entity.EntityCircular;

public interface EntityCircularRepository extends JpaRepository<EntityCircular, Integer> {
	
	@Query(value = "SELECT * FROM entity_circulers "
			+ "WHERE year_id =:year AND circular_name=:circularName",
			nativeQuery = true)
	List<EntityCircular>fetchByyearIdAndCircularName(Integer year, String circularName);
	
	@Query(value = "SELECT * FROM entity_circulers "
			+ "WHERE year_id =:year",
			nativeQuery = true)
	List<EntityCircular>fetchByyearId(Integer year);
	
	@Query(value = "SELECT * FROM entity_circulers "
			+ "WHERE circular_id =:circularId",
			nativeQuery = true)
	Optional<EntityCircular> findById(Integer circularId);

	
//	@Query(value = "SELECT ec.*, o.*, y.year AS year, ct.entity_name AS entityName, eo.option_name AS optionName " +
//            "FROM entity_circulers ec " +
//            "JOIN years y ON ec.year_id = y.year_id " +
//            "JOIN entity_options eo ON y.option_id = eo.option_id " +
//            "JOIN circular_types ct ON eo.entity_id = ct.entity_id " +
//            "LEFT JOIN obligations o ON ec.circular_id = o.circular_id " +
//            "WHERE y.year_id = :yearId",
//    nativeQuery = true)
//List<EntityCircular> findCircularByYear(Integer yearId);
	
//	@Query(value = "SELECT " +
//	        "ec.circular_id AS ec_circular_id, ec.circular_name AS ec_circular_name, ec.file_name AS ec_file_name, " +
//	        "ec.status AS ec_status, ec.circular_date AS ec_circular_date, ec.description AS ec_description, " +
//	        "ec.mandate_date AS ec_mandate_date, ec.url AS ec_url, ec.circular_number AS ec_circular_number, " +
//	        "ec.cross_linkage AS ec_cross_linkage, ec.stored_filename AS ec_stored_filename, " +
//	        "o.obligation_id AS o_obligation_id, o.risk_description AS o_risk_description, " +
//	        "o.obligation AS o_obligation, o.regulatory_risk AS o_regulatory_risk, " +
//	        "o.date_of_circular AS o_date_of_circular, o.cross_linkage_reference AS o_cross_linkage_reference, " +
//	        "o.cross_linkage_circular_number AS o_cross_linkage_circular_number, o.suggestive_controls AS o_suggestive_controls, " +
//	        "o.circulars_compliance_date AS o_circulars_compliance_date, " +
//	        "y.year AS y_year, ct.entity_name AS ct_entity_name, eo.option_name AS eo_option_name " +
//	        "FROM entity_circulers ec " +
//	        "JOIN years y ON ec.year_id = y.year_id " +
//	        "JOIN entity_options eo ON y.option_id = eo.option_id " +
//	        "JOIN circular_types ct ON eo.entity_id = ct.entity_id " +
//	        "LEFT JOIN obligations o ON ec.circular_id = o.circular_id " +
//	        "WHERE y.year_id = :yearId",
//	        nativeQuery = true)
//	List<Object[]> findCircularByYear(Integer yearId);

	
	@Query(value = "SELECT ec.circular_id, ec.year_id, ec.circular_name, ec.status, " +
            "ec.circular_date, ec.description, ec.mandate_date, ec.url, ec.circular_number, " +
            "ec.file_name, ec.stored_filename, ec.created_at, ec.updated_at, " +
            "o.obligation_id, o.risk_description, o.obligation, o.regulatory_risk, " +
            "o.cross_linkage_reference, o.cross_linkage_circular_number, " +
            "o.suggestive_controls, o.circulars_compliance_date, y.year, ct.entity_name, eo.option_name " +
            "FROM entity_circulers ec " +
            "JOIN years y ON ec.year_id = y.year_id " +
            "JOIN entity_options eo ON y.option_id = eo.option_id " +
            "JOIN circular_types ct ON eo.entity_id = ct.entity_id " +
            "LEFT JOIN obligations o ON ec.circular_id = o.circular_id " +
            "WHERE y.year_id = :yearId",
    nativeQuery = true)
List<Object[]> findCircularByYear(Integer yearId);

@Query(value = "SELECT ec.circular_id, ec.year_id, ec.circular_name, ec.status, " +
        "ec.circular_date, ec.description, ec.mandate_date, ec.url, ec.circular_number, " +
        "ec.file_name, ec.stored_filename, ec.created_at, ec.updated_at, " +
        "o.obligation_id, o.risk_description, o.obligation, o.regulatory_risk, " +
        "o.cross_linkage_reference, o.cross_linkage_circular_number, " +
        "o.suggestive_controls, o.circulars_compliance_date, y.year, ct.entity_name, eo.option_name " +
        "FROM entity_circulers ec " +
        "JOIN years y ON ec.year_id = y.year_id " +
        "JOIN entity_options eo ON y.option_id = eo.option_id " +
        "JOIN circular_types ct ON eo.entity_id = ct.entity_id " +
        "LEFT JOIN obligations o ON ec.circular_id = o.circular_id " +
        "WHERE y.year_id = :yearId " +
        "AND ec.circular_id > ( " +
        "    SELECT ec2.circular_id " +
        "    FROM entity_circulers ec2 " +
        "    WHERE ec2.year_id = :yearId AND ec2.file_name = :fileName " +
        ")",
nativeQuery = true)
List<Object[]> findNextCircularByYearIdAndFileName(Integer yearId, String fileName);

@Query(value = "SELECT * FROM entity_circulers "
		+ "WHERE circular_number =:circularNumber",
		nativeQuery = true)
Optional<EntityCircular>findByCircularNumber(String circularNumber);

@Query(value = "SELECT EXISTS (SELECT 1 FROM entity_circulers WHERE url = :url)", nativeQuery = true)
Integer existsByUrl(String url);


}
