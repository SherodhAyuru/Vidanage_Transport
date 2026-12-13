package lk.ijse.vidanage_transport.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Invoice {
    private String invoiceId;
    private String agreementId;
    private LocalDateTime issueDate;
    private BigDecimal rentalCharge;
    private BigDecimal distanceCharge;
    private BigDecimal driverCharge;
    private BigDecimal extraHourCharge;
    private BigDecimal extraCharges;
    private BigDecimal damageCharge;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal balance;

    public Invoice() {
    }

    public String getInvoiceId() { return invoiceId; }
    public void setInvoiceId(String invoiceId) { this.invoiceId = invoiceId; }
    public String getAgreementId() { return agreementId; }
    public void setAgreementId(String agreementId) { this.agreementId = agreementId; }
    public LocalDateTime getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDateTime issueDate) { this.issueDate = issueDate; }
    public BigDecimal getRentalCharge() { return rentalCharge; }
    public void setRentalCharge(BigDecimal rentalCharge) { this.rentalCharge = rentalCharge; }
    public BigDecimal getDistanceCharge() { return distanceCharge; }
    public void setDistanceCharge(BigDecimal distanceCharge) { this.distanceCharge = distanceCharge; }
    public BigDecimal getDriverCharge() { return driverCharge; }
    public void setDriverCharge(BigDecimal driverCharge) { this.driverCharge = driverCharge; }
    public BigDecimal getExtraHourCharge() { return extraHourCharge; }
    public void setExtraHourCharge(BigDecimal extraHourCharge) { this.extraHourCharge = extraHourCharge; }
    public BigDecimal getExtraCharges() { return extraCharges; }
    public void setExtraCharges(BigDecimal extraCharges) { this.extraCharges = extraCharges; }
    public BigDecimal getDamageCharge() { return damageCharge; }
    public void setDamageCharge(BigDecimal damageCharge) { this.damageCharge = damageCharge; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
