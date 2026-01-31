package com.starenterprisesolutions.fintechplatform.wallet.queries;

import com.starenterprisesolutions.fintechplatform.shared.exception.ResourceNotFoundException;
import com.starenterprisesolutions.fintechplatform.shared.exception.UnauthorizedAccessException;
import com.starenterprisesolutions.fintechplatform.wallet.domain.Wallet;
import com.starenterprisesolutions.fintechplatform.wallet.domain.WalletRepository;
import com.starenterprisesolutions.fintechplatform.wallet.dtos.WalletResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetWalletBalanceQueryHandler {

    private final WalletRepository walletRepository;

    @Transactional(readOnly = true)
    public WalletResponseDto handle(GetWalletBalanceQuery query) {
        log.debug("Fetching wallet balance for user: {}", query.getUserId());

        Wallet wallet;

        // If walletId is provided, find by ID
        if (query.getWalletId() != null && !query.getWalletId().isEmpty()) {
            wallet = walletRepository.findById(UUID.fromString(query.getWalletId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

            if (!wallet.getUserId().equals(UUID.fromString(query.getUserId()))) {
                throw new UnauthorizedAccessException("Wallet does not belong to user");
            }
        } else {
            // Find by userId
            wallet = walletRepository.findByUserId(UUID.fromString(query.getUserId()))
                    .stream()
                    .filter(Wallet::getActive)
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("No active wallet found for user"));
        }

        return WalletResponseDto.builder()
                .id(wallet.getId().toString())
                .userId(wallet.getUserId().toString())
                .currency(wallet.getCurrency())
                .balance(wallet.getBalance())
                .address(wallet.getAddress())
                .active(wallet.getActive())
                .createdAt(wallet.getCreatedAt())
                .build();
    }
}