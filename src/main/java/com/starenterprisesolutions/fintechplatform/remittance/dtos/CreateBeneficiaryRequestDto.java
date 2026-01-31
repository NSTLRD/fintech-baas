package com.starenterprisesolutions.fintechplatform.remittance.dtos;

import com.starenterprisesolutions.fintechplatform.remittance.domain.PayoutMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBeneficiaryRequestDto {
    
    @NotBlank(message = "First name is required")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    private String lastName;
    
    @NotBlank(message = "Country is required")
    private String country;
    
    @NotNull(message = "Payout method is required")
    private PayoutMethod payoutMethod;
    
    @NotBlank(message = "Account details are required")
    private String accountDetails; // JSON string
}