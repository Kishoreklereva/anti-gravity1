package com.complisutra.assessment.selfcertification.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Audited
@Table(name= "self_certification_matrix")
public class SelfCertificationMatrix extends BaseEntity {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "self_certification_matrix_id")
        private int selfCertificationMatrixID;

        @Column(name = "organisation_id")
        private int organisationID;

        @Column(name = "department_id")
        private int departmentID;

        @Column(name = "theme_id")
        private int themeID;

        @Column(name = "group_circular_id")
        private int groupCircularID;

        @Column(name = "circular_id")
        private int circularID;

        @Column(name = "status")
        private String status;

        @Column(name = "assessment_initiation")
        private LocalDateTime assessmentInitiation;

        @Column(name = "assessment_performed_on")
        private LocalDateTime assessmentPerformedOn;

        @Column(name = "notes")
        private String notes;

        @Column(name = "sc_serial_no")
        private String scSerialNo;

        @Column(name = "is_active")
        private boolean isActive;

        @Column(name = "assessment_start_year")
        private LocalDateTime assessmentStartYear;

        @Column(name = "assessment_end_year")
        private LocalDateTime assessmentEndYear;

        @Column(name = "rejection_notes")
        private String rejectionNotes;

        @Column(name = "approver_notes")
        private String approverNotes;
}
