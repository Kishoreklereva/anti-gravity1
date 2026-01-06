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
@Table(name= "attachment")
public class Attachment extends BaseEntity {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "attachment_id")
    private int attachmentID;

    @Column(name = "reference_id")
    private int referenceID;

    @Column(name = "reference_type")
    private String referenceType;

    @Column(name = "attachment_name")
    private String attachmentName;

    @Column(name = "attachment_path")
    private String attachmentPath;

    @Column(name="is_active")
    private boolean isActive;
}
