package com.starenterprisesolutions.fintechplatform.user.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequestDto {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "Keycloak ID is required")
    private String keycloakId;
    
    private String firstName;
    private String lastName;
    
    @NotBlank(message = "Country is required")
    private String country;
    
    private String ssn;
}