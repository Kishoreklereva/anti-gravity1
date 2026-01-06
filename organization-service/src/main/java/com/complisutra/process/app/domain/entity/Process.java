package com.complisutra.process.app.domain.entity;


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
@Audited
@Table(name= "process")
public class Process extends BaseEntity implements Cloneable{
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "process_id")
    private int processID;

    @Column(name = "process_serial_no")
    private String processSerialNo;

    @Column(name = "parent_process_id")
    private int parentProcessID;

    @Column(name = "process_name")
    private String processName;

    @Column(name = "organisation_id")
    private int organisationID;

    @Column(name = "department_id")
    private int departmentID;

    @Column(name = "circular_id")
    private int circularID;

    @Column(name = "process_owner")
     private String process_owner;

    @Column(name = "status")
    private String status;

    @Column(name="delta_notes")
    private String deltaNotes;

    @Column(name="approver_notes")
    private String approverNotes;

    @Column(name="is_active")
    private boolean isActive;

    @Column(name="level1_basel_business_line")
    private String level1_basel_business_line;

    @Column(name="level2_basel_business_line")
    private String level2_basel_business_line;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
