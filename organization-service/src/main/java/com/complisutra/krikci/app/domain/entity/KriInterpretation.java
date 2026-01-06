package com.complisutra.krikci.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "kri_interpretation")
public class KriInterpretation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kri_interpretation_id")
    private int kriInterpretationID;

    @Column(name = "threshold_min")
    private Integer thresholdMin;

    @Column(name = "threshold_max")
    private Integer thresholdMax;

    @Column(name = "operator")
    private String operator;

    @Column(name = "min_operator")
    private String minOperator;

    @Column(name = "max_operator")
    private String maxOperator;

    @Column(name = "interpretation")
    private String interpretation;

    @Column(name = "legend")
    private String legend;

    @Column(name = "trend")
    private String trend;

    @Column(name = "kri_value_indication")
    private String kriValueIndication;
}
