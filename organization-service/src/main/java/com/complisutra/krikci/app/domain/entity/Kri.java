package com.complisutra.krikci.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "kri")
public class Kri extends BaseEntity implements Cloneable{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kri_id")
    private int kriID;

    @Column(name = "description")
    private String description;

    @Column(name = "owner")
    private String owner;

    @Column(name = "organisation_id")
    private int organisationID;

    @Column(name = "department_id")
    private int departmentID;

    @Column(name = "type")
    private String type;

    @Column(name = "risk_category")
    private String riskCategory;

    @Column(name = "risk_id")
    private int riskID;

    @Column(name = "circular_id")
    private int circularID;

    @Column(name = "regulation_id")
    private int regulationID;

    @Column(name = "process_id")
    private int processID;

    @Column(name = "sub_process_id")
    private int subProcessID;

    @Column(name = "unit")
    private String unit;

    @Column(name = "value")
    private int value;

    @Column(name = "currency")
    private String currency;

    @Column(name = "frequency")
    private String frequency;

    @Column(name = "min_Value")
    private int minValue;

    @Column(name = "max_value")
    private int maxValue;

    @Column(name = "inner_threshold")
    private int innerThreshold;

    @Column(name = "outer_threshold")
    private int outerThreshold;

    @Column(name = "kri_value")
    private int kriValue;

    @Column(name = "kri_value_indicator")
    private String kriValueIndicator;

    @Column(name = "execution_process")
    private String executionProcess;

    @Column(name = "interpretation")
    private String interpretation;

    @Column(name = "legend")
    private String legend;

    @Column(name = "trend")
    private String trend;

    @Column(name = "comment")
    private String comment;

    @Column(name = "approver_reject_comment")
    private String approverRejectComment;

    @Column(name = "accepter_reject_comment")
    private String accepterRejectComment;

    @Column(name = "status")
    private String status;

    @Column(name = "kri_serial_number")
    private String kriSerialNumber;

    @Column(name = "is_active")
    private boolean isActive;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
