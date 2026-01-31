package com.starenterprisesolutions.fintechplatform.wallet.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TatumHDWalletResponse {
    private String mnemonic;
    private String xpub;
}