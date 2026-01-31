package com.starenterprisesolutions.fintechplatform.wallet.infrastructure;

import com.starenterprisesolutions.fintechplatform.wallet.integration.dtos.TatumWebhookPayload;
import com.starenterprisesolutions.fintechplatform.wallet.services.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallet/webhooks")
@RequiredArgsConstructor
@Slf4j
public class TatumWebhookController {
    private final WalletService walletService;
    
    @PostMapping("/tatum")
    public ResponseEntity<Void> handleTatumWebhook(@RequestBody TatumWebhookPayload payload) {
        try {
            log.info("Received Tatum webhook for transaction: {}", payload.getData().getHash());
            walletService.processWebhookNotification(payload);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error processing Tatum webhook", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}