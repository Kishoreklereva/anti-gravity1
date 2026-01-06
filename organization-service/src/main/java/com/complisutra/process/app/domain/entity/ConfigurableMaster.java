package com.complisutra.process.app.domain.entity;

import com.complisutra.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
//@Audited
@Table(name= "configurable_master")
public class ConfigurableMaster extends BaseEntity implements Cloneable{
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "configurable_id")
    private int configurableID;

    @Column(name = "configurable_key")
    private String configurableKey;

    @Column(name = "configurable_value")
    private String configurableValue;

    @Column(name = "parent_configurable_id")
    private int parentConfigurableID;

    @Column(name = "organisation_id")
    private Integer organisationID;

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
