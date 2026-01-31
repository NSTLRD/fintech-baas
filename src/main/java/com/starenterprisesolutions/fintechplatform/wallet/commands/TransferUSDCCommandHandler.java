package com.starenterprisesolutions.fintechplatform.wallet.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starenterprisesolutions.fintechplatform.shared.exception.InsufficientBalanceException;
import com.starenterprisesolutions.fintechplatform.shared.exception.ResourceNotFoundException;
import com.starenterprisesolutions.fintechplatform.shared.exception.UnauthorizedAccessException;
import com.starenterprisesolutions.fintechplatform.wallet.domain.*;
import com.starenterprisesolutions.fintechplatform.wallet.integration.TatumClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransferUSDCCommandHandler {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final TatumClient tatumClient;
    private final ObjectMapper objectMapper;

    @Transactional
    public String handle(TransferUSDCCommand command) {
        log.info("Processing USDC transfer for wallet: {}", command.getWalletId());

        // 1. Validate wallet ownership and balance
        Wallet wallet = walletRepository.findById(UUID.fromString(command.getWalletId()))
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        if (!wallet.getUserId().equals(UUID.fromString(command.getUserId()))) {
            throw new UnauthorizedAccessException("Wallet does not belong to user");
        }

        if (wallet.getBalance().compareTo(command.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient wallet balance");
        }

        // 2. Create pending transaction
        WalletTransaction transaction = WalletTransaction.builder()
                .walletId(wallet.getId())
                .type(TransactionType.WITHDRAWAL)
                .amount(command.getAmount())
                .currency("USDC")
                .status(TransactionStatus.PENDING)
                .toAddress(command.getToAddress())
                .metadata(buildMetadata(command))
                .build();

        transaction = transactionRepository.save(transaction);

        // 3. Deduct balance (optimistic locking)
        wallet.setBalance(wallet.getBalance().subtract(command.getAmount()));
        walletRepository.save(wallet);

        // 4. Submit to Tatum
        try {
            String txHash = tatumClient.transferUSDC(
                    wallet.getTatumAccountId(),
                    command.getToAddress(),
                    command.getAmount());

            transaction.setTxHash(txHash);
            transaction.setStatus(TransactionStatus.PROCESSING);
            transactionRepository.save(transaction);

            log.info("USDC transfer submitted successfully: {}", txHash);
            return transaction.getId().toString();

        } catch (Exception e) {
            log.error("Failed to submit USDC transfer", e);

            // Rollback balance
            wallet.setBalance(wallet.getBalance().add(command.getAmount()));
            walletRepository.save(wallet);

            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setFailureReason(e.getMessage());
            transactionRepository.save(transaction);

            throw e;
        }
    }

    private String buildMetadata(TransferUSDCCommand command) {
        try {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("memo", command.getMemo());
            metadata.put("timestamp", LocalDateTime.now());
            return objectMapper.writeValueAsString(metadata);
        } catch (Exception e) {
            log.warn("Failed to serialize metadata", e);
            return "{}";
        }
    }
}