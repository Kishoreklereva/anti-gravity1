package com.complisutra.assessment.scenario.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Table(name= "scenario_historic_data")
public class ScenarioHistoricData extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scenario_historic_data_id")
    private int scenarioHistoricDataID;

    @Column(name = "scenario_id")
    private int scenarioID;

    @Column(name = "independent_variable_x")
    private BigDecimal independentVariableX;

    @Column(name = "dependent_variable_y")
    private BigDecimal dependentVariableY;

    @Column(name = "unit")
    private String unit;

    @Column(name = "type")
    private String type;

    @Column(name = "is_active")
    private boolean isActive;
}
