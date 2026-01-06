package com.complisutra.process.app.domain.entity;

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
@Audited
@Table(name= "process_product_mapping")
public class ProcessProductMapping extends BaseEntity {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "process_product_mapping_id")
    private int processProductMappingId;

    @Column(name = "process_id")
    private int processID;

    @Column(name = "product_id")
    private int productID;

    @Column(name = "circular_id")
    private int circularID;


}
