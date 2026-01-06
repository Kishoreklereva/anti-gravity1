package com.complisutra.circularentity.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "years")

public class Year {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private int yearId;

	    @ManyToOne
	    @JoinColumn(name = "option_id", nullable = false)
	    private EntityOption entityOption;

	    @Column(name = "year", nullable = false)
	    private int year;
}
