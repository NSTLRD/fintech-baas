package com.starenterprisesolutions.fintechplatform.remittance.dtos;

import com.starenterprisesolutions.fintechplatform.remittance.domain.PayoutMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryResponseDto {
    
    private String id;
    private String firstName;
    private String lastName;
    private String country;
    private PayoutMethod payoutMethod;
    private Boolean active;
    private LocalDateTime createdAt;
}