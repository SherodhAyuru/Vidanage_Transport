package lk.ijse.vidanage_transport.model.tables;

public class HireTbl {
    private String agreementId;
    private String bookingId;
    private String customer;
    private String vehicle;
    private String issueDate;
    private int startMeter;
    private String endMeter;
    private double totalAmount;
    private String status;

    public HireTbl(String agreementId, String bookingId, String customer, String vehicle,
                   String issueDate, int startMeter, String endMeter, double totalAmount, String status) {
        this.agreementId = agreementId;
        this.bookingId = bookingId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.issueDate = issueDate;
        this.startMeter = startMeter;
        this.endMeter = endMeter;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public String getAgreementId() { return agreementId; }
    public String getBookingId() { return bookingId; }
    public String getCustomer() { return customer; }
    public String getVehicle() { return vehicle; }
    public String getIssueDate() { return issueDate; }
    public int getStartMeter() { return startMeter; }
    public String getEndMeter() { return endMeter; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
}
