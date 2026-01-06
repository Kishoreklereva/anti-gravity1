package com.complisutra.assessment.selfcertification.app.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Table(name= "self_certification_matrix_risk")
public class SelfCertificationMatrixRisk {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "self_certification_matrix_risk_id")
    private Integer selfCertificationMatrixRiskID;

    @Column(name = "risk_id")
    private Integer riskID;

    @Column(name = "circular_id")
    private Integer circularID;

    @Column(name = "self_certification_matrix_id")
    private int selfCertificationMatrixID;

    @Column(name = "breach_id")
    private int breachID;

    @Column(name = "self_certification_rating")
    private String selfCertificationRating;

    @Transient
    private  Integer organisationID;
}
