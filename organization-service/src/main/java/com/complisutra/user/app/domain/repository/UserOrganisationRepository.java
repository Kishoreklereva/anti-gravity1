package com.complisutra.user.app.domain.repository;

import com.complisutra.user.app.domain.entity.UserDepartmentMapping;
import com.complisutra.user.app.domain.entity.UserOrganisationMapping;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserOrganisationRepository extends JpaRepository<UserOrganisationMapping,Integer> {

}
