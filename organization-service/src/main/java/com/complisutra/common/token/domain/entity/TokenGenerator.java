package com.complisutra.common.token.domain.entity;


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
@Table(name= "token_generator")
public class TokenGenerator extends BaseEntity {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "token_id")
    private int tokenID;

    @Column(name = "token_name")
    private String tokenName;

    @Column(name = "token_sequence")
    private int tokenSequence;

    @Column(name = "token_prefix")
    private String tokenPrefix;

    @Column(name = "token_separator")
    private String tokenSeparator;

    @Column(name = "organisation_id")
    private Integer organisationID;

    @Column(name = "is_active")
    private boolean isActive;



}
