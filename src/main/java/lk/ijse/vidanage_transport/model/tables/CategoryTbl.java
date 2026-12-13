package lk.ijse.vidanage_transport.model.tables;

public class CategoryTbl {
    private int categoryId;
    private String name;
    private double dailyRate;
    private double ratePerKm;
    private double extraHourRate;
    private String status;

    public CategoryTbl(int categoryId, String name, double dailyRate, double ratePerKm, double extraHourRate, String status) {
        this.categoryId = categoryId;
        this.name = name;
        this.dailyRate = dailyRate;
        this.ratePerKm = ratePerKm;
        this.extraHourRate = extraHourRate;
        this.status = status;
    }

    public int getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public double getDailyRate() { return dailyRate; }
    public double getRatePerKm() { return ratePerKm; }
    public double getExtraHourRate() { return extraHourRate; }
    public String getStatus() { return status; }
}
