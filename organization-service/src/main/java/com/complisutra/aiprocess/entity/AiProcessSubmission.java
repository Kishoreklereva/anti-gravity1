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

    @Column(name = "process_id", nullable = false)
    private Integer processId;

    @Column(name = "sub_process_id", nullable = false)
    private Integer subProcessId;

    @Column(name = "status", nullable = false)
    private String status;

    @Lob
    @Column(name = "ai_payload_json")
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
