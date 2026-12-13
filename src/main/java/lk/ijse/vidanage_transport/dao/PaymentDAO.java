package lk.ijse.vidanage_transport.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.Payment;
import lk.ijse.vidanage_transport.model.tables.PaymentTbl;

public class PaymentDAO {

    public String generateNextId(Connection conn) throws SQLException {
        String sql = "SELECT payment_id FROM payments ORDER BY CAST(SUBSTRING(payment_id, 4) AS UNSIGNED) DESC LIMIT 1";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("payment_id").replaceAll("\\D+", "")) + 1;
                return String.format("PAY%03d", num);
            }
        }
        return "PAY001";
    }

    public String generateNextId() throws SQLException {
        return generateNextId(DBConnection.getInstance().getConnection());
    }

    public BigDecimal getTotalNetPaidForBooking(Connection conn, String bookingId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE WHEN payment_type = 'REFUND' THEN -amount ELSE amount END), 0.00) AS net_paid "
                + "FROM payments WHERE booking_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("net_paid");
                }
            }
        }
        return BigDecimal.ZERO;
    }

    public List<PaymentTbl> findAllTableRows(String keyword) throws SQLException {
        List<PaymentTbl> list = new ArrayList<>();
        boolean filter = keyword != null && !keyword.trim().isEmpty();
        String sql = "SELECT p.payment_id, p.booking_id, c.name AS customer_name, "
                + "DATE_FORMAT(p.payment_date, '%Y-%m-%d %H:%i') AS dt, "
                + "p.payment_type, p.method, p.amount "
                + "FROM payments p "
                + "JOIN bookings b ON p.booking_id = b.booking_id "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + (filter ? "WHERE p.payment_id LIKE ? OR p.booking_id LIKE ? OR c.name LIKE ? " : "")
                + "ORDER BY p.payment_date DESC, p.payment_id DESC";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filter) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new PaymentTbl(
                            rs.getString("payment_id"),
                            rs.getString("booking_id"),
                            rs.getString("customer_name"),
                            rs.getString("dt"),
                            rs.getString("payment_type"),
                            rs.getString("method"),
                            rs.getDouble("amount")
                    ));
                }
            }
        }
        return list;
    }

    public boolean insert(Connection conn, Payment p) throws SQLException {
        String sql = "INSERT INTO payments (payment_id, booking_id, user_id, payment_date, amount, payment_type, method, reference_note) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getPaymentId());
            ps.setString(2, p.getBookingId());
            ps.setInt(3, p.getUserId());
            ps.setTimestamp(4, Timestamp.valueOf(p.getPaymentDate()));
            ps.setBigDecimal(5, p.getAmount());
            ps.setString(6, p.getPaymentType());
            ps.setString(7, p.getMethod());
            ps.setString(8, p.getReferenceNote());
            return ps.executeUpdate() > 0;
        }
    }
}
