package com.complisutra.product.app.services;


import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.parentorganisation.app.services.ParentOrganisationService;
import com.complisutra.product.app.domain.entity.ProductMaster;
import com.complisutra.product.app.domain.repository.IProductRepository;
import com.complisutra.product.app.services.model.ProductDto;
import com.complisutra.product.app.services.model.ProductPaginationResponse;
import com.complisutra.product.app.services.model.ProductResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service

public class ProductService implements IProductService{

    private static Logger LOGGER = LoggerFactory.getLogger(ParentOrganisationService.class);

    @Autowired
    private IProductRepository productRepository;

    /**
     * @param productDto - productDto Object
     * @return
     * @throws ComplisutraException
     */
    @CacheEvict(value = {"findAllProduct", "Products"}, allEntries = true)
    @Override
    public ProductResponseDto createProduct(ProductDto productDto) throws ComplisutraException {
        Optional<ProductMaster> existingProduct = productRepository.findByProductNameAndIsActiveAndDepartmentID(productDto.getProductName(),true,productDto.getDepartmentID());
        if (existingProduct.isPresent()) {
            throw new ComplisutraException("Product already registered with given name: " + productDto.getProductName());
        }
        ProductResponseDto productResponseDto= new ProductResponseDto();
        ProductMaster productMaster = new ProductMaster();
        ClazzAssembler.dtoToEntityMapping(productDto, productMaster);
        productMaster.setActive(Boolean.TRUE);
        productRepository.save(productMaster);
        ClazzAssembler.persistenceObjToDto(productMaster, productResponseDto);
        return productResponseDto;
    }


    @CacheEvict(value = {"findAllProduct", "Products"}, allEntries = true)
    @Override
    public ProductResponseDto updateProduct(ProductDto productDto) throws ComplisutraException {
        ProductMaster productMaster = productRepository.findById(productDto.getProductID())
                .orElseThrow(() -> new ResourceNotFoundException("ProductMaster", "ProductID", productDto.getProductID() + ""));

        ProductResponseDto productResponseDto= new ProductResponseDto();
        ClazzAssembler.dtoToEntityMapping(productDto, productMaster);
        productRepository.save(productMaster);
        ClazzAssembler.persistenceObjToDto(productMaster,productResponseDto);
        return productResponseDto;
    }



    /**
     * @param productID
     * @return
     * @throws ComplisutraException
     */
    @Cacheable(value="Products", key = "#productID")
    @Override
    public ProductDto findProductById(int productID) throws ComplisutraException {
        ProductMaster productMaster = productRepository.findById(productID).orElseThrow(
                () -> new ResourceNotFoundException("Product", "ProductID", productID+"")
        );
        return ClazzAssembler.entityToDtoMapping(productMaster, new ProductDto());
    }

    /**
     * @param productName - Input ProductName for filter
     * @return
     * @throws ComplisutraException
     */
//    @Cacheable(value = "findAllProduct",key= " #productName!= null ? #productName : 'findAllProduct'")
    @Override
    public ProductPaginationResponse findAllProduct(Integer pageNo, Integer pageSize, String productName, Integer departmentID, String departmentName) throws ComplisutraException {
        Pageable pageable = null;
        if (pageSize != null && pageSize.intValue() > 0) {
            pageable = PageRequest.of(pageNo, pageSize);
        }
        ProductPaginationResponse productPaginationResponse =new ProductPaginationResponse();
        Page<Object[]> productMasters = productRepository.findByIsActiveAndProductName(productName, departmentID, departmentName, pageable);
        List<ProductResponseDto> productResponseDtos = getProducts(productMasters);
        productPaginationResponse.setResponse(getPaginationObject(productMasters,productResponseDtos));

        return productPaginationResponse;
    }

    private static List<ProductResponseDto> getProducts(Page<Object[]> productMasters) {
        return productMasters.stream().map(product -> {
            ProductResponseDto productResponseDto = new ProductResponseDto();
            productResponseDto.setProductID(ComplisutraUtil.optInt.apply(product[0]));
            productResponseDto.setProductName(ComplisutraUtil.optString.apply(product[1]));
            productResponseDto.setProductDescription(ComplisutraUtil.optString.apply(product[2]));
            productResponseDto.setProductAttachmentPath(ComplisutraUtil.optString.apply(product[3]));
            productResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(product[4]));
            productResponseDto.setDepartmentID(ComplisutraUtil.optInt.apply(product[5]));
            productResponseDto.setDepartmentName(ComplisutraUtil.optString.apply(product[6]));
            productResponseDto.setCreatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(product[7]));
            productResponseDto.setCreatedBy(ComplisutraUtil.optString.apply(product[8]));
            productResponseDto.setUpdatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(product[9]));
            productResponseDto.setUpdatedBy(ComplisutraUtil.optString.apply(product[10]));
            return productResponseDto;
        }).collect(Collectors.toList());
    }

    private PaginationResponse getPaginationObject(Page<Object[]> scenarios, List<ProductResponseDto> scenarioResponseDtos) {
        PaginationResponse<List<ProductResponseDto>> paginationResponse = new PaginationResponse<>();
        paginationResponse.setPageNo(scenarios.getNumber());
        paginationResponse.setPageSize(scenarios.getSize());
        paginationResponse.setTotalPages(scenarios.getTotalPages());
        paginationResponse.setTotalRecords(scenarios.getTotalElements());
        paginationResponse.setData(scenarioResponseDtos);
        return paginationResponse;
    }

    /**
     * @param productID - Input productID
     * @throws ComplisutraException
     */
    @CacheEvict(value = {"findAllProduct", "Products"}, allEntries = true)
    @Override
    public boolean inActiveProduct(int productID) throws ComplisutraException {
        ProductMaster productMaster = productRepository.findById(productID).orElseThrow(
                () -> new ResourceNotFoundException("ProductMaster","ProductID" ,productID+"")
        );
        productMaster.setActive(Boolean.FALSE);
        productRepository.save(productMaster);
        return true;
    }

    /**
     * @param departmentID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public List<ProductDto> findProductByDeptId(int departmentID) throws ComplisutraException {
        List<ProductMaster> productMasters = productRepository.findByDepartmentIDAndIsActive(departmentID,Boolean.TRUE);
        return productMasters.stream().map(productMaster -> ClazzAssembler.entityToDtoMapping(productMaster,new ProductDto())).collect(Collectors.toList());
    }

    @Override
    public List<ProductResponseDto> fetchCircularProduct(Integer groupCircularID) throws ComplisutraException {
        List<Object[]> circulars = productRepository.findByDepartmentID(groupCircularID);
            return circulars.stream().map(circular->
            {
                ProductResponseDto productResponseDto = new ProductResponseDto();
               productResponseDto.setProductID(ComplisutraUtil.optInt.apply(circular[0]));
                productResponseDto.setProductName(ComplisutraUtil.optString.apply(circular[1]));
                productResponseDto.setProductDescription(ComplisutraUtil.optString.apply(circular[2]));
                productResponseDto.setDepartmentID(ComplisutraUtil.optInt.apply(circular[3]));
                return productResponseDto;
            }).collect(Collectors.toList());
        }
}
