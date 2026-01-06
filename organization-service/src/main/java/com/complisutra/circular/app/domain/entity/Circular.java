package com.complisutra.circular.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "circular")
@Audited
public class Circular extends BaseEntity implements Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "circular_id")
    private int circularID;

    @Column(name = "circular_name")
    private String circularName;

    @Column(name = "group_circular_id")
    private int groupCircularID;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "new_circular_date")
    private String newCircularDate;

    @Column(name = "external_regulations")
    private String externalRegulations;

    @Column(name = "brief_about_it")
    private String briefAboutIt;

    @Column(name = "issuing_authority")
    private String issuingAuthority;

    @Column(name = "circular_no")
    private String circularNo;

    @Column(name = "internal_policy")
    private String internalPolicy;

    @Column(name = "circular_status")
    private String  circularStatus;

    @Column(name = "organisation_id")
    private int organisationID;

//    @Column(name = "department_id")
//    private int departmentID;

    @Column(name = "parent_circular_id")
    private int parentCircularID;

    @Column(name = "creator_notes")
    private String creatorNotes;

    @Column(name = "validator_notes")
    private String validatorNotes;

    @Column(name = "circular_serial_no")
    private String circularSerialNo;

    @Override
    public  Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
