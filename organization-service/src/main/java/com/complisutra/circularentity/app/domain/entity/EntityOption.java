package com.complisutra.circularentity.app.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "entity_options")
public class EntityOption {
	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private int optionId;

	    @ManyToOne
	    @JoinColumn(name = "entity_id", nullable = false)
	    private CircularType circularTypeId;

	    @Column(name = "option_name", nullable = false)
	    private String optionName;
}
