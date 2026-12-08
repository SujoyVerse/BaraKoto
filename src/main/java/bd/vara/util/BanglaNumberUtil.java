package bd.vara.util;

import java.text.DecimalFormat;

/**
 * Utility class for Bangla numeral formatting, currency display, and geographic calculations.
 */
public final class BanglaNumberUtil {

    private static final char[] BANGLA_DIGITS = {'০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'};

    private BanglaNumberUtil() {
    }

    public static String toBanglaDigits(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(BANGLA_DIGITS[c - '0']);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String toEnglishDigits(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '০' && c <= '৯') {
                sb.append((char) ('0' + (c - '০')));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String formatTaka(int amount) {
        return "৳" + toBanglaDigits(formatWithBanglaCommas(Math.max(0, amount)));
    }

    public static String formatNumber(int value) {
        return toBanglaDigits(formatWithBanglaCommas(value));
    }

    public static String formatDecimal(double value, int decimals) {
        String pattern = decimals <= 0 ? "0" : "0." + "0".repeat(decimals);
        DecimalFormat df = new DecimalFormat(pattern);
        return toBanglaDigits(df.format(value));
    }

    public static String formatDurationBn(int totalMinutes) {
        if (totalMinutes < 1) {
            return "১ মিনিট";
        }
        if (totalMinutes < 60) {
            return toBanglaDigits(String.valueOf(totalMinutes)) + " মিনিট";
        }
        int hours = totalMinutes / 60;
        int mins = totalMinutes % 60;
        if (mins == 0) {
            return toBanglaDigits(String.valueOf(hours)) + " ঘণ্টা";
        }
        return toBanglaDigits(String.valueOf(hours)) + " ঘণ্টা " + toBanglaDigits(String.valueOf(mins)) + " মি.";
    }

    private static String formatWithBanglaCommas(int number) {
        String s = String.valueOf(Math.abs(number));
        String sign = number < 0 ? "-" : "";
        if (s.length() <= 3) {
            return sign + s;
        }
        String lastThree = s.substring(s.length() - 3);
        String rest = s.substring(0, s.length() - 3);
        StringBuilder sb = new StringBuilder();
        int len = rest.length();
        for (int i = 0; i < len; i++) {
            sb.append(rest.charAt(i));
            int posFromRight = len - 1 - i;
            if (posFromRight > 0 && posFromRight % 2 == 0) {
                sb.append(',');
            }
        }
        sb.append(',').append(lastThree);
        return sign + sb;
    }

    /**
     * Haversine great-circle distance between two coordinates in kilometers.
     */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0088;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public static int roundToStep(double amount, int step) {
        if (step <= 1) {
            return (int) Math.round(amount);
        }
        return (int) (Math.round(amount / step) * step);
    }
}
