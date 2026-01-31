package com.starenterprisesolutions.fintechplatform.investment.queries;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetOrdersQuery {
    private UUID userId;
    private String status;
    private Integer limit;
}