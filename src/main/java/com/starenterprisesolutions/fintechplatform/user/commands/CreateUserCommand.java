package com.starenterprisesolutions.fintechplatform.user.commands;

import com.starenterprisesolutions.fintechplatform.user.domain.KycStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserCommand {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    private String firstName;
    private String lastName;

    @NotBlank(message = "Country is required")
    private String country;

    private String ssn; // encrypted for US users

    @NotNull(message = "KYC status is required")
    @Builder.Default
    private KycStatus kycStatus = KycStatus.NOT_STARTED;
}
