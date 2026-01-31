package com.starenterprisesolutions.fintechplatform.investment.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlpacaClockResponse {
    private LocalDateTime timestamp;
    private Boolean isOpen;
    private LocalDateTime nextOpen;
    private LocalDateTime nextClose;
}