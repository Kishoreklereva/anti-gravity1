package com.complisutra.process.app.domain.repository;

import com.complisutra.process.app.domain.entity.ConfigurableMaster;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface ConfigurationRepository  extends JpaRepository<ConfigurableMaster, Integer> {
    List<ConfigurableMaster> findByParentConfigurableID(int parentConfigurableID);
    List<ConfigurableMaster> findByConfigurableKeyAndOrganisationID(String key, int organisationID);
    List<ConfigurableMaster> findByOrganisationID(Integer organisationID);
    @Query(value = "SELECT * FROM configurable_master  WHERE organisation_id IS NULL",nativeQuery = true)
    List<ConfigurableMaster> findWithNullOrganisationID();

    @Modifying
    @Query(value = "UPDATE configurable_master  SET organisation_id = :organisationID WHERE organisation_id IS NULL",nativeQuery = true)
    void updateOrganisationIdForNullRecords(@Param("organisationID") Integer organisationID);

    @Query(value="SELECT organisation_id FROM configurable_master WHERE organisation_id IS NOT NULL ORDER BY organisation_id DESC LIMIT 1", nativeQuery = true)
    Integer findLastOrganisationID();
}
