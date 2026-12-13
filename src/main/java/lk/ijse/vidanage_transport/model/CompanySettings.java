package lk.ijse.vidanage_transport.model;

public class CompanySettings {
    private int settingId = 1;
    private String companyName;
    private String contact;
    private String address;
    private String brTaxNo;
    private String invoiceFooter;
    private String currency;
    private int alertDaysBefore;
    private boolean autoPrintInvoice;
    private boolean enableExpiryAlerts;

    public CompanySettings() {
    }

    public int getSettingId() { return settingId; }
    public void setSettingId(int settingId) { this.settingId = settingId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getBrTaxNo() { return brTaxNo; }
    public void setBrTaxNo(String brTaxNo) { this.brTaxNo = brTaxNo; }
    public String getInvoiceFooter() { return invoiceFooter; }
    public void setInvoiceFooter(String invoiceFooter) { this.invoiceFooter = invoiceFooter; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public int getAlertDaysBefore() { return alertDaysBefore; }
    public void setAlertDaysBefore(int alertDaysBefore) { this.alertDaysBefore = alertDaysBefore; }
    public boolean isAutoPrintInvoice() { return autoPrintInvoice; }
    public void setAutoPrintInvoice(boolean autoPrintInvoice) { this.autoPrintInvoice = autoPrintInvoice; }
    public boolean isEnableExpiryAlerts() { return enableExpiryAlerts; }
    public void setEnableExpiryAlerts(boolean enableExpiryAlerts) { this.enableExpiryAlerts = enableExpiryAlerts; }
}
