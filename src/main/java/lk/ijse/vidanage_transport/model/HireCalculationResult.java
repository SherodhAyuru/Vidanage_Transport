package lk.ijse.vidanage_transport.model;

import java.math.BigDecimal;

public class HireCalculationResult {
    private final long billableDays;
    private final int distanceKm;
    private final BigDecimal extraHours;
    private final BigDecimal rentalCharge;
    private final BigDecimal distanceCharge;
    private final BigDecimal driverCharge;
    private final BigDecimal extraHourCharge;
    private final BigDecimal extraCharges;
    private final BigDecimal damageCharges;
    private final BigDecimal grossTotal;
    private final BigDecimal discountAmount;
    private final BigDecimal netTotal;

    public HireCalculationResult(
            long billableDays,
            int distanceKm,
            BigDecimal extraHours,
            BigDecimal rentalCharge,
            BigDecimal distanceCharge,
            BigDecimal driverCharge,
            BigDecimal extraHourCharge,
            BigDecimal extraCharges,
            BigDecimal damageCharges,
            BigDecimal grossTotal,
            BigDecimal discountAmount,
            BigDecimal netTotal) {
        this.billableDays = billableDays;
        this.distanceKm = distanceKm;
        this.extraHours = extraHours;
        this.rentalCharge = rentalCharge;
        this.distanceCharge = distanceCharge;
        this.driverCharge = driverCharge;
        this.extraHourCharge = extraHourCharge;
        this.extraCharges = extraCharges;
        this.damageCharges = damageCharges;
        this.grossTotal = grossTotal;
        this.discountAmount = discountAmount;
        this.netTotal = netTotal;
    }

    public long getBillableDays() { return billableDays; }
    public int getDistanceKm() { return distanceKm; }
    public BigDecimal getExtraHours() { return extraHours; }
    public BigDecimal getRentalCharge() { return rentalCharge; }
    public BigDecimal getDistanceCharge() { return distanceCharge; }
    public BigDecimal getDriverCharge() { return driverCharge; }
    public BigDecimal getExtraHourCharge() { return extraHourCharge; }
    public BigDecimal getExtraCharges() { return extraCharges; }
    public BigDecimal getDamageCharges() { return damageCharges; }
    public BigDecimal getGrossTotal() { return grossTotal; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getNetTotal() { return netTotal; }
}
