package com.complisutra.parentorganisation.app.domain.repository;

import com.complisutra.parentorganisation.app.domain.entity.ParentOrganisation;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author payal bopche
 */


@Repository
public interface ParentOrganisationRepository extends JpaRepository<ParentOrganisation, Integer> {
    Optional<ParentOrganisation> findByOrganisationNameAndIsActive(String organisationName, boolean isActive);

    @Query(value = "SELECT * FROM parent_organisation " +
            "WHERE is_active = :isActive " +
            "AND (:organisationName IS NULL OR organisation_name like :organisationName% ) " ,
            nativeQuery = true)
    Optional<List<ParentOrganisation>> findByIsActiveAndOrganisationName(boolean isActive, @Param("organisationName") String organisationName, Pageable pageable);
}
