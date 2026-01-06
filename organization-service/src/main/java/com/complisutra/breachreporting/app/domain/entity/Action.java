package com.complisutra.breachreporting.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "action")
@Audited
public class Action {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="action_id")
    private Integer actionID;

    @Column(name="immediate_action_taken")
    private String immediateActionTaken;

    @Column(name="corrective_action_taken")
    private String correctiveActionTaken;

    @Column(name="responsible_person")
    private String responsiblePerson;

    @Column(name="review_date")
    private LocalDateTime reviewDate;

    @Column(name="internal_reporting")
    private boolean internalReporting;

    @Column(name="external_reporting")
    private boolean externalReporting;

    @Column(name="stake_holder_reporting")
    private boolean stakeHolderReporting;

    @Column(name="action_description")
    private String actionDescription;

    @Column(name="breach_id")
    private Integer breachID;

    @Column(name="is_active")
    private boolean isActive;

    @Column(name="action_attachment_path")
    private String actionAttachmentPath;

}
