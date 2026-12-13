package lk.ijse.vidanage_transport.model.tables;

public class VehicleTbl {
    private int vehicleId;
    private String regNumber;
    private String categoryName;
    private String makeModel;
    private int seats;
    private String fuelType;
    private String status;
    private int currentMeter;
    private String insuranceExpiry;
    private String revenueExpiry;

    public VehicleTbl(int vehicleId, String regNumber, String categoryName, String makeModel,
                      int seats, String fuelType, String status, int currentMeter,
                      String insuranceExpiry, String revenueExpiry) {
        this.vehicleId = vehicleId;
        this.regNumber = regNumber;
        this.categoryName = categoryName;
        this.makeModel = makeModel;
        this.seats = seats;
        this.fuelType = fuelType;
        this.status = status;
        this.currentMeter = currentMeter;
        this.insuranceExpiry = insuranceExpiry;
        this.revenueExpiry = revenueExpiry;
    }

    public int getVehicleId() { return vehicleId; }
    public String getRegNumber() { return regNumber; }
    public String getCategoryName() { return categoryName; }
    public String getMakeModel() { return makeModel; }
    public int getSeats() { return seats; }
    public String getFuelType() { return fuelType; }
    public String getStatus() { return status; }
    public int getCurrentMeter() { return currentMeter; }
    public String getInsuranceExpiry() { return insuranceExpiry; }
    public String getRevenueExpiry() { return revenueExpiry; }
}
