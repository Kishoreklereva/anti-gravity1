package com.complisutra.product.app.domain.entity;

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
@Table(name= "product_master")
@Audited
public class ProductMaster extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private int productID;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "product_description")
    private String productDescription;

    @Column(name = "department_id")
    private int departmentID;

    @Column(name = "organisation_id")
    private int organisationID;

    @Column(name = "product_attachment_path")
    private String productAttachmentPath;

}
