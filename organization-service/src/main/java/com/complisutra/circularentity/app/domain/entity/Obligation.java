package com.complisutra.circularentity.app.domain.entity;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "obligations")
public class Obligation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int obligationId;

    @ManyToOne
    @JoinColumn(name = "circular_id", nullable = false)
    private EntityCircular entityCircular;

    @Column(name = "risk_description", columnDefinition = "TEXT")
    private String riskDescription;

    @Column(name = "obligation", nullable = false, columnDefinition = "TEXT")
    private String obligation;

    @Column(name = "regulatory_risk", columnDefinition = "TEXT")
    private String regulatoryRisk;

//    @Column(name = "date_of_circular")
//    private java.sql.Date dateOfCircular;

    @Column(name = "cross_linkage_reference", columnDefinition = "TEXT")
    private String crossLinkageReference;

    @Column(name = "cross_linkage_circular_number", length = 255)
    private String crossLinkageCircularNumber;

    @Column(name = "suggestive_controls", columnDefinition = "TEXT")
    private String suggestiveControls;

    @Column(name = "circulars_compliance_date")
    private LocalDate circularsComplianceDate;
}
