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
public class GetUserInsightsQuery {
    
    private UUID userId;
    private String symbol; // Optional filter
    private String insightType; // Optional filter
    private Integer page = 0;
    private Integer size = 20;
    private Boolean includeArchived = false;
}