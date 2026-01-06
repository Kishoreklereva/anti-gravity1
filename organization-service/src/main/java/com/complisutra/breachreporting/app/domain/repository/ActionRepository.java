package com.complisutra.breachreporting.app.domain.repository;

import com.complisutra.breachreporting.app.domain.entity.Action;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActionRepository extends JpaRepository<Action,Integer> {
    List<Action> findByBreachIDAndIsActive(Integer breachID,boolean isActive);

}
