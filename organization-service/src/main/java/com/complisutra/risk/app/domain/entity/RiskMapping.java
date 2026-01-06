package com.complisutra.risk.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "risk_mapping")
public class RiskMapping extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "risk_mapping_id")
    private int riskMappingID;

    @Column(name = "risk_id")
    private int riskID;

    @Column(name = "process_id")
    private int processID;

    @Column(name = "sub_process_id")
    private int subProcessID;

    @Column(name = "circular_id")
    private int circularID;

    @Column(name = "regulation_id")
    private int regulationID;

    @Column(name = "is_active")
    private boolean isActive;
}
