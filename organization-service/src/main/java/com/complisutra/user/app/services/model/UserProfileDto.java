package com.complisutra.user.app.services.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author payal bopche
 */

@Data
@Schema(
        name = "User",
        description = "Schema to hold User information"
)
public class UserProfileDto implements Serializable {


    @Schema(
            description = "User ID", example = "0"
    )
    private int userID;

    @Schema(
            description = "User Name", example = "KUKU321"
    )
    private String userName;

    @NotEmpty(message = "prefix can not be a null or empty")
    @Schema(
            description = "prefix for User", example = "Mr."
    )
    private String prefix;

    @NotEmpty(message = "first name can not be a null or empty")
    @Pattern(
            regexp = "^[a-zA-Z]+$",
            message = "first name can only contain letters"
    )
    @Schema(
            description = "first name for User", example = "kuku"
    )
    private String firstName;

    @Schema(
            description = "middle name for User", example = "kumar"
    )
    @Pattern(
            regexp = "^[a-zA-Z]+$",
            message = "middle name can only contain letters"
    )
    private String middleName;

    @NotEmpty(message = "last name can not be a null or empty")
    @Schema(
            description = "last name for User", example = "panda"
    )
    @Pattern(
            regexp = "^[a-zA-Z]+$",
            message = "last name can only contain letters"
    )
    private String lastName;

    //@NotEmpty(message = "last name can not be a null or empty")
    @Schema(
            description = "User Date of birth", example = "01-10-1999"
    )
    private String dob;

    @NotEmpty(message = "country can not be a null or empty")
    @Schema(
            description = "country for User", example = "India"
    )
    private String country;

    @NotEmpty(message = "state can not be a null or empty")
    @Schema(
            description = "state for User", example = "Maharashtra"
    )
    private String state;

    @NotEmpty(message = "city can not be a null or empty")
    @Schema(
            description = "city for User", example = "Mumbai"
    )
    private String city;

    @NotEmpty(message = "Address can not be a null or empty")
    @Schema(
            description = "Address for User", example = "ward no 1,xyz marg, mumbai "
    )
    private String address;

    @NotEmpty(message = "email can not be a null or empty")
    @Email(message = "Email address should be a valid value")
    @Schema(
            description = "email for User", example = "abc@gmail.com"
    )
    private String email;

    @NotEmpty(message = "Mobile number can not be a null or empty")
    @Pattern(regexp = "(^$|[0-9]{10})", message = "Mobile number must be 10 digits")
    @Schema(
            description = "Mobile number for User", example = "1231231231"
    )
    private String mobileNo;


    @Pattern(regexp = "(^$|[0-9]{10})", message = "Whatsapp Mobile number must be 10 digits")
    @Schema(
            description = "Whatsapp Mobile number for User", example = "1231231231"
    )
    private String whatsappMobileNo;

    @NotNull(message = "Organisation id can not be a null")
    @Schema(
            description = "Organisation for User", example = "1"
    )
    private int organisationID;

    @NotEmpty(message = "department id can not be a null or empty")
    List<Integer> departmentIDs = new ArrayList<>();

    List<Integer> organisationIDs = new ArrayList<>();

}
