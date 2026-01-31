package com.starenterprisesolutions.fintechplatform.investment.commands;

import com.starenterprisesolutions.fintechplatform.investment.domain.AccountStatus;
import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccount;
import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccountRepository;
import com.starenterprisesolutions.fintechplatform.investment.integration.AlpacaClient;
import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.AlpacaAccountRequest;
import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.AlpacaAccountResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateInvestmentAccountCommandHandler {
    
    private final InvestmentAccountRepository investmentAccountRepository;
    private final AlpacaClient alpacaClient;
    
    @Transactional
    public String handle(CreateInvestmentAccountCommand command) {
        log.info("Creating investment account for user: {}", command.getUserId());
        
        if (investmentAccountRepository.existsByUserId(command.getUserId())) {
            throw new IllegalStateException("User already has an investment account");
        }
        
        AlpacaAccountRequest alpacaRequest = buildAlpacaAccountRequest(command);
        AlpacaAccountResponse alpacaResponse = alpacaClient.createAccount(alpacaRequest);
        
        InvestmentAccount account = InvestmentAccount.builder()
            .userId(command.getUserId())
            .alpacaAccountId(alpacaResponse.getId())
            .status(AccountStatus.PENDING)
            .build();
            
        account = investmentAccountRepository.save(account);
        
        log.info("Investment account created with ID: {} for user: {}", account.getId(), command.getUserId());
        return account.getId().toString();
    }
    
    private AlpacaAccountRequest buildAlpacaAccountRequest(CreateInvestmentAccountCommand command) {
        return AlpacaAccountRequest.builder()
            .contact(AlpacaAccountRequest.Contact.builder()
                .emailAddress(command.getEmail())
                .phoneNumber(command.getPhoneNumber())
                .streetAddress(List.of(command.getStreetAddress()))
                .city(command.getCity())
                .state(command.getState())
                .postalCode(command.getPostalCode())
                .build())
            .identity(AlpacaAccountRequest.Identity.builder()
                .givenName(command.getFirstName())
                .familyName(command.getLastName())
                .dateOfBirth(command.getDateOfBirth())
                .taxId(command.getTaxId())
                .taxIdType("USA_SSN")
                .countryOfCitizenship("USA")
                .countryOfBirth("USA")
                .countryOfTaxResidence("USA")
                .fundingSource(List.of("employment_income"))
                .build())
            .disclosures(AlpacaAccountRequest.Disclosures.builder()
                .isControlPerson(false)
                .isAffiliatedExchangeOrFinra(false)
                .isPoliticallyExposed(false)
                .immediateFamilyExposed(false)
                .build())
            .agreements(List.of(
                AlpacaAccountRequest.Agreement.builder()
                    .agreement("customer_agreement")
                    .signedAt(LocalDateTime.now())
                    .ipAddress("127.0.0.1")
                    .revision("1.0")
                    .build()))
            .enabledAssets(List.of("us_equity"))
            .build();
    }
}