package com.framaFriend.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileUpdateRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    // Optional: send null to clear it
    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "must be a valid 10 digit mobile number")
    private String phone;

    @Size(max = 60)
    private String city;

    @Size(max = 60)
    private String state;
}
