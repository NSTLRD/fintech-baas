package com.starenterprisesolutions.fintechplatform.remittance.infrastructure;

import com.starenterprisesolutions.fintechplatform.remittance.integration.dtos.FelixPagoWebhookPayload;
import com.starenterprisesolutions.fintechplatform.remittance.services.RemittanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/remittance/webhooks")
@RequiredArgsConstructor
@Slf4j
public class FelixPagoWebhookController {
    private final RemittanceService remittanceService;
    
    @PostMapping("/felix-pago")
    public ResponseEntity<Void> handleFelixPagoWebhook(@RequestBody FelixPagoWebhookPayload payload) {
        try {
            log.info("Received Felix Pago webhook for provider: {}", payload.getProviderId());
            remittanceService.processWebhookNotifications(payload);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error processing Felix Pago webhook", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}