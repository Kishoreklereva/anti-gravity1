package com.complisutra.assessment.operationalrisk.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name= "residual_risk_rating")
public class ResidualRiskRating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "residual_risk_rating_id")
    private int residualRiskRatingID;

    @Column(name = "interpreting_residual_risk")
    private String interpretingResidualRisk;

    @Column(name = "score")
    private Integer score;

    @Column(name = "score_operator")
    private String scoreOperator;

    @Column(name = "weights")
    private String weights;

    @Column(name = "weights_in_decimal")
    private BigDecimal weightsInDecimal;

    @Column(name = "aggregate_residual_risk_score_min_operator")
    private String aggregateResidualRiskScoreMinOperator;

    @Column(name = "aggregate_residual_risk_score_min")
    private Integer aggregateResidualRiskScoreMin;

    @Column(name = "aggregate_residual_risk_score_max_operator")
    private String aggregateResidualRiskScoreMaxOperator;

    @Column(name = "aggregate_residual_risk_score_max")
    private Integer aggregateResidualRiskScoreMax;

    @Column(name = "enterprise_risk_rating_interpretation")
    private String enterpriseRiskRatingInterpretation;

    @Column(name = "enterprise_risk_rating_max")
    private Integer enterpriseRiskRatingMax;

    @Column(name = "enterprise_risk_rating_min")
    private Integer enterpriseRiskRatingMin;
}
