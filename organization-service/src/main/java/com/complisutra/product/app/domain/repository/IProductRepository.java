package com.complisutra.product.app.domain.repository;


import com.complisutra.product.app.domain.entity.ProductMaster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IProductRepository extends JpaRepository<ProductMaster,Integer> {
    Optional<ProductMaster> findByProductName(String productName);
    Optional<ProductMaster> findByProductNameAndIsActiveAndDepartmentID(String productName,boolean isActive,int departmentID);

//    @Query(value = " select up.user_id,up.user_name,up.first_name,up.last_name,up.email,up.country_name,up.state,"+ //7
//            " up.city, up.address, up.mobile_no, up.date_of_birth, up.whatsapp_mobile_no," + //5
//            " up.middle_name,o.organisation_name,up.prefix, group_concat(d.organisation_name) AS department_name, o.organisation_id " + //5
//            " from user_profile up " +
//            " join organisation o ON up.organisation_id =o.organisation_id "+
//            " join user_department_mapping udm ON up.user_id = udm.user_id "+
//            " join organisation d ON udm.department_id = d.organisation_id" +
//            " where up.organisation_id = :organisationID and up.is_active = true " +
//            " and (:userName IS NULL OR up.user_name like :userName%)"+
//            " and (:departmentName IS NULL OR d.d.organisation_name like :departmentName%)"+
//            " group by up.user_id", nativeQuery = true)
//    Page<Object[]> findByOrganisationID(@Param("organisationID") int organisationID, String userName, String departmentName, Pageable pageable);

    @Query(value = "SELECT pm.product_id,pm.product_name,pm.product_description,pm.product_attachment_path, "+
            " pm.organisation_id,pm.department_id,dept.organisation_name AS department_name,pm.created_time,pm.created_by,pm.last_modified_date,pm.last_modified_by FROM product_master pm " +
            "  join  organisation dept on dept.organisation_id = pm.department_id and dept.organisation_type = 'Department' " +
            "  join organisation org on org.organisation_id = pm.organisation_id and org.organisation_type = 'Organisation'" +
            " WHERE pm.is_active = true " +
            " AND (:productName IS NULL OR pm.product_name like :productName%) " +
            " AND (:organisationID IS NULL OR pm.organisation_id = :organisationID)"+
            " AND (:departmentName IS NULL OR dept.organisation_name like :departmentName%)",
            nativeQuery = true)
    Page<Object []> findByIsActiveAndProductName(@Param("productName") String productName,Integer organisationID,String departmentName, Pageable pageable);
    List<ProductMaster> findByDepartmentIDAndIsActive(int departmentID,boolean isActive);

    @Query(value = "select pm.product_id,pm.product_name,pm.product_description,pm.department_id"+
            " from product_master pm "+
            " join organisation org on org.organisation_id = pm.department_id "+
            " and org.organisation_type = 'Department' join group_circular gc on org.organisation_id =gc.department_id "+
            "where pm.is_active=true and gc.is_active=true AND (:groupCircularID IS NULL OR gc.group_circular_id = :groupCircularID)",nativeQuery = true)
    List<Object[]> findByDepartmentID(Integer groupCircularID);

}
