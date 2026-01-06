package com.complisutra.circularentity.app.domain.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import com.complisutra.OrganizationEntity.app.domain.entity.OrgObligation;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "entity_circulers")
public class EntityCircular {
	   @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private int circularId;

	    @ManyToOne
	    @JoinColumn(name = "year_id", nullable = false)
	    private Year year;

	    @Column(name = "circular_name", nullable = false)
	    private String circularName;
	    
	    @Column(name = "file_name", nullable = false)
	    private String fileName;

	    @Column(name = "status", nullable = false)
	    private boolean status;

	    @Column(name = "circular_date", nullable = false)
	    private LocalDate circularDate;

	    @Column(name = "description", nullable = false)
	    private String description;

	    @Column(name = "mandate_date", nullable = false)
	    private LocalDate mandateDate;

	    @Column(name = "url", nullable = false)
	    private String url;
	    
	    @Column(name = "circular_number", nullable = false)
	    private String circularNumber;
	    
	    @Column(name = "cross_linkage", nullable = false)
	    private String crossLinkage;
	    
	    @Column(name = "stored_filename", nullable = false)
	    private String storedfilename;
	    
	    @OneToMany(mappedBy = "entityCircular", cascade = CascadeType.ALL, orphanRemoval = true)
	    private List<Obligation> obligations;
	    
}
