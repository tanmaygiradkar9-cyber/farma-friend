package com.framaFriend.backend.dto;



import com.framaFriend.backend.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class RegisterRequest {

     @NotBlank 
    @Size(max = 100)
    private String name;
    @Email 
    @NotBlank 
    private String email;

        @NotBlank
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
            message = "must be 8 to 72 characters with at least one letter and one digit")
    private String password;
   
    @NotNull 
    private Role role;

    
}
 
