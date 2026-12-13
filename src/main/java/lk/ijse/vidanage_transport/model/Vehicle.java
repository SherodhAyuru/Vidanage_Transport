package lk.ijse.vidanage_transport.model;

import java.time.LocalDate;

public class Vehicle {
    private int vehicleId;
    private String regNumber;
    private int categoryId;
    private String categoryName;
    private String makeModel;
    private int seats;
    private String fuelType;
    private String status;
    private LocalDate insuranceExpiry;
    private LocalDate revenueLicenceExpiry;
    private int currentMeter;
    private LocalDate nextServiceDate;
    private Integer nextServiceMeter;

    public Vehicle() {
    }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public String getRegNumber() { return regNumber; }
    public void setRegNumber(String regNumber) { this.regNumber = regNumber; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getMakeModel() { return makeModel; }
    public void setMakeModel(String makeModel) { this.makeModel = makeModel; }
    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getInsuranceExpiry() { return insuranceExpiry; }
    public void setInsuranceExpiry(LocalDate insuranceExpiry) { this.insuranceExpiry = insuranceExpiry; }
    public LocalDate getRevenueLicenceExpiry() { return revenueLicenceExpiry; }
    public void setRevenueLicenceExpiry(LocalDate revenueLicenceExpiry) { this.revenueLicenceExpiry = revenueLicenceExpiry; }
    public int getCurrentMeter() { return currentMeter; }
    public void setCurrentMeter(int currentMeter) { this.currentMeter = currentMeter; }
    public LocalDate getNextServiceDate() { return nextServiceDate; }
    public void setNextServiceDate(LocalDate nextServiceDate) { this.nextServiceDate = nextServiceDate; }
    public Integer getNextServiceMeter() { return nextServiceMeter; }
    public void setNextServiceMeter(Integer nextServiceMeter) { this.nextServiceMeter = nextServiceMeter; }
}
