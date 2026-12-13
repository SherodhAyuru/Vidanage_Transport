package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.Booking;

public class BookingDAO {

    public String generateNextId() throws SQLException {
        String sql = "SELECT booking_id FROM bookings ORDER BY CAST(SUBSTRING(booking_id, 3) AS UNSIGNED) DESC LIMIT 1";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("booking_id").replaceAll("\\D+", "")) + 1;
                return String.format("BK%03d", num);
            }
        }
        return "BK001";
    }

    public List<Booking> findAll(String whereClause, String param) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, c.name AS customer_name, "
                + "CONCAT(v.reg_number, ' - ', v.make_model) AS vehicle_label, "
                + "COALESCE(d.name, 'Self-Drive') AS driver_name "
                + "FROM bookings b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "JOIN vehicles v ON b.vehicle_id = v.vehicle_id "
                + "LEFT JOIN drivers d ON b.driver_id = d.driver_id "
                + (whereClause == null ? "" : whereClause + " ")
                + "ORDER BY b.created_at DESC, b.booking_id DESC";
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

    public Booking findById(String bookingId) throws SQLException {
        String sql = "SELECT b.*, c.name AS customer_name, "
                + "CONCAT(v.reg_number, ' - ', v.make_model) AS vehicle_label, "
                + "COALESCE(d.name, 'Self-Drive') AS driver_name "
                + "FROM bookings b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "JOIN vehicles v ON b.vehicle_id = v.vehicle_id "
                + "LEFT JOIN drivers d ON b.driver_id = d.driver_id "
                + "WHERE b.booking_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean hasVehicleOverlap(Connection conn, int vehicleId, LocalDateTime pickup, LocalDateTime returnDt, String excludeBookingId)
            throws SQLException {
        String sql = "SELECT 1 FROM bookings WHERE vehicle_id = ? "
                + "AND status IN ('CONFIRMED', 'ON_HIRE') "
                + (excludeBookingId != null ? "AND booking_id <> ? " : "")
                + "AND pickup_datetime < ? AND return_datetime > ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setInt(idx++, vehicleId);
            if (excludeBookingId != null) {
                ps.setString(idx++, excludeBookingId);
            }
            ps.setTimestamp(idx++, Timestamp.valueOf(returnDt));
            ps.setTimestamp(idx, Timestamp.valueOf(pickup));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean hasDriverOverlap(Connection conn, int driverId, LocalDateTime pickup, LocalDateTime returnDt, String excludeBookingId)
            throws SQLException {
        String sql = "SELECT 1 FROM bookings WHERE driver_id = ? "
                + "AND status IN ('CONFIRMED', 'ON_HIRE') "
                + (excludeBookingId != null ? "AND booking_id <> ? " : "")
                + "AND pickup_datetime < ? AND return_datetime > ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setInt(idx++, driverId);
            if (excludeBookingId != null) {
                ps.setString(idx++, excludeBookingId);
            }
            ps.setTimestamp(idx++, Timestamp.valueOf(returnDt));
            ps.setTimestamp(idx, Timestamp.valueOf(pickup));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean hasOtherConfirmedBookings(Connection conn, int vehicleId, String excludeBookingId) throws SQLException {
        String sql = "SELECT 1 FROM bookings WHERE vehicle_id = ? AND status = 'CONFIRMED' "
                + (excludeBookingId != null ? "AND booking_id <> ? " : "")
                + "LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            if (excludeBookingId != null) {
                ps.setString(2, excludeBookingId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Connection conn, Booking b) throws SQLException {
        String sql = "INSERT INTO bookings "
                + "(booking_id, customer_id, vehicle_id, driver_id, user_id, pickup_datetime, return_datetime, "
                + "pickup_location, hire_type, advance_amount, estimated_total, status, notes) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getBookingId());
            ps.setInt(2, b.getCustomerId());
            ps.setInt(3, b.getVehicleId());
            if (b.getDriverId() != null) ps.setInt(4, b.getDriverId()); else ps.setNull(4, Types.INTEGER);
            ps.setInt(5, b.getUserId());
            ps.setTimestamp(6, Timestamp.valueOf(b.getPickupDatetime()));
            ps.setTimestamp(7, Timestamp.valueOf(b.getReturnDatetime()));
            ps.setString(8, b.getPickupLocation());
            ps.setString(9, b.getHireType());
            ps.setBigDecimal(10, b.getAdvanceAmount());
            ps.setBigDecimal(11, b.getEstimatedTotal());
            ps.setString(12, b.getStatus());
            ps.setString(13, b.getNotes());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Connection conn, Booking b) throws SQLException {
        String sql = "UPDATE bookings SET customer_id=?, vehicle_id=?, driver_id=?, pickup_datetime=?, return_datetime=?, "
                + "pickup_location=?, hire_type=?, estimated_total=?, notes=? WHERE booking_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, b.getCustomerId());
            ps.setInt(2, b.getVehicleId());
            if (b.getDriverId() != null) ps.setInt(3, b.getDriverId()); else ps.setNull(3, Types.INTEGER);
            ps.setTimestamp(4, Timestamp.valueOf(b.getPickupDatetime()));
            ps.setTimestamp(5, Timestamp.valueOf(b.getReturnDatetime()));
            ps.setString(6, b.getPickupLocation());
            ps.setString(7, b.getHireType());
            ps.setBigDecimal(8, b.getEstimatedTotal());
            ps.setString(9, b.getNotes());
            ps.setString(10, b.getBookingId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(Connection conn, String bookingId, String status) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, bookingId);
            return ps.executeUpdate() > 0;
        }
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getString("booking_id"));
        b.setCustomerId(rs.getInt("customer_id"));
        b.setCustomerName(rs.getString("customer_name"));
        b.setVehicleId(rs.getInt("vehicle_id"));
        b.setVehicleLabel(rs.getString("vehicle_label"));
        int drv = rs.getInt("driver_id");
        b.setDriverId(rs.wasNull() ? null : drv);
        b.setDriverName(rs.getString("driver_name"));
        b.setUserId(rs.getInt("user_id"));
        b.setPickupDatetime(rs.getTimestamp("pickup_datetime").toLocalDateTime());
        b.setReturnDatetime(rs.getTimestamp("return_datetime").toLocalDateTime());
        b.setPickupLocation(rs.getString("pickup_location"));
        b.setHireType(rs.getString("hire_type"));
        b.setAdvanceAmount(rs.getBigDecimal("advance_amount"));
        b.setEstimatedTotal(rs.getBigDecimal("estimated_total"));
        b.setStatus(rs.getString("status"));
        b.setNotes(rs.getString("notes"));
        return b;
    }
}
