package com.starenterprisesolutions.fintechplatform.investment.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlpacaCreateAccountRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String country;
    private String phoneNumber;
    private String ssn; // for US residents
}