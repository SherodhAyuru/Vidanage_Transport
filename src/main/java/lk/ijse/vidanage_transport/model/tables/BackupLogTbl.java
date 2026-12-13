package lk.ijse.vidanage_transport.model.tables;

public class BackupLogTbl {
    private int logId;
    private String fileName;
    private String logDate;
    private String logTime;
    private String doneBy;
    private String status;

    public BackupLogTbl(int logId, String fileName, String logDate, String logTime, String doneBy, String status) {
        this.logId = logId;
        this.fileName = fileName;
        this.logDate = logDate;
        this.logTime = logTime;
        this.doneBy = doneBy;
        this.status = status;
    }

    public int getLogId() { return logId; }
    public String getFileName() { return fileName; }
    public String getLogDate() { return logDate; }
    public String getLogTime() { return logTime; }
    public String getDoneBy() { return doneBy; }
    public String getStatus() { return status; }
}
