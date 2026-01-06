package com.complisutra.assessment.selfcertification.app.domain.repository;

import com.complisutra.assessment.selfcertification.app.domain.entity.SelfCertificationMatrix;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SelfCertificationMatrixRepository extends JpaRepository<SelfCertificationMatrix,Integer> {


    @Query(value = "select sc.self_certification_matrix_id,sc.organisation_id,sc.circular_id,sc.theme_id,sc.group_circular_id, "+ //4
            "  sc.department_id,sc.status,sc.assessment_initiation," + //7
            " sc.assessment_performed_on,sc.notes , sc.sc_serial_no, "+ //10
            " org.organisation_name AS organisation_name,dept.organisation_name AS department_name,"+//12
            " c.circular_name, sc.rejection_notes ,sc.approver_notes, t.theme_name,gc.group_circular_name,"+  //17
            " sc.created_time,sc.created_by,sc.last_modified_by,sc.last_modified_date"+  //17
            " FROM self_certification_matrix sc "+
            " left join organisation dept on dept.organisation_id = sc.department_id and dept.organisation_type = 'Department'"+
            " left join organisation org on org.organisation_id = sc.organisation_id and org.organisation_type = 'Organisation'"+
            " left join circular c on sc.circular_id = c.circular_id and c.is_active = true "+
            " left join group_circular gc on gc.group_circular_id = sc.group_circular_id"+
            " left join theme t on t.theme_id = sc.theme_id" +
            " WHERE sc.is_active = true "+
            " AND (:saSerialNo IS NULL OR sc.sc_serial_no like :saSerialNo%)"+
            " AND (:status IS NULL OR sc.status in (:status)) "+
            " AND (:organisationID IS NULL OR sc.organisation_id = :organisationID)"+
            " AND (:startDate IS NULL OR sc.assessment_start_year >= :startDate)"+
            " AND (:endDate IS NULL OR sc.assessment_end_year <= :endDate)"+
            " AND (:departmentID IS NULL OR sc.department_id = :departmentID) ORDER BY CAST(SUBSTRING(sc.sc_serial_no , 5) AS UNSIGNED) DESC ",nativeQuery = true)
    Page<Object[]> findAllSelfCertification(String[] status, String saSerialNo, Integer organisationID , Integer departmentID, String startDate, String endDate, Pageable pageable);

    List<SelfCertificationMatrix> findByStatusAndIsActive(String status, boolean isActive);


    @Query(value = "select case when self_certification_rating = '' or self_certification_rating is null then 'Not Rating' else self_certification_rating end , count(*) " +
            "from self_certification_matrix_risk A join self_certification_matrix B on A.self_certification_matrix_id = B.self_certification_matrix_id " +
            "where B.is_active = 1 and B.organisation_id = :organisationID " +
            "and assessment_start_year >= :startDate and assessment_end_year <= :endDate "+
            "group by self_certification_rating", nativeQuery = true)
    List<Object[]> getSelfCertificationRatingWiseCount(Integer organisationID, String startDate, String endDate);
}
