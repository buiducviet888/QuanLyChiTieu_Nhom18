package model;

public class AppSettings {
    private String currencySymbol;
    private String datePattern;

    public AppSettings() {
        this("VND", "dd/MM/yyyy");
    }

    public AppSettings(String currencySymbol, String datePattern) {
        this.currencySymbol = currencySymbol;
        this.datePattern = datePattern;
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
}
