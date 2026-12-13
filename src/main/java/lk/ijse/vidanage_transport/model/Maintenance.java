package lk.ijse.vidanage_transport.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Maintenance {
    private int maintenanceId;
    private int vehicleId;
    private String vehicleRegNo;
    private LocalDate serviceDate;
    private String serviceType;
    private String description;
    private Integer meterReading;
    private BigDecimal cost;
    private LocalDate nextServiceDate;
    private Integer nextServiceMeter;
    private String status;

    public Maintenance() {
    }

    public int getMaintenanceId() { return maintenanceId; }
    public void setMaintenanceId(int maintenanceId) { this.maintenanceId = maintenanceId; }
    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public String getVehicleRegNo() { return vehicleRegNo; }
    public void setVehicleRegNo(String vehicleRegNo) { this.vehicleRegNo = vehicleRegNo; }
    public LocalDate getServiceDate() { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getMeterReading() { return meterReading; }
    public void setMeterReading(Integer meterReading) { this.meterReading = meterReading; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public LocalDate getNextServiceDate() { return nextServiceDate; }
    public void setNextServiceDate(LocalDate nextServiceDate) { this.nextServiceDate = nextServiceDate; }
    public Integer getNextServiceMeter() { return nextServiceMeter; }
    public void setNextServiceMeter(Integer nextServiceMeter) { this.nextServiceMeter = nextServiceMeter; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
