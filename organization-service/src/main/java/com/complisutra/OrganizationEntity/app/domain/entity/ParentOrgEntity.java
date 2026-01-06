package com.complisutra.OrganizationEntity.app.domain.entity;
	import jakarta.persistence.*;
	import lombok.Data;
	import lombok.NoArgsConstructor;
	import lombok.AllArgsConstructor;

	@Entity
	@Table(name = "Parent_Organization_Entities")
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public class ParentOrgEntity {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Integer id; // Primary key

	    @Column(name = "parentOrgId", nullable = false)
	    private Integer parentOrgId; // Reference to the parent organization ID

	    @Column(name = "entityId", nullable = false)
	    private Integer entityId; // Reference to the entity ID
	}


