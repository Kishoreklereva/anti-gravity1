package com.complisutra.user.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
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
@Table(name = "user_role_mapping")
public class UserRoleMapping extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_role_mapping_id")
    private int userRoleMappingID;

    @Column(name = "user_id")
    private int userID;

    @Column(name = "role_id")
    private int roleID;

    @Column(name = "is_active")
    private boolean isActive;
}
