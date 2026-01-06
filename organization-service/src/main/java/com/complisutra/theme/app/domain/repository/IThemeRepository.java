package com.complisutra.theme.app.domain.repository;

import com.complisutra.parentorganisation.app.domain.entity.ParentOrganisation;
import com.complisutra.theme.app.domain.entity.Theme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IThemeRepository extends JpaRepository<Theme, Integer> {

    Optional<Theme> findByThemeNameAndIsActive(String themeName,boolean isActive);


    @Query(value = "SELECT * FROM theme " +
            "WHERE is_active = :isActive " +
            "AND (:themeName IS NULL OR theme_name like :themeName%) ",
            nativeQuery = true)
    Optional<List<Theme>> findByIsActiveAndThemeName(boolean isActive, String themeName);

}
