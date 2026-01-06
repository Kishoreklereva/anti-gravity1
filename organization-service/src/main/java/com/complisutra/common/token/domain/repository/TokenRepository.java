package com.complisutra.common.token.domain.repository;


import com.complisutra.common.token.domain.entity.TokenGenerator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TokenRepository extends JpaRepository<TokenGenerator, Integer> {

    List<TokenGenerator> findTokenByTokenNameAndIsActiveAndOrganisationID(String tokenName, boolean isActive,Integer organisationID);

    TokenGenerator findFirstByTokenNameAndIsActive(String tokenName, Boolean isActive);

}
