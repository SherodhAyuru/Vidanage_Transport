package lk.ijse.vidanage_transport.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Driver {
    private int driverId;
    private String name;
    private String nic;
    private String phone;
    private String licenceNo;
    private LocalDate licenceExpiry;
    private BigDecimal dailyCharge;
    private String status;

    public Driver() {
    }

    public int getDriverId() { return driverId; }
    public void setDriverId(int driverId) { this.driverId = driverId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNic() { return nic; }
    public void setNic(String nic) { this.nic = nic; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLicenceNo() { return licenceNo; }
    public void setLicenceNo(String licenceNo) { this.licenceNo = licenceNo; }
    public LocalDate getLicenceExpiry() { return licenceExpiry; }
    public void setLicenceExpiry(LocalDate licenceExpiry) { this.licenceExpiry = licenceExpiry; }
    public BigDecimal getDailyCharge() { return dailyCharge; }
    public void setDailyCharge(BigDecimal dailyCharge) { this.dailyCharge = dailyCharge; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
