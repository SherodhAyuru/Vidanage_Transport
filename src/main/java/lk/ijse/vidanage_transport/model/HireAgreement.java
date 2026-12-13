package lk.ijse.vidanage_transport.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class HireAgreement {
    private String agreementId;
    private String bookingId;
    private int userId;
    private LocalDateTime issueDatetime;
    private int startMeter;
    private String issueCondition;
    private Integer endMeter;
    private LocalDateTime actualReturnDatetime;
    private String returnCondition;
    private BigDecimal extraHours;
    private BigDecimal extraCharges;
    private BigDecimal damageCharges;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private String status;

    public HireAgreement() {
    }

    public String getAgreementId() { return agreementId; }
    public void setAgreementId(String agreementId) { this.agreementId = agreementId; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public LocalDateTime getIssueDatetime() { return issueDatetime; }
    public void setIssueDatetime(LocalDateTime issueDatetime) { this.issueDatetime = issueDatetime; }
    public int getStartMeter() { return startMeter; }
    public void setStartMeter(int startMeter) { this.startMeter = startMeter; }
    public String getIssueCondition() { return issueCondition; }
    public void setIssueCondition(String issueCondition) { this.issueCondition = issueCondition; }
    public Integer getEndMeter() { return endMeter; }
    public void setEndMeter(Integer endMeter) { this.endMeter = endMeter; }
    public LocalDateTime getActualReturnDatetime() { return actualReturnDatetime; }
    public void setActualReturnDatetime(LocalDateTime actualReturnDatetime) { this.actualReturnDatetime = actualReturnDatetime; }
    public String getReturnCondition() { return returnCondition; }
    public void setReturnCondition(String returnCondition) { this.returnCondition = returnCondition; }
    public BigDecimal getExtraHours() { return extraHours; }
    public void setExtraHours(BigDecimal extraHours) { this.extraHours = extraHours; }
    public BigDecimal getExtraCharges() { return extraCharges; }
    public void setExtraCharges(BigDecimal extraCharges) { this.extraCharges = extraCharges; }
    public BigDecimal getDamageCharges() { return damageCharges; }
    public void setDamageCharges(BigDecimal damageCharges) { this.damageCharges = damageCharges; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
