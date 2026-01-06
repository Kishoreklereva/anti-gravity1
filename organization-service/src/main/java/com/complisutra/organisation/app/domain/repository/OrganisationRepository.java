package com.complisutra.organisation.app.domain.repository;

import com.complisutra.organisation.app.domain.entity.Organisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganisationRepository extends JpaRepository<Organisation, Integer> {

    @Query(value = "SELECT * FROM organisation " +
            "WHERE (:organisationType IS NULL OR organisation_type = :organisationType) " +
            "AND (:organisationName IS NULL OR organisation_name like :organisationName%) "+
            "  AND (:parentOrganisationID IS NULL OR parent_organisation_id = :parentOrganisationID)",
    nativeQuery = true)
    List<Organisation> findByIsActiveAndOrganisationType(String organisationType, String organisationName,Integer parentOrganisationID);

    @Query("SELECT o FROM Organisation o WHERE o.organisationID IN (:organisationIds) AND (:organisationName IS NULL OR organisationName like :organisationName%) ")
    List<Organisation> findByIdsAndNameFilter(Integer[] organisationIds,String organisationName);
    @Query(value = "SELECT up.user_id, up.organisation_id " +
            "FROM user_profile up " +
            "JOIN organisation o ON up.organisation_id = o.organisation_id AND o.organisation_type = 'organisation' " +
            "WHERE up.is_active = true AND o.is_active = true AND up.user_id = :userId " +
            "UNION " +
            "SELECT uom.user_id, uom.organisation_id " +
            "FROM user_organisation_mapping uom " +
            "JOIN organisation o ON uom.organisation_id = o.organisation_id AND o.organisation_type = 'organisation' " +
            "WHERE uom.is_active = true AND o.is_active = true AND uom.user_id = :userId", nativeQuery = true)
    List<Object[]> findOrganisationsByUserId(@Param("userId") Integer userId);


    @Query(value = "FROM Organisation WHERE organisationType = 'organisation' "+
            "  AND (:organisationName IS NULL OR organisationName like :organisationName%)"+
            "  AND (:parentOrganisationID IS NULL OR parentOrganisationID = :parentOrganisationID)")
    List<Organisation> findAllByNameFilterAndParentOrganisationID(String organisationName,Integer parentOrganisationID);

    @Query(value = "SELECT a.* FROM organisation a join organisation b on a.parent_id =  b.organisation_id" +
            " WHERE a.organisation_type = :organisationType " +
            " AND  (:organisationName IS NULL OR b.organisation_name = :organisationName) " +
            " AND  (:parentOrganisationID IS NULL OR a.parent_organisation_id = :parentOrganisationID) " ,
            nativeQuery = true)
    List<Organisation> findOrganisation(@Param("organisationType") String organisationType,@Param("organisationName") String organisationName,Integer parentOrganisationID);

    @Query(value = "SELECT a.* FROM organisation a join organisation b on a.parent_id =  b.organisation_id" +
            " join organisation c on b.parent_id = c.organisation_id "+
            " WHERE a.organisation_type = :organisationType " +
            " AND  (:organisationName IS NULL OR c.organisation_name = :organisationName)  " +
            " AND  (:departmentName IS NULL OR b.organisation_name = :departmentName) " ,
            nativeQuery = true)
    List<Organisation> findOrganisation(String organisationType, String organisationName, String departmentName);

    Optional<Organisation> findByOrganisationNameAndParentIDAndIsActive(String organisationName,int parentID, boolean isActive);

    List<Organisation> findByIsActiveAndParentID(boolean isActive, int parentID);

    List<Organisation> findByParentOrganisationIDAndIsActive( int parentOrganisationID,boolean isActive);

    List<Organisation> findByOrganisationIDAndIsActive(int organizationID,boolean isActive);

//    @Query(value = "SELECT * FROM organisation " +
//           "WHERE organisation_type = 'Organisation'",
//            nativeQuery = true)
//    List<Organisation> findwithorgType(Integer entityId);
    
//    @Query(value = "SELECT o.* " +
//            "FROM organisation o " +
//            "INNER JOIN Organization_Entities oe ON o.organisation_id = oe.orgId " +
//            "WHERE oe.entity_id = :entityId " +
//            "AND o.organisation_type = 'Organisation'", 
//    nativeQuery = true)
    @Query(value = "SELECT o.* " +
            "FROM organisation o " +
            "INNER JOIN Organization_Entities oe ON o.organisation_id = oe.org_id " +
            "WHERE oe.entity_id = :entityId " +
            "AND o.organisation_type = 'Organisation'",
    nativeQuery = true)
List<Organisation> findWithOrgType(Integer entityId);


}
