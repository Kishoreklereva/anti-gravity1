package com.complisutra.circularentity.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "circular_types")
public class CircularType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer entityId;

    @Column(name = "entity_name", nullable = false)
    private String entityName;
    

    @Column(name = "description")
    private String description;
}
