package com.complisutra.product.rest;


import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.product.app.services.model.ProductDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(
        name="CRUD REST APIs for Product in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Product details"
)
@RequestMapping(path="${complisutra.api.url}/v1/product", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IProductRest {

    @Operation(
            summary = "Create Product REST API",
            description = "REST API to create new Product"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "HTTP Status CREATED"
            ),
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
                    )
            )
    }
    )

    @PostMapping("/create")
    public ResponseEntity<ComplisutraApiResponse> createProduct(@Valid @RequestBody ProductDto productDto) throws ComplisutraException;

    @Operation(
            summary = "Update Product REST API",
            description = "REST API to update new Product"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "HTTP Status CREATED"
            ),
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
                    )
            )
    }
    )

    @PostMapping("/update")
    public ResponseEntity<ComplisutraApiResponse> updateProduct(@Valid @RequestBody ProductDto productDto) throws ComplisutraException;



    @Operation(
            summary = "Fetch Product Details REST API",
            description = "REST API to fetch product details based on a product id"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
                    )
            )
    }
    )
    @GetMapping("/fetchByID")
    public ResponseEntity<ComplisutraApiResponse> fetchProductDetails(@RequestParam int productID)  throws ComplisutraException;

    @Operation(
            summary = "Fetch All Product Details REST API",
            description = "REST API to fetch product details based on a request paramaters"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
                    )
            )
    }
    )
    @GetMapping("/fetch")
    public ResponseEntity<ComplisutraApiResponse> fetchProducts(@RequestParam(required = false)  Integer pageNo, @RequestParam(required = false)  Integer pageSize,@RequestParam(required = false) String productName,@RequestParam(required = false) Integer orgID,@RequestParam(required = false) String departmentName)  throws ComplisutraException;




    @Operation(
            summary = "InActive Product REST API",
            description = "REST API to inactive product based on an productID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
                    )
            )
    }
    )

    @DeleteMapping("/inActive")
    public ResponseEntity<ComplisutraApiResponse> inActiveProduct(@RequestParam int productID)  throws ComplisutraException;


    @Operation(
            summary = "Fetch All Product Details for orgId REST API",
            description = "REST API to fetch product details based on a request paramaters"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ComplisutraErrorResponse.class)
                    )
            )
    }
    )
    @GetMapping("/fetchProductsByOrgID")
    public ResponseEntity<ComplisutraApiResponse> fetchProductsByOrgID(@RequestParam int departmentID)  throws ComplisutraException;

    @GetMapping("/fetchCircularProduct")
    public ResponseEntity<ComplisutraApiResponse> fetchCircularProduct(@RequestParam Integer groupCircularID) throws ComplisutraException;

}
