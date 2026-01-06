package com.complisutra.krikci.app.domain.repository;

import com.complisutra.krikci.app.domain.entity.Kri;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KriRepository extends JpaRepository<Kri,Integer> {
        @Query(value = "select r.risk_id,MAX(p.process_id) AS process_id,r.risk_category, " +
                " c.circular_name ,MAX(c.circular_id) AS circular_id,MAX(rm.risk_mapping_id) AS risk_mapping_id,p.process_name"+ //6
                " FROM  risk_mapping rm JOIN risk r ON rm.risk_id = r.risk_id"+
                " LEFT JOIN  process p ON rm.process_id = p.process_id and  p.is_active=true and p.status='APPROVED'" +
                "  LEFT JOIN  circular c ON rm.circular_id = c.circular_id  and c.is_active=true and c.circular_status='APPROVED'"+
                " WHERE r.is_active = true and rm.is_active=true and r.risk_id =:riskID GROUP BY c.circular_id, p.process_id" ,nativeQuery = true)
    List<Object[]> findProcessAndCircularByRiskID(Integer riskID);


    @Query(value = "select k.kri_id,k.description,k.status,k.kri_serial_number,k.department_id,k.organisation_id, " +//5
            "  k.risk_id,org.organisation_name AS organisation_name,dept.organisation_name AS department_name,"+ //8
            "  k.process_id,k.circular_id,p.process_name,c.circular_name,k.unit,k.value,k.currency,k.frequency,"+ //16
            " k.min_Value,k.max_value,k.inner_threshold,k.outer_threshold,k.kri_value,k.kri_value_indicator,"+ //22
            "k.execution_process,k.interpretation,k.legend,k.trend,k.comment,k.owner,k.accepter_reject_comment,k.approver_reject_comment ,"+ //30
            " k.created_time,k.created_by,k.last_modified_by,k.last_modified_date"+  //19
            " FROM kri k left  join risk r on k.risk_id = r.risk_id"+
            " LEFT JOIN  organisation dept on dept.organisation_id = k.department_id and dept.organisation_type = 'Department'" +
            "  LEFT JOIN   organisation org on org.organisation_id = k.organisation_id and org.organisation_type = 'Organisation'"+
            "  LEFT JOIN    process p on k.process_id = p.process_id "+
            "  LEFT JOIN   circular c on k.circular_id = c.circular_id "+
            " WHERE k.is_active = true "+
            " AND (:kriSerialNumber IS NULL OR k.kri_serial_number like :kriSerialNumber%)"+
            " AND (:status IS NULL OR k.status in (:status)) "+
            "  AND (:organisationID IS NULL OR k.organisation_id = :organisationID)"+
            " AND (:departmentID IS NULL OR k.department_id = :departmentID) ORDER BY CAST(SUBSTRING(k.kri_serial_number , 5) AS UNSIGNED) DESC ",nativeQuery = true)

    Page<Object[]> findAllKri(String[] status, String kriSerialNumber,Integer organisationID, Integer departmentID, Pageable pageable);


    @Query(value = "select k.kri_id,k.description,k.status,k.kri_serial_number,k.department_id,k.organisation_id,"+ //5
            " k.risk_id,org.organisation_name AS organisation_name,dept.organisation_name AS department_name,"+ //8
            " k.process_id,k.circular_id,p.process_name,c.circular_name ,sp.sub_process_name,rg.regulation_description,k.sub_process_id,k.regulation_id, "+ //16
            " k.unit,k.value,k.currency,k.frequency,k.min_Value,k.max_value,"+ //22
            " k.inner_threshold,k.outer_threshold,k.kri_value,k.kri_value_indicator,k.owner, "+ //27
            " k.execution_process,k.interpretation,k.legend,k.trend,k.comment,k.type, k.risk_category,k.accepter_reject_comment,k.approver_reject_comment  "+ //36
            " FROM kri k left join risk r on k.risk_id = r.risk_id "+
            " left join organisation dept on dept.organisation_id = k.department_id and dept.organisation_type = 'Department'"+
            " left join organisation org on org.organisation_id = k.organisation_id and org.organisation_type = 'Organisation'"+
            " LEFT JOIN    process p on k.process_id = p.process_id "+
            " LEFT JOIN   sub_process sp on sp.sub_process_id = k.sub_process_id and sp.is_active = true "+
            " LEFT JOIN   circular c on k.circular_id = c.circular_id and c.is_active = true"+
            "  LEFT JOIN   regulation rg on k.circular_id = rg.regulation_id and rg.is_active = true"+
            " WHERE k.is_active = true AND k.kri_id = :kriID", nativeQuery = true)
    List<Object[]> fetchByKriID(Integer kriID);

    List<Kri> findByStatusAndIsActive(String status,boolean isActive);

}
