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

    // Business process ID from AI/frontend
    @Column(name = "process_id")
    private String processId;

    // Business subprocess ID from AI/frontend
    @Column(name = "sub_process_id")
    private String subProcessId;

    @Column(name = "status", nullable = false)
    private String status;

    // Full AI payload JSON
    @Lob
    @Column(name = "ai_payload_json", columnDefinition = "LONGTEXT")
    private String aiPayloadJson;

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