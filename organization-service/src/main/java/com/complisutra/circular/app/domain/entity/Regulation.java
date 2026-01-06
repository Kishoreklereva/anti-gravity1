package com.complisutra.circular.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "regulation")
public class Regulation extends BaseEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "regulation_id")
    private int regulationID;

    @Column(name = "circular_id")
    private int circularID;

    @Column(name = "regulation_description")
    private String regulationDescription;

    @Column(name = "is_active")
    private boolean isActive;


}
