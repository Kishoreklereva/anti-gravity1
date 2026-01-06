package com.complisutra.user.app.domain.repository;

import com.complisutra.user.app.domain.entity.Roles;
import com.complisutra.user.app.domain.entity.UserRoleMapping;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author payal bopche
 */


@Repository
public interface UserRoleMappingRepository extends JpaRepository<UserRoleMapping, Integer> {

    public List<UserRoleMapping> findUserRoleMappingByUserID(int userID);

    @Query(value = " select  r from  Roles r join UserRoleMapping urm on r.roleID = urm.roleID where urm.userID = :userID and  r.isActive = true and urm.isActive = true"
    )
    public List<Roles> fetchUserRoles(int userID);

    public Optional<UserRoleMapping> findUserRoleMappingByUserIDAndRoleIDAndIsActive(int userID, int roleID, boolean isActive);
    @Modifying
    @Transactional
    @Query("update UserRoleMapping set isActive = false WHERE userID = :userID")
    Integer inactiveUserAssignedRoles(int userID);
}
