package com.complisutra.user.app.domain.repository;

import com.complisutra.user.app.domain.entity.UserProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;

/**
 * @author payal bopche
 */


@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Integer> {
    Optional<UserProfile> findByUserName(String userCode);

    @Query(value = " from UserProfile u where userName=:userName")
    List<UserProfile> findByUserNameName(String userName);

    @Query(value = " select up.user_id,up.user_name,up.first_name,up.last_name,up.email,up.country_name,up.state,"+ //7
            " up.city, up.address, up.mobile_no, up.date_of_birth, up.whatsapp_mobile_no," + //5
            " up.middle_name,o.organisation_name,up.prefix, group_concat(d.organisation_name) AS department_name, o.organisation_id,up.created_time,up.created_by,up.last_modified_date,up.last_modified_by " + //5
            " from user_profile up " +
            " join organisation o ON up.organisation_id =o.organisation_id "+
            " join user_department_mapping udm ON up.user_id = udm.user_id "+
            " join organisation d ON udm.department_id = d.organisation_id" +
            " where up.organisation_id = :organisationID and up.is_active = true " +
            " and (:userName IS NULL OR up.user_name like :userName%)"+
            " and (:departmentName IS NULL OR d.organisation_name like :departmentName%)"+
            " and (:userFirstName IS NULL OR up.first_name like :userFirstName%)"+
            " group by up.user_id", nativeQuery = true)
    Page<Object[]> findByOrganisationID(@Param("organisationID") int organisationID, String userName,  String departmentName,String userFirstName,Pageable pageable);


    @Query(value = " select up.user_id,up.user_name,up.prefix, up.first_name, up.middle_name, up.last_name, up.date_of_birth, up.country_name, up.state, up.city, " + //0-9
            " up.address, up.email,  up.mobile_no,  up.whatsapp_mobile_no, up.organisation_id, "+//10-14
            "GROUP_CONCAT(DISTINCT udm.department_id) AS departmentIDs,"+//15
            "GROUP_CONCAT(DISTINCT uom.organisation_id) AS organisationIDs"+ //16
            " from user_profile up " +
            " left join user_department_mapping udm ON up.user_id = udm.user_id "+
            " left join user_organisation_mapping uom ON up.user_id = uom.user_id "+
            " where up.user_id = :userID and up.is_active = true GROUP BY up.organisation_id",nativeQuery = true)
    List<Object[]> fetchUserDetails(@Param("userID") int userID);

    @Query(value = "select  up.user_id,up.user_name,up.first_name,up.last_name,up.email,up.organisation_id from  user_profile up join user_role_mapping urm on up.user_id = urm.user_id join role_master r "+
            "ON urm.role_id=r.role_id where up.is_active=true" +
            " AND (:roles  IS NULL OR r.role_name IN (:roles))"+
            " AND (:organisationID IS NULL OR up.organisation_id = :organisationID) group by up.user_id",
            nativeQuery = true)
    List<Object[]> findUserRoleList(String[] roles,Integer organisationID);

    @Transactional
    @Modifying
    @Query("delete from UserDepartmentMapping u where u.userID = ?1")
    void deleteUserDepartmentMappings(int userID);

    @Transactional
    @Modifying
    @Query("delete from UserOrganisationMapping u where u.userID = ?1")
    void deleteUserOrganisationMappings(int userID);
}
