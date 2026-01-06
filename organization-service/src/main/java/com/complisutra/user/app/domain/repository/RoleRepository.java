package com.complisutra.user.app.domain.repository;

import com.complisutra.user.app.domain.entity.Roles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author payal bopche
 */


@Repository
public interface RoleRepository extends JpaRepository<Roles, Integer> {

    @Query(value = " select  rm.role_name from  user_role_mapping urm join role_master rm on rm.role_id = urm.role_id " +
            " where urm.user_id= :userID and rm.is_active = true and urm.is_active = true", nativeQuery = true
    )
    public List<String> findRolesByUserID(int userID);
    @Query(value = " select  r.roleGroup from  Roles r where r.isActive = true and roleGroup is not null and roleGroup <> '' "
    )
    public List<String> findAllRoleGroups();

    public List<Roles> findByRoleGroupAndIsActive(String roleGroup,boolean isActive);

    Optional<Roles> findByRoleName(String roleName);

    @Query(value = "from  Roles  where isActive = true and roleGroup is not null and roleGroup<> '' "
    )
    List<Roles> findRoles();


}
