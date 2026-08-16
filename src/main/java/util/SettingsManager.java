package util;

import model.AppSettings;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Properties;

public final class SettingsManager {
    private static final Path SETTINGS_PATH = Paths.get("config", "app-settings.properties");
    private static final String KEY_CURRENCY = "currency.symbol";
    private static final String KEY_DATE_PATTERN = "date.pattern";
    private static final String KEY_USD_EXCHANGE_RATE = "currency.usd.rate";

    private SettingsManager() {
    }

    public static AppSettings loadSettings() {
        AppSettings defaults = new AppSettings();
        if (!Files.exists(SETTINGS_PATH)) {
            return defaults;
        }

        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(SETTINGS_PATH)) {
            properties.load(in);
            return new AppSettings(
                    normalizeCurrency(properties.getProperty(KEY_CURRENCY, defaults.getCurrencySymbol())),
                    properties.getProperty(KEY_DATE_PATTERN, defaults.getDatePattern()),
                    parseExchangeRate(properties.getProperty(KEY_USD_EXCHANGE_RATE),
                            defaults.getUsdExchangeRate())
            );
        } catch (IOException e) {
            System.err.println("Loi doc cai dat he thong: " + e.getMessage());
            return defaults;
        }
    }

    public static boolean saveSettings(AppSettings settings) {
        try {
            Files.createDirectories(SETTINGS_PATH.getParent());
            Properties properties = new Properties();
            properties.setProperty(KEY_CURRENCY, normalizeCurrency(settings.getCurrencySymbol()));
            properties.setProperty(KEY_DATE_PATTERN, settings.getDatePattern());
            properties.setProperty(KEY_USD_EXCHANGE_RATE,
                    Double.toString(validExchangeRate(settings.getUsdExchangeRate())));

            try (OutputStream out = Files.newOutputStream(SETTINGS_PATH)) {
                properties.store(out, "Application settings");
            }
            return true;
        } catch (IOException e) {
            System.err.println("Loi luu cai dat he thong: " + e.getMessage());
            return false;
        }
    }

    public static String normalizeCurrency(String value) {
        if (value == null) {
            return "VND";
        }

        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (normalized.equals("$") || normalized.equals("USD")) {
            return "USD";
        }
        if (normalized.equals("Đ") || normalized.equals("D") || normalized.equals("VNĐ") || normalized.equals("VND")) {
            return "VND";
        }
        return "VND";
    }

    public static String formatCurrency(double amount, AppSettings settings) {
        String currency = normalizeCurrency(settings != null ? settings.getCurrencySymbol() : null);
        if ("USD".equals(currency)) {
            DecimalFormatSymbols usdSymbols = new DecimalFormatSymbols(Locale.US);
            usdSymbols.setGroupingSeparator(',');
            usdSymbols.setDecimalSeparator('.');
            DecimalFormat usdFormat = new DecimalFormat("#,##0.00", usdSymbols);
            return "$" + usdFormat.format(amount / getUsdExchangeRate(settings));
        }

        DecimalFormatSymbols vndSymbols = new DecimalFormatSymbols(Locale.US);
        vndSymbols.setGroupingSeparator(',');
        DecimalFormat vndFormat = new DecimalFormat("#,##0", vndSymbols);
        return vndFormat.format(amount) + " VND";
    }

    /** Converts an amount stored in VND to the currency selected for display. */
    public static double convertCurrency(double amountInVnd, AppSettings settings) {
        return isUsd(settings) ? amountInVnd / getUsdExchangeRate(settings) : amountInVnd;
    }

    public static boolean isUsd(AppSettings settings) {
        return "USD".equals(normalizeCurrency(settings != null ? settings.getCurrencySymbol() : null));
    }

    public static String getCurrencyCode(AppSettings settings) {
        return isUsd(settings) ? "USD" : "VND";
    }

    public static double getUsdExchangeRate(AppSettings settings) {
        return validExchangeRate(settings != null
                ? settings.getUsdExchangeRate()
                : AppSettings.DEFAULT_USD_EXCHANGE_RATE);
    }

    public static String formatDate(LocalDate date, AppSettings settings) {
        return date.format(DateTimeFormatter.ofPattern(settings.getDatePattern()));
    }

    public static String getCurrencyHint(AppSettings settings) {
        String currency = normalizeCurrency(settings != null ? settings.getCurrencySymbol() : null);
        if ("USD".equals(currency)) {
            DecimalFormat rateFormat = new DecimalFormat("#,##0.##",
                    DecimalFormatSymbols.getInstance(Locale.US));
            return "Hiển thị theo USD, quy đổi từ dữ liệu gốc VND (1 USD = "
                    + rateFormat.format(getUsdExchangeRate(settings)) + " VND).";
        }
        return "Hiển thị theo VND, cũng là đơn vị gốc lưu trong hệ thống.";
    }

    private static double parseExchangeRate(String value, double fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return validExchangeRate(Double.parseDouble(value.trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double validExchangeRate(double value) {
        return Double.isFinite(value) && value > 0
                ? value
                : AppSettings.DEFAULT_USD_EXCHANGE_RATE;
    }
}
