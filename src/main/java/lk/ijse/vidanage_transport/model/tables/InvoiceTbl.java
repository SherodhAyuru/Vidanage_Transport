package lk.ijse.vidanage_transport.model.tables;

public class InvoiceTbl {
    private String invoiceId;
    private String agreementId;
    private String bookingId;
    private String customer;
    private String issueDate;
    private double totalAmount;
    private double paidAmount;
    private double balance;

    public InvoiceTbl(String invoiceId, String agreementId, String bookingId, String customer,
                      String issueDate, double totalAmount, double paidAmount, double balance) {
        this.invoiceId = invoiceId;
        this.agreementId = agreementId;
        this.bookingId = bookingId;
        this.customer = customer;
        this.issueDate = issueDate;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.balance = balance;
    }

    public String getInvoiceId() { return invoiceId; }
    public String getAgreementId() { return agreementId; }
    public String getBookingId() { return bookingId; }
    public String getCustomer() { return customer; }
    public String getIssueDate() { return issueDate; }
    public double getTotalAmount() { return totalAmount; }
    public double getPaidAmount() { return paidAmount; }
    public double getBalance() { return balance; }
}
