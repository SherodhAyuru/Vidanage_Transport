package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.Driver;

public class DriverDAO {

    public List<Driver> findAll(String whereClause, String param) throws SQLException {
        List<Driver> list = new ArrayList<>();
        String sql = "SELECT * FROM drivers " + (whereClause == null ? "" : whereClause + " ") + "ORDER BY driver_id";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Driver findById(int driverId) throws SQLException {
        String sql = "SELECT * FROM drivers WHERE driver_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Driver> findAvailableForRange(LocalDateTime pickup, LocalDateTime returnDt, String excludeBookingId)
            throws SQLException {
        List<Driver> list = new ArrayList<>();
        String sql = "SELECT * FROM drivers d "
                + "WHERE d.status NOT IN ('INACTIVE', 'UNAVAILABLE') "
                + "AND d.licence_expiry >= DATE(?) "
                + "AND d.driver_id NOT IN ("
                + "    SELECT b.driver_id FROM bookings b "
                + "    WHERE b.driver_id IS NOT NULL AND b.status IN ('CONFIRMED', 'ON_HIRE') "
                + (excludeBookingId != null ? "AND b.booking_id <> ? " : "")
                + "    AND b.pickup_datetime < ? AND b.return_datetime > ?"
                + ") ORDER BY d.name";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setTimestamp(idx++, Timestamp.valueOf(returnDt));
            if (excludeBookingId != null) {
                ps.setString(idx++, excludeBookingId);
            }
            ps.setTimestamp(idx++, Timestamp.valueOf(returnDt));
            ps.setTimestamp(idx, Timestamp.valueOf(pickup));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean save(Driver d) throws SQLException {
        String sql = "INSERT INTO drivers (name, nic, phone, licence_no, licence_expiry, daily_charge, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getNic());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getLicenceNo());
            ps.setDate(5, Date.valueOf(d.getLicenceExpiry()));
            ps.setBigDecimal(6, d.getDailyCharge());
            ps.setString(7, d.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Driver d) throws SQLException {
        String sql = "UPDATE drivers SET name=?, nic=?, phone=?, licence_no=?, licence_expiry=?, daily_charge=?, status=? WHERE driver_id=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getNic());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getLicenceNo());
            ps.setDate(5, Date.valueOf(d.getLicenceExpiry()));
            ps.setBigDecimal(6, d.getDailyCharge());
            ps.setString(7, d.getStatus());
            ps.setInt(8, d.getDriverId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deactivate(int driverId) throws SQLException {
        return updateStatus(DBConnection.getInstance().getConnection(), driverId, "INACTIVE");
    }

    public boolean updateStatus(Connection conn, int driverId, String status) throws SQLException {
        String sql = "UPDATE drivers SET status = ? WHERE driver_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, driverId);
            return ps.executeUpdate() > 0;
        }
    }

    private Driver mapRow(ResultSet rs) throws SQLException {
        Driver d = new Driver();
        d.setDriverId(rs.getInt("driver_id"));
        d.setName(rs.getString("name"));
        d.setNic(rs.getString("nic"));
        d.setPhone(rs.getString("phone"));
        d.setLicenceNo(rs.getString("licence_no"));
        d.setLicenceExpiry(rs.getDate("licence_expiry").toLocalDate());
        d.setDailyCharge(rs.getBigDecimal("daily_charge"));
        d.setStatus(rs.getString("status"));
        return d;
    }
}
