package lk.ijse.vidanage_transport.model;

import java.math.BigDecimal;

public class VehicleCategory {
    private int categoryId;
    private String name;
    private BigDecimal dailyRate;
    private BigDecimal ratePerKm;
    private BigDecimal extraHourRate;
    private String status;

    public VehicleCategory() {
    }

    public VehicleCategory(int categoryId, String name, BigDecimal dailyRate, BigDecimal ratePerKm, BigDecimal extraHourRate, String status) {
        this.categoryId = categoryId;
        this.name = name;
        this.dailyRate = dailyRate;
        this.ratePerKm = ratePerKm;
        this.extraHourRate = extraHourRate;
        this.status = status;
    }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getDailyRate() { return dailyRate; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }
    public BigDecimal getRatePerKm() { return ratePerKm; }
    public void setRatePerKm(BigDecimal ratePerKm) { this.ratePerKm = ratePerKm; }
    public BigDecimal getExtraHourRate() { return extraHourRate; }
    public void setExtraHourRate(BigDecimal extraHourRate) { this.extraHourRate = extraHourRate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return name;
    }
}
