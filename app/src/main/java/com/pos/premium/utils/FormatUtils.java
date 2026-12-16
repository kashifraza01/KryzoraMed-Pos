package com.pos.premium.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FormatUtils {

    
    public static final String CURRENCY_SYMBOL = "Rs ";

    
    private static final ThreadLocal<SimpleDateFormat> dateFormat =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("dd MMM yyyy", Locale.US));
    private static final ThreadLocal<SimpleDateFormat> timeFormat =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("hh:mm a", Locale.US));
    private static final ThreadLocal<SimpleDateFormat> dateTimeFormat =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.US));

    
    public static String formatCurrency(double amount) {
        return CURRENCY_SYMBOL + String.format(Locale.US, "%,.2f", amount);
    }

    
    public static String formatNegativeCurrency(double amount) {
        return "-" + CURRENCY_SYMBOL + String.format(Locale.US, "%,.2f", Math.abs(amount));
    }

    public static String formatDate(long timestamp) {
        return dateFormat.get().format(new Date(timestamp));
    }

    public static String formatTime(long timestamp) {
        return timeFormat.get().format(new Date(timestamp));
    }

    public static String formatDateTime(long timestamp) {
        return dateTimeFormat.get().format(new Date(timestamp));
    }

    public static String getGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            return "Good Morning";
        } else if (hour < 17) {
            return "Good Afternoon";
        } else {
            return "Good Evening";
        }
    }

    public static String formatNumber(int number) {
        if (number >= 1000) {
            return String.format(Locale.US, "%.1fK", number / 1000.0);
        }
        return String.valueOf(number);
    }

    public static String formatPercentage(double value) {
        return String.format(Locale.US, "%.1f%%", value);
    }

    public static String generateTransactionId() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.US);
        String dateStr = sdf.format(new Date());
        
        
        int random = (int) ((System.nanoTime() % 9000L) + 1000);
        return "TXN-" + dateStr + "-" + random;
    }
}
