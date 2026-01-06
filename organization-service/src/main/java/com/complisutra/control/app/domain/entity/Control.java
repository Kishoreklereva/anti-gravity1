package com.complisutra.control.app.domain.entity;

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
@Table(name = "control_master")
public class Control extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "control_id")
    private int controlId;

    @Column(name = "control_description")
    private String controlDescription;

    @Column(name = "control_owner")
    private String controlOwner;

    @Column(name = "control_frequency")
    private String controlFrequency;

    @Column(name = "level_of_review")
    private String levelOfReview;

    @Column(name = "level_of_automation")
    private String levelOfAutomation;

    @Column(name = "level_of_detection")
    private String levelOfDetection;

    @Column(name = "coso_component")
    private String cosoComponent;

    @Column(name = "control_number")
    private String controlNumber;

//    @Column(name = "control_category")
//    private String controlCategory;

    @Column(name = "is_active")
    private boolean isActive;

}
