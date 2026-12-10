package com.habitflow.DTO;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegistrationRequest {

    @NotBlank(message="Name is required")
    @Size(min=3 ,max=100,message = "name is manimum 3 and maximum 100 characters")
    private String name;

    @NotBlank(message="Email is required")
    @Email(message = "provided correct email")
    @Size(max=255,message = "Email must not exceed 255 characters")
    private String email;

    @NotBlank(message="Password is required")
    @Size(min = 8,max=100,message = "password must be minimum 8 characters and maximum 100 characters" )
    private String password;

    @Size(max = 100, message = "Timezone must not exceed 100 characters")
    private String timeZone;
}
