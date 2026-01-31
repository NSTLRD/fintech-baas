package com.starenterprisesolutions.fintechplatform.remittance.queries;

import com.starenterprisesolutions.fintechplatform.remittance.domain.Remittance;
import com.starenterprisesolutions.fintechplatform.remittance.domain.RemittanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetRemittanceQueryHandler {
    private final RemittanceRepository remittanceRepository;

    public List<Remittance> handle(GetRemittanceQuery query) {
        if (query.getRemittanceId() != null) {
            return remittanceRepository.findById(UUID.fromString(query.getRemittanceId()))
                    .map(List::of)
                    .orElse(List.of());
        }

        if (query.getUserId() != null) {
            return remittanceRepository.findByUserId(UUID.fromString(query.getUserId()));
        }

        return List.of();
    }
}