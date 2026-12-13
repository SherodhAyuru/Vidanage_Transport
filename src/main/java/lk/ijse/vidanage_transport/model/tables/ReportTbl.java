package lk.ijse.vidanage_transport.model.tables;

public class ReportTbl {
    private String refNo;
    private String date;
    private String description;
    private int metricCount;
    private double amount;

    public ReportTbl(String refNo, String date, String description, int metricCount, double amount) {
        this.refNo = refNo;
        this.date = date;
        this.description = description;
        this.metricCount = metricCount;
        this.amount = amount;
    }

    public String getRefNo() { return refNo; }
    public String getDate() { return date; }
    public String getDescription() { return description; }
    public int getMetricCount() { return metricCount; }
    public double getAmount() { return amount; }
}
