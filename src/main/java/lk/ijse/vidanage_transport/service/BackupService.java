package lk.ijse.vidanage_transport.service;

import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.dao.BackupLogDAO;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.tables.BackupLogTbl;
import lk.ijse.vidanage_transport.util.SessionContext;

public class BackupService {

    private final BackupLogDAO backupLogDAO = new BackupLogDAO();

    public List<BackupLogTbl> getBackupLogs() throws SQLException {
        return backupLogDAO.findAll();
    }

    public boolean executeBackup(File destFile) throws Exception {
        requireOwner();
        String exe = resolveMySqlTool("mysqldump");
        List<String> cmd = new ArrayList<>();
        cmd.add(exe);
        cmd.add("-u" + DBConnection.DB_USERNAME);
        if (!DBConnection.DB_PASSWORD.isEmpty()) {
            cmd.add("-p" + DBConnection.DB_PASSWORD);
        }
        cmd.add("--databases");
        cmd.add(DBConnection.DB_NAME);
        cmd.add("-r");
        cmd.add(destFile.getAbsolutePath());

        Process process = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        int exitCode = process.waitFor();
        logOperation(destFile.getName(), exitCode == 0 ? "Backup Success" : "Backup Failed");
        return exitCode == 0;
    }

    public boolean executeRestore(File sqlFile) throws Exception {
        requireOwner();
        String exe = resolveMySqlTool("mysql");
        List<String> cmd = new ArrayList<>();
        cmd.add(exe);
        cmd.add("-u" + DBConnection.DB_USERNAME);
        if (!DBConnection.DB_PASSWORD.isEmpty()) {
            cmd.add("-p" + DBConnection.DB_PASSWORD);
        }
        cmd.add(DBConnection.DB_NAME);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectInput(sqlFile);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        int exitCode = process.waitFor();
        if (exitCode == 0) {
            DBConnection.resetConnection();
        }
        logOperation(sqlFile.getName(), exitCode == 0 ? "Restore Success" : "Restore Failed");
        return exitCode == 0;
    }

    public void logOperation(String fileName, String status) {
        try {
            backupLogDAO.insert(
                    fileName,
                    LocalDate.now().toString(),
                    LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                    SessionContext.getUsername(),
                    status
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String resolveMySqlTool(String toolName) {
        File defaultBin = new File("C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\" + toolName + ".exe");
        if (defaultBin.exists()) {
            return defaultBin.getAbsolutePath();
        }
        return toolName;
    }

    private void requireOwner() {
        if (!SessionContext.isOwner()) {
            throw new SecurityException("Only the Owner can perform database backup or restore.");
        }
    }
}
