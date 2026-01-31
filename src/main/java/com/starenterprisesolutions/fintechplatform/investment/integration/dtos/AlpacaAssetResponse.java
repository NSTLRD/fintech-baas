package com.starenterprisesolutions.fintechplatform.investment.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlpacaAssetResponse {
    private String id;
    private String assetClass;
    private String exchange;
    private String symbol;
    private String name;
    private String status;
    private Boolean tradable;
    private Boolean marginable;
    private Boolean shortable;
    private Boolean fractionable;
    private List<String> attributes;
}