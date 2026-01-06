package com.complisutra.OrganizationEntity.app.domain.entity;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import com.complisutra.circularentity.app.domain.entity.Year;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "orgnetity_circulars")

public class OrgEntityCirculars {
	

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "file_name", nullable = false, length = 800)
    private String fileName;

    @Column(name = "circular_date", nullable = false)
    private LocalDate circularDate; 

    @Column(name = "circular_title", nullable = false, length = 800)
    private String circularTitle;

    @Column(name = "circular_summary", nullable = false, columnDefinition = "TEXT")
    private String circularSummary;

    @Column(name = "circular_mandate_date", nullable = false)
    private LocalDate circularMandateDate;

    @Column(name = "url", nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(name = "complete", nullable = false)
    private boolean complete;

    @Column(name = "year", nullable = false)
    private int year;

    @Column(name = "entity_name", nullable = false, length = 255)
    private String entityName;

    @Column(name = "entity_option_name", nullable = false, length = 255)
    private String entityOptionName;

    @Column(name = "circular_number", nullable = false, length = 500)
    private String circularNumber;
    
    @Column(name = "org_id", nullable = false, length = 500)
    private int orgId;
    
    @Column(name = "main_circular", nullable = true)
    private Integer mainCircular;

    
    @Column(name = "stored_file_name", nullable = false, length = 500)
    private String storedfileName;
    
    @Column(name = "year_id", nullable = false)
    private int yearId;
    
    
    
}
