package com.complisutra.OrganizationEntity.app.domain.entity;

import java.util.Date;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "org_obligation")
public class OrgObligation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "org_circular_id", nullable = false)
    private OrgEntityCirculars entityCircular;
   
    @Column(name = "obligation", nullable = false, columnDefinition = "TEXT")
    private String obligation;

    @Column(name = "cross_linkage", columnDefinition = "TEXT")
    private String crossLinkage;


    @Column(name = "risk_description", columnDefinition = "TEXT")
    private String riskDescription;


    @Column(name = "regulatory_risk", columnDefinition = "TEXT")
    private String regulatoryRisk;

    @Column(name = "direct", nullable = false)
    private boolean direct;
    
    @Column(name = "date_of_circular")
    private String dateOfCircular;

    @Column(name = "cross_linkage_reference", columnDefinition = "TEXT")
    private String crossLinkageReference;
    
    @Column(name = "status")
    private boolean status;

    @Column(name = "cross_linkage_circular_number", length = 255)
    private String crossLinkageCircularNumber;

    @Column(name = "suggestive_controls", columnDefinition = "TEXT")
    private String suggestiveControls;

    @Column(name = "circulars_compliance_date")
    private String circularsComplianceDate;
}
