package com.starenterprisesolutions.fintechplatform.remittance.api;

import com.starenterprisesolutions.fintechplatform.remittance.commands.SendRemittanceCommand;
import com.starenterprisesolutions.fintechplatform.remittance.dtos.RemittanceResponseDto;
import com.starenterprisesolutions.fintechplatform.remittance.dtos.SendRemittanceRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/remittance")
@RequiredArgsConstructor
@Tag(name = "Remittance", description = "Money Remittance to LATAM")
@SecurityRequirement(name = "bearerAuth")
public class RemittanceController {

    @PostMapping("/send")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Send remittance to beneficiary")
    public ResponseEntity<RemittanceResponseDto> sendRemittance(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SendRemittanceRequestDto request) {
        
        String userId = jwt.getSubject();
        
        SendRemittanceCommand command = SendRemittanceCommand.builder()
            .userId(userId)
            .beneficiaryId(request.getBeneficiaryId())
            .sourceAmount(request.getAmount())
            .sourceCurrency(request.getCurrency())
            .build();
        
        // TODO: Implement handler
        return ResponseEntity.ok(RemittanceResponseDto.builder()
            .id("temp-id")
            .status(com.starenterprisesolutions.fintechplatform.remittance.domain.RemittanceStatus.CREATED)
            .build());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get remittance details")
    public ResponseEntity<RemittanceResponseDto> getRemittance(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String id) {
        
        String userId = jwt.getSubject();
        
        // TODO: Implement query handler
        return ResponseEntity.ok(RemittanceResponseDto.builder()
            .id(id)
            .status(com.starenterprisesolutions.fintechplatform.remittance.domain.RemittanceStatus.IN_PROGRESS)
            .build());
    }
}