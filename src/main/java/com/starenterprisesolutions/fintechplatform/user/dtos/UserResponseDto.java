package com.starenterprisesolutions.fintechplatform.user.dtos;

import com.starenterprisesolutions.fintechplatform.user.domain.KycStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {
    
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String country;
    private KycStatus kycStatus;
    private Boolean active;
    private LocalDateTime kycCompletedAt;
    private LocalDateTime createdAt;
}