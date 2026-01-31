package com.starenterprisesolutions.fintechplatform.wallet.commands;

import com.starenterprisesolutions.fintechplatform.shared.exception.BusinessException;
import com.starenterprisesolutions.fintechplatform.wallet.domain.Wallet;
import com.starenterprisesolutions.fintechplatform.wallet.domain.WalletRepository;
import com.starenterprisesolutions.fintechplatform.wallet.integration.TatumClient;
import com.starenterprisesolutions.fintechplatform.wallet.integration.dtos.TatumWalletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateWalletCommandHandler {

    private final WalletRepository walletRepository;
    private final TatumClient tatumClient;

    @Transactional
    public String handle(CreateWalletCommand command) {
        log.info("Creating wallet for user: {}", command.getUserId());

        // Check if user already has a wallet
        if (walletRepository.existsByUserId(UUID.fromString(command.getUserId()))) {
            throw new BusinessException("User already has a wallet: " + command.getUserId());
        }

        // Create wallet in Tatum
        TatumWalletResponse tatumWallet = tatumClient.createWallet(command.getUserId());

        // Create local wallet record
        Wallet wallet = Wallet.builder()
                .userId(UUID.fromString(command.getUserId()))
                .tatumAccountId(tatumWallet.getId())
                .currency(command.getCurrency())
                .balance(tatumWallet.getBalance())
                .address(tatumWallet.getAddress()) // Save the Ethereum address
                .active(true)
                .build();

        wallet = walletRepository.save(wallet);

        log.info("Wallet created successfully with ID: {} for user: {}",
                wallet.getId(), command.getUserId());

        return wallet.getId().toString();
    }
}