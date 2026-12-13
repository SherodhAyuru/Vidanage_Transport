package lk.ijse.vidanage_transport.model.tables;

public class MaintenanceTbl {
    private int maintenanceId;
    private String vehicle;
    private String serviceDate;
    private String serviceType;
    private String description;
    private double cost;
    private String nextDueDate;
    private String status;

    public MaintenanceTbl(int maintenanceId, String vehicle, String serviceDate, String serviceType,
                          String description, double cost, String nextDueDate, String status) {
        this.maintenanceId = maintenanceId;
        this.vehicle = vehicle;
        this.serviceDate = serviceDate;
        this.serviceType = serviceType;
        this.description = description;
        this.cost = cost;
        this.nextDueDate = nextDueDate;
        this.status = status;
    }

    public int getMaintenanceId() { return maintenanceId; }
    public String getVehicle() { return vehicle; }
    public String getServiceDate() { return serviceDate; }
    public String getServiceType() { return serviceType; }
    public String getDescription() { return description; }
    public double getCost() { return cost; }
    public String getNextDueDate() { return nextDueDate; }
    public String getStatus() { return status; }
}
