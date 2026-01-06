package com.complisutra.user.app.domain.repository;

import com.complisutra.user.app.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author payal bopche
 */


@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    /*@Query(" select up.user_id, up.user_name, up.prefix, up.first_name, up.middle_name, up.last_name, up.email, up.mobile_no, up.organization_unit_id, " +
            " u.password, u.is_lock, u.failed_count, u.success_attempt_time, u.failed_attempt, u.success_count, u.lock_time " +
            " rm.role_name from user_profile up  join user u on up.user_id = u.user_id " +
            " left join user_role_mapping urm on urm.user_id = u.user_id " +
            " left join role_master rm on rm.role_id = urm.role_id and rm.is_active = ture " +
            " where up.user_name= :userName and up.is_active = true "
            )
    public Optional<List<Object[]>> findByUserName(String userName);*/

    @Query(value = " select up.user_id, up.user_name, up.prefix, up.first_name, up.middle_name, up.last_name, up.email, up.mobile_no, up.organisation_id, " +
            " u.password, u.is_lock, u.failed_count, u.success_attempt_time, u.failed_attempt_time, u.success_count, u.lock_time, u.is_password_reset " +
            " from user_profile up  join user u on up.user_id = u.user_id " +
            " where up.user_name= :userName and up.is_active = true ", nativeQuery = true
    )
    public List<Object[]> findByUserName(String userName);



}
