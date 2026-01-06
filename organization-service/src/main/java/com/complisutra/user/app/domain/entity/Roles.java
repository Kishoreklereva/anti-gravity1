package com.complisutra.user.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

/**
 * @author payal bopche
 */

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "role_master")
public class Roles extends BaseEntity {

    @Id
    @Column(name = "role_id")
    private int roleID;

    @Column(name = "role_name")
    private String roleName;

    @Column(name = "role_description")
    private String roleDescription;

    @Column(name = "role_group")
    private String roleGroup;

    @Column(name = "is_active")
    private boolean isActive;
}
