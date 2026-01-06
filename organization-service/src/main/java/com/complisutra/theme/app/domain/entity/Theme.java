package com.complisutra.theme.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "theme")
public class Theme extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "theme_id")
    private int themeId;

    @Column(name = "theme_name")
    private String themeName;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "theme_description")
    private String themeDescription;

}
