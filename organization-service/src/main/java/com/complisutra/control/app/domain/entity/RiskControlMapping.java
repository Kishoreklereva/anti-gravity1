package com.complisutra.control.app.domain.entity;


import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "risk_control_mapping")
public class RiskControlMapping extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "risk_control_mapping_id")
    private int riskControlMappingID;

    @Column(name = "risk_mapping_id")
    private int riskMappingID;

    @Column(name = "control_id")
    private int controlID;

//    @Column(name = "risk_id")
//    private int riskID;

    @Column(name = "is_active")
    private boolean isActive;

}
