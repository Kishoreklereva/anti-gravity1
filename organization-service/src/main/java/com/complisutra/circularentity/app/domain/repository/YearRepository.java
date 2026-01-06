package com.complisutra.circularentity.app.domain.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.complisutra.circularentity.app.domain.entity.Year;

public interface YearRepository extends JpaRepository<Year, Integer> {

	@Query(value = "SELECT * FROM years " +
            "WHERE option_id = :optionId " +
            "ORDER BY year DESC",
    nativeQuery = true)
	List<Year> findByOptionId(Integer optionId);

    Year findByEntityOption_OptionIdAndYear(int optionId, int year);

    boolean existsByEntityOption_OptionIdAndYear(int optionId, int year);
    
    Optional<Year> findById(int yaer);
    
    @Query(value = "SELECT * FROM years " +
            "WHERE year = :year ",
    nativeQuery = true)
    Optional<Year> findByYear(int year);
    
    @Query(value = "SELECT * FROM years " +
            "WHERE year = :year AND option_id = :optionId",
    nativeQuery = true)
    Optional<Year> findByYearAndOptionId(int year, int optionId);

}
