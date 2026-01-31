package com.starenterprisesolutions.fintechplatform.remittance.queries;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetRemittanceQuery {
    private String userId;
    private String remittanceId;
}