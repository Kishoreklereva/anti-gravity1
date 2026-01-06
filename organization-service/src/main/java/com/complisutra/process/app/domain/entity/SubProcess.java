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
@Table(name= "sub_process")
public class SubProcess extends BaseEntity {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "sub_process_id")
    private int subProcessID;

    @Column(name = "sub_process_name")
    private String subProcessName;

    @Column(name = "process_id")
    private int processID;

    @Column(name = "sub_process_owner")
    private String subProcessOwner; // todo : user name /store user id or user code


    @Column(name="is_active")
    private boolean isActive;
}
