package com.complisutra.groupcircular.app.domain.repository;

import com.complisutra.groupcircular.app.domain.entity.GroupCircular;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Repository
public interface IGroupCircularRepository extends JpaRepository<GroupCircular,Integer> {

    Optional<GroupCircular> findByGroupCircularName(String groupCircularName);
    Optional<GroupCircular> findByGroupCircularNameAndIsActiveAndOrganisationID(String groupCircularName,Boolean isActive, int organisationID);


    @Query(value = "SELECT gc.group_circular_id,gc.group_circular_name,gc.group_circular_description,gc.comments_on_its_applicability_to_business,"+  //3
            " gc.scope,gc.department_id,gc.organisation_id,gc.theme_id,t.theme_name AS themeName,org.organisation_name as organisation_name, dept.organisation_name as department_name ," + //10
            " gc.legal_implications_in_case_of_non_compliance,gc.amount_of_financial_penalties_on_non_compliance" + //12
            " FROM group_circular gc " +
            " JOIN theme t ON gc.theme_id= t.theme_id " +
            " left join organisation dept on dept.organisation_id = gc.department_id and dept.organisation_type = 'Department' "+
            " left join organisation org on org.organisation_id = gc.organisation_id and org.organisation_type = 'Organisation' "+
            " JOIN organisation o ON gc.organisation_id = o.organisation_id " +
            " WHERE gc.is_active = :isActive and t.is_active=true" +
            " AND (:groupCircularName IS NULL OR gc.group_circular_name LIKE :groupCircularName%) "+
            " AND (:organisationID IS NULL OR gc.organisation_id =:organisationID) ",
            nativeQuery = true)
    Optional<List<Object[]>> findByIsActiveAndGroupCircularName(boolean isActive, @Param("groupCircularName") String groupCircularName,@RequestParam Integer organisationID, Pageable pageable);
}
