package com.complisutra.user.app.domain.repository;

import com.complisutra.user.app.domain.entity.UserDepartmentMapping;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDepartmentMappingRepository extends JpaRepository<UserDepartmentMapping,Integer> {

}
