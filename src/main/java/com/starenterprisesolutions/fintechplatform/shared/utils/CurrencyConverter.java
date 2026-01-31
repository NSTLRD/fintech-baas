package com.starenterprisesolutions.fintechplatform.shared.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class CurrencyConverter {
    
    private static final int CURRENCY_SCALE = 2;
    private static final int CRYPTO_SCALE = 6;
    
    private CurrencyConverter() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    public static BigDecimal roundCurrency(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return amount.setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);
    }
    
    public static BigDecimal roundCrypto(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return amount.setScale(CRYPTO_SCALE, RoundingMode.HALF_UP);
    }
    
    public static BigDecimal convertUSDCToUSD(BigDecimal usdcAmount, BigDecimal exchangeRate) {
        if (usdcAmount == null || exchangeRate == null) {
            return BigDecimal.ZERO;
        }
        return roundCurrency(usdcAmount.multiply(exchangeRate));
    }
    
    public static BigDecimal convertUSDToUSDC(BigDecimal usdAmount, BigDecimal exchangeRate) {
        if (usdAmount == null || exchangeRate == null || exchangeRate.equals(BigDecimal.ZERO)) {
            return BigDecimal.ZERO;
        }
        return roundCrypto(usdAmount.divide(exchangeRate, CRYPTO_SCALE, RoundingMode.HALF_UP));
    }
    
    public static boolean isPositive(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public static boolean isGreaterThan(BigDecimal amount1, BigDecimal amount2) {
        return amount1 != null && amount2 != null && amount1.compareTo(amount2) > 0;
    }
    
    public static boolean isGreaterThanOrEqual(BigDecimal amount1, BigDecimal amount2) {
        return amount1 != null && amount2 != null && amount1.compareTo(amount2) >= 0;
    }
}