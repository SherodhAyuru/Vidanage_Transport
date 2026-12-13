package lk.ijse.vidanage_transport.model.tables;

public class AlertTbl {
    private String category;
    private String target;
    private String alertType;
    private String dueInfo;
    private String severity;

    public AlertTbl(String category, String target, String alertType, String dueInfo, String severity) {
        this.category = category;
        this.target = target;
        this.alertType = alertType;
        this.dueInfo = dueInfo;
        this.severity = severity;
    }

    public String getCategory() { return category; }
    public String getTarget() { return target; }
    public String getAlertType() { return alertType; }
    public String getDueInfo() { return dueInfo; }
    public String getSeverity() { return severity; }
}
