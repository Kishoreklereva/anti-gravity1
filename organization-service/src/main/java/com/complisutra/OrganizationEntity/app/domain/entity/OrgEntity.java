package com.complisutra.OrganizationEntity.app.domain.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "Organization_Entities")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class OrgEntity {
	 @Id
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Integer id;

	    @Column(name = "orgId", nullable = false)
	    private Integer orgId;

	    @Column(name = "entityId", nullable = false)
	    private Integer entityId; 
}
