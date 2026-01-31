package com.starenterprisesolutions.fintechplatform.investment.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlpacaAccountRequest {
    private Contact contact;
    private Identity identity;
    private Disclosures disclosures;
    private List<Agreement> agreements;
    private List<Document> documents;
    private TrustedContact trustedContact;
    private List<String> enabledAssets;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Contact {
        private String emailAddress;
        private String phoneNumber;
        private List<String> streetAddress;
        private String unit;
        private String city;
        private String state;
        private String postalCode;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Identity {
        private String givenName;
        private String familyName;
        private LocalDate dateOfBirth;
        private String taxId;
        private String taxIdType;
        private String countryOfCitizenship;
        private String countryOfBirth;
        private String countryOfTaxResidence;
        private List<String> fundingSource;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Disclosures {
        private Boolean isControlPerson;
        private Boolean isAffiliatedExchangeOrFinra;
        private Boolean isPoliticallyExposed;
        private Boolean immediateFamilyExposed;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Agreement {
        private String agreement;
        private LocalDateTime signedAt;
        private String ipAddress;
        private String revision;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Document {
        private String documentType;
        private String documentSubType;
        private String content;
        private String mimeType;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrustedContact {
        private String givenName;
        private String familyName;
        private String emailAddress;
    }
}