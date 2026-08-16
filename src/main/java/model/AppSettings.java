package model;

public class AppSettings {
    public static final double DEFAULT_USD_EXCHANGE_RATE = 25000.0;

    private String currencySymbol;
    private String datePattern;
    private double usdExchangeRate;

    public AppSettings() {
        this("VND", "dd/MM/yyyy", DEFAULT_USD_EXCHANGE_RATE);
    }

    public AppSettings(String currencySymbol, String datePattern) {
        this(currencySymbol, datePattern, DEFAULT_USD_EXCHANGE_RATE);
    }

    public AppSettings(String currencySymbol, String datePattern, double usdExchangeRate) {
        this.currencySymbol = currencySymbol;
        this.datePattern = datePattern;
        this.usdExchangeRate = usdExchangeRate;
    }

    public String getCurrencySymbol() {
        return currencySymbol;
    }

    public void setCurrencySymbol(String currencySymbol) {
        this.currencySymbol = currencySymbol;
    }

    public String getDatePattern() {
        return datePattern;
    }

    public void setDatePattern(String datePattern) {
        this.datePattern = datePattern;
    }

    public double getUsdExchangeRate() {
        return usdExchangeRate;
    }

    public void setUsdExchangeRate(double usdExchangeRate) {
        this.usdExchangeRate = usdExchangeRate;
    }
}
