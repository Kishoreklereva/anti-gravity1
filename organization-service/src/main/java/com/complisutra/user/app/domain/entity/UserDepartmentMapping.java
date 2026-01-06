package com.complisutra.user.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "user_department_mapping")
public class UserDepartmentMapping extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_department_mapping_id")
    private int userDepartmentMappingID;

    @Column(name = "user_id")
    private int userID;

    @Column(name = "department_id")
    private int departmentID;

    @Column(name = "is_active")
    private boolean isActive;

}
