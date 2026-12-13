package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.tables.BackupLogTbl;

public class BackupLogDAO {

    public List<BackupLogTbl> findAll() throws SQLException {
        List<BackupLogTbl> list = new ArrayList<>();
        String sql = "SELECT * FROM backup_log ORDER BY log_id DESC";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new BackupLogTbl(
                        rs.getInt("log_id"),
                        rs.getString("file_name"),
                        rs.getString("log_date"),
                        rs.getString("log_time"),
                        rs.getString("done_by"),
                        rs.getString("status")
                ));
            }
        }
        return list;
    }

    public void insert(String fileName, String date, String time, String doneBy, String status) throws SQLException {
        String sql = "INSERT INTO backup_log (file_name, log_date, log_time, done_by, status) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fileName);
            ps.setString(2, date);
            ps.setString(3, time);
            ps.setString(4, doneBy);
            ps.setString(5, status);
            ps.executeUpdate();
        }
    }
}
