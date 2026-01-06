package com.complisutra.user.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.user.app.services.model.UserProfileDto;
import com.complisutra.user.app.services.model.UserRoleMappingDto;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @author payal bopche
 */

@Tag(
        name = "CRUD REST APIs for User in Complisutra",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE User details"
)
@RequestMapping(path="${complisutra.api.url}/v1/user", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface IUserRest {

    @Operation(
            summary = "Create User REST API",
            description = "REST API to create new User"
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
    public ResponseEntity<ComplisutraApiResponse> createNUpdateUserProfile(@Valid @RequestBody UserProfileDto userProfileDto) throws ComplisutraException;

    @Operation(
            summary = "Fetch User Details REST API",
            description = "REST API to fetch User details based on a User id"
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
    public ResponseEntity<ComplisutraApiResponse> fetchUserProfileDetails(@RequestParam
                                                               int userID)  throws ComplisutraException;

    @Operation(
            summary = "Fetch User Details REST API",
            description = "REST API to fetch User details based on a User Code"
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
    @GetMapping("/fetchByUserCode")
    public ResponseEntity<ComplisutraApiResponse> fetchUserProfileByUserCode(@RequestParam
                                                               String userCode)  throws ComplisutraException;

    @Operation(
            summary = "Fetch All User Details REST API",
            description = "REST API to fetch User details based on a request paramaters"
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
    public ResponseEntity<ComplisutraApiResponse> fetchUserProfiles(@RequestParam(required = false)  int organisationID, @RequestParam(required = false) String userName,
        @RequestParam(required = false) int pageNumber,
        @RequestParam(required = false) int pageSize,
        @RequestParam(required = false) String sort,
        @RequestParam(required = false) String departmentName,
        @RequestParam(required = false) String userFirstName)  throws ComplisutraException;

    @Operation(
            summary = "InActive User REST API",
            description = "REST API to inactive User based on an UserID"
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
    public ResponseEntity<ComplisutraApiResponse> inActiveUserProfile(@RequestParam
                                                                int userID)  throws ComplisutraException;



    @Operation(
            summary = "Fetch All Role groups REST API",
            description = "REST API to fetch Role groups"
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
        @GetMapping("/fetchRoleGroups")
    public ResponseEntity<ComplisutraApiResponse> fetchRoleGroups()  throws ComplisutraException;

    @Operation(
            summary = "Fetch All Role details REST API",
            description = "REST API to fetch Role details by role group "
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
    @GetMapping("/fetchRolesByRoleGroup")
    public ResponseEntity<ComplisutraApiResponse> fetchRolesByRoleGroup(@RequestParam(required = true) String roleGroup )  throws ComplisutraException;


    @Operation(
            summary = "Create User role mapping REST API",
            description = "REST API to mapping roles to user"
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
    @PostMapping("/userRoleMapping")
    public ResponseEntity<ComplisutraApiResponse> userRoleMapping(@Valid @RequestBody UserRoleMappingDto userRoleMappingDto) throws ComplisutraException;


    @Operation(
            summary = "Fetch All Role details REST API",
            description = "REST API to fetch Role details by role group "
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
    @GetMapping("/fetchUserRoles")
    public ResponseEntity<ComplisutraApiResponse> fetchUserRoles(@RequestParam(required = true) int userID )  throws ComplisutraException;

    @Operation(
            summary = "Remove user role REST API",
            description = "REST API to remove user roles by user id  and role id"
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
    @GetMapping("/removeUserRole")
    public ResponseEntity<ComplisutraApiResponse> removeUserRole(@RequestParam(required = true) int userID,
                                             @RequestParam(required = true) int roleID)  throws ComplisutraException;

    @GetMapping("/getListByRole")
    public ResponseEntity<ComplisutraApiResponse> getListByRole(@RequestParam(required = false) String[] roles,@RequestParam(required = false) Integer organisationID)  throws ComplisutraException;


    @Operation(
            summary = "Fetch All Roles details REST API",
            description = "REST API to fetch Roles details by role group "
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
    @GetMapping("/fetchAllRole")
    public ResponseEntity<ComplisutraApiResponse> getRoleNameAndGroup()  throws ComplisutraException;


    @Operation(
            summary = "delete role REST API",
            description = "REST API to remove roles"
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
    @DeleteMapping("/inActiveRole")
    public ResponseEntity<ComplisutraApiResponse> inActiveRole(@RequestParam Integer roleID)  throws ComplisutraException;

//    @PostMapping(value="/uploadUserExcel" ,consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public ResponseEntity<ComplisutraApiResponse> uploadUserExcel(@RequestParam("file") MultipartFile file) throws ComplisutraException, IOException;
//
//    @GetMapping("/downloadExcelFile")
//    public ResponseEntity<byte[]> downloadFile(@RequestParam String organisationName) throws ComplisutraException, IOException;

}
