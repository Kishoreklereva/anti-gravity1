package com.complisutra.notification.entity;

import java.sql.Date;

import com.complisutra.common.entity.BaseEntity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "inapp_notification")
public class Notification{
	
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "note_id")
	    private int notificationID;

	    @Column(name = "note_title")
	    private String noteTitle;

	    @Column(name = "note_content")
	    private String noteContent;

	    @Column(name = "note_date")
	    private Date noteDate;
	    
	    @Column(name = "org_id")
	    private int orgId;
	    
	    @Column(name = "entity")
	    private String entity;
	    
	    @Column(name="entity_opt")
	    private int entityOpt;
}
