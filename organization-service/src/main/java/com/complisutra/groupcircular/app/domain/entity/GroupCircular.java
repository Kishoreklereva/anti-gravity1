package com.complisutra.groupcircular.app.domain.entity;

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
@Table(name = "group_circular")
@Audited
public class GroupCircular extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "group_circular_id")
    private int groupCircularID;

    @Column(name = "group_circular_name")
    private String groupCircularName;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "group_circular_description")
    private String groupCircularDescription;

    @Column(name = "comments_on_its_applicability_to_business")
    private String commentsOnItsApplicabilityToBusiness;

    @Column(name = "legal_implications_in_case_of_non_compliance")
    private String legalImplicationsInCaseOfNonCompliance;

    @Column(name = "amount_of_financial_penalties_on_non_compliance")
    private String amountOfFinancialPenaltiesOnNonCompliance;

    @Column(name = "theme_id")
    private int themeID;

    @Column(name = "scope")
    private String scope;

    @Column(name = "is_mandatory")
    private boolean isMandatory;

    @Column(name = "department_id")
    private int departmentID;

    @Column(name = "organisation_id")
    private int organisationID;
}
