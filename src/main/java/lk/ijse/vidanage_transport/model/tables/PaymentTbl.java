package lk.ijse.vidanage_transport.model.tables;

public class PaymentTbl {
    private String paymentId;
    private String bookingId;
    private String customer;
    private String date;
    private String paymentType;
    private String method;
    private double amount;

    public PaymentTbl(String paymentId, String bookingId, String customer, String date,
                      String paymentType, String method, double amount) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.customer = customer;
        this.date = date;
        this.paymentType = paymentType;
        this.method = method;
        this.amount = amount;
    }

    public String getPaymentId() { return paymentId; }
    public String getBookingId() { return bookingId; }
    public String getCustomer() { return customer; }
    public String getDate() { return date; }
    public String getPaymentType() { return paymentType; }
    public String getMethod() { return method; }
    public double getAmount() { return amount; }
}
