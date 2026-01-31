package com.starenterprisesolutions.fintechplatform.investment.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlpacaCalendarResponse {
    private LocalDate date;
    private LocalTime open;
    private LocalTime close;
    private LocalTime sessionOpen;
    private LocalTime sessionClose;
    private LocalDate settlementDate;
}