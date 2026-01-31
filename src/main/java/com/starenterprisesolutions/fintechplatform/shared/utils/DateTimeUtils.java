package com.starenterprisesolutions.fintechplatform.shared.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public final class DateTimeUtils {
    
    public static final String DEFAULT_DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    public static final ZoneId UTC = ZoneId.of("UTC");
    
    private DateTimeUtils() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_FORMAT));
    }
    
    public static LocalDateTime parseDateTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dateTimeString, DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_FORMAT));
    }
    
    public static ZonedDateTime nowUTC() {
        return ZonedDateTime.now(UTC);
    }
    
    public static LocalDateTime nowLocalDateTime() {
        return LocalDateTime.now(UTC);
    }
    
    public static boolean isBusinessDay(LocalDateTime dateTime) {
        return dateTime.getDayOfWeek().getValue() <= 5; // Monday to Friday
    }
}