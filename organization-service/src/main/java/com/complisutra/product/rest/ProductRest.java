package com.complisutra.product.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.product.app.services.ProductService;
import com.complisutra.product.app.services.model.ProductDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")

public class ProductRest implements IProductRest{

    @Autowired
    private ProductService productService;

    /**
     * @param productDto
     * @return
     * @throws ComplisutraException
     */

    @Override
    public ResponseEntity<ComplisutraApiResponse> createProduct(ProductDto productDto) throws ComplisutraException {
        productService.createProduct(productDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Product is Created")
                        .data(productDto)
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> updateProduct(ProductDto productDto) throws ComplisutraException {
        productService.updateProduct(productDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message("Product is Update")
                        .data(productDto)
                        .build());
    }


    /**
     * @param productID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchProductDetails(int productID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(productService.findProductById(productID))
                        .build());
    }

    /**
     * @param productName
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchProducts(Integer pageNo, Integer pageSize,String productName,Integer orgID,String departmentName) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(productService.findAllProduct(pageNo,pageSize,productName,orgID,departmentName))
                        .build());
    }

    /**
     * @param productID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveProduct(int productID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Product is In-Active")
                        .data(productService.inActiveProduct(productID))
                        .build());
    }

    /**
     * @param departmentID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchProductsByOrgID(int departmentID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(productService.findProductByDeptId(departmentID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchCircularProduct(Integer groupCircularID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(productService.fetchCircularProduct(groupCircularID))
                        .build());
    }
}
