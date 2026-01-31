package com.starenterprisesolutions.fintechplatform.wallet.queries;

import com.starenterprisesolutions.fintechplatform.shared.exception.ResourceNotFoundException;
import com.starenterprisesolutions.fintechplatform.shared.exception.UnauthorizedAccessException;
import com.starenterprisesolutions.fintechplatform.wallet.domain.Wallet;
import com.starenterprisesolutions.fintechplatform.wallet.domain.WalletRepository;
import com.starenterprisesolutions.fintechplatform.wallet.domain.WalletTransaction;
import com.starenterprisesolutions.fintechplatform.wallet.domain.WalletTransactionRepository;
import com.starenterprisesolutions.fintechplatform.wallet.dtos.TransactionHistoryResponseDto;
import com.starenterprisesolutions.fintechplatform.wallet.dtos.TransactionResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetTransactionHistoryQueryHandler {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public TransactionHistoryResponseDto handle(GetTransactionHistoryQuery query) {
        log.debug("Fetching transaction history for wallet: {}", query.getWalletId());

        // Validate wallet ownership
        Wallet wallet = walletRepository.findById(UUID.fromString(query.getWalletId()))
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        if (!wallet.getUserId().equals(UUID.fromString(query.getUserId()))) {
            throw new UnauthorizedAccessException("Wallet does not belong to user");
        }

        PageRequest pageRequest = PageRequest.of(query.getPage(), query.getSize());
        Page<WalletTransaction> transactionsPage = transactionRepository
                .findByWalletIdOrderByCreatedAtDesc(UUID.fromString(query.getWalletId()), pageRequest);

        List<TransactionResponseDto> transactions = transactionsPage.getContent().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return TransactionHistoryResponseDto.builder()
                .transactions(transactions)
                .totalPages(transactionsPage.getTotalPages())
                .totalElements(transactionsPage.getTotalElements())
                .currentPage(transactionsPage.getNumber())
                .size(transactionsPage.getSize())
                .build();
    }

    private TransactionResponseDto mapToDto(WalletTransaction transaction) {
        return TransactionResponseDto.builder()
                .id(transaction.getId().toString())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .fee(transaction.getFee())
                .currency(transaction.getCurrency())
                .status(transaction.getStatus())
                .txHash(transaction.getTxHash())
                .toAddress(transaction.getToAddress())
                .createdAt(transaction.getCreatedAt())
                .completedAt(transaction.getCompletedAt())
                .build();
    }
}