package lk.ijse.vidanage_transport.model.tables;

public class BookingTbl {
    private String bookingId;
    private String customer;
    private String vehicle;
    private String driver;
    private String hireType;
    private String pickup;
    private String returnDt;
    private double advance;
    private String status;

    public BookingTbl(String bookingId, String customer, String vehicle, String driver,
                      String hireType, String pickup, String returnDt, double advance, String status) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.driver = driver;
        this.hireType = hireType;
        this.pickup = pickup;
        this.returnDt = returnDt;
        this.advance = advance;
        this.status = status;
    }

    public String getBookingId() { return bookingId; }
    public String getCustomer() { return customer; }
    public String getVehicle() { return vehicle; }
    public String getDriver() { return driver; }
    public String getHireType() { return hireType; }
    public String getPickup() { return pickup; }
    public String getReturnDt() { return returnDt; }
    public double getAdvance() { return advance; }
    public String getStatus() { return status; }
}
