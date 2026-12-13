package lk.ijse.vidanage_transport.model.tables;

public class DriverTbl {
    private int driverId;
    private String name;
    private String nic;
    private String phone;
    private String licenceNo;
    private String licenceExpiry;
    private double dailyCharge;
    private String status;

    public DriverTbl(int driverId, String name, String nic, String phone,
                     String licenceNo, String licenceExpiry, double dailyCharge, String status) {
        this.driverId = driverId;
        this.name = name;
        this.nic = nic;
        this.phone = phone;
        this.licenceNo = licenceNo;
        this.licenceExpiry = licenceExpiry;
        this.dailyCharge = dailyCharge;
        this.status = status;
    }

    public int getDriverId() { return driverId; }
    public String getName() { return name; }
    public String getNic() { return nic; }
    public String getPhone() { return phone; }
    public String getLicenceNo() { return licenceNo; }
    public String getLicenceExpiry() { return licenceExpiry; }
    public double getDailyCharge() { return dailyCharge; }
    public String getStatus() { return status; }
}
