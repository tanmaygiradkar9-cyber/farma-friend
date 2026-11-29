package com.framaFriend.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressRequest {

    @Size(max = 30)
    private String label;

    @NotBlank
    @Size(max = 100)
    private String fullName;

    @NotBlank
    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "must be a valid 10 digit mobile number")
    private String phone;

    @NotBlank
    @Size(max = 150)
    private String line1;

    @Size(max = 150)
    private String line2;

    @NotBlank
    @Size(max = 60)
    private String city;

    @NotBlank
    @Size(max = 60)
    private String state;

    @NotBlank
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "must be a valid 6 digit pincode")
    private String pincode;
}
