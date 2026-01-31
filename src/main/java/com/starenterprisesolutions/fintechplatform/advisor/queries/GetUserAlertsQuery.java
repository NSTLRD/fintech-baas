package com.starenterprisesolutions.fintechplatform.advisor.queries;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetUserAlertsQuery {
    
    private UUID userId;
    private Boolean activeOnly = true;
    private String symbol; // Optional filter
}