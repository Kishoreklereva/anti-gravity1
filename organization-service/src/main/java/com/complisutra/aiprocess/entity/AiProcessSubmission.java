package com.complisutra.aiprocess.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_process_submission")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AiProcessSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "process_id")
    private String processId;

    @Column(name = "sub_process_id")
    private String subProcessId;

    @Column(name = "department_id")
    private String departmentId;

    @Column(name = "product_id")
    private String productId;

    @Column(name = "status", nullable = false)
    private String status;

    @Lob
    @Column(name = "ai_payload_json", columnDefinition = "LONGTEXT")
    private String aiPayloadJson;

    // NEW: store multiple risks as JSON string
    @Lob
    @Column(name = "risk_ids", columnDefinition = "LONGTEXT")
    private String riskIds;

    private Long createdBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}