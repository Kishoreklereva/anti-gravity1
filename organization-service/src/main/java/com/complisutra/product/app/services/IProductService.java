package com.complisutra.product.app.services;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.product.app.services.model.ProductDto;
import com.complisutra.product.app.services.model.ProductPaginationResponse;
import com.complisutra.product.app.services.model.ProductResponseDto;

import java.util.List;

public interface IProductService {

    /**
     * @param productDto - productDto Object
     * @return
     * @throws ComplisutraException
     */
    ProductResponseDto createProduct(ProductDto productDto) throws ComplisutraException;
    ProductResponseDto updateProduct(ProductDto productDto) throws ComplisutraException;


    /**
      * @param productID
     * @return product details based on given productID
     * @throws ComplisutraException
     */
    ProductDto findProductById(int productID) throws ComplisutraException;

    /**
     * @param productName - Input ProductName for filter
     * @return Product Details based on  given parameter
     * @throws ComplisutraException
     */
    ProductPaginationResponse findAllProduct(Integer pageNo, Integer pageSize, String productName, Integer organisationID, String departmentName) throws ComplisutraException;


    /**
     * @param productID - Input productID
     * @throws ComplisutraException
     */
    boolean inActiveProduct(int productID) throws ComplisutraException;


    /**
     * @param departmentID - Input productID
     * @return
     * @throws ComplisutraException
     */
    List<ProductDto> findProductByDeptId(int departmentID) throws ComplisutraException;

    public List<ProductResponseDto> fetchCircularProduct(Integer groupCircularID) throws ComplisutraException;


}
