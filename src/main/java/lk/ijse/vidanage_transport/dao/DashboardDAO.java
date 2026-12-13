package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;
import lk.ijse.vidanage_transport.db.DBConnection;

public class DashboardDAO {

    public double getTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE WHEN payment_type = 'REFUND' THEN -amount ELSE amount END), 0) AS total FROM payments";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getDouble("total") : 0.0;
        }
    }

    public int getActiveVehiclesCount() throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM vehicles WHERE status <> 'INACTIVE'";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt("cnt") : 0;
        }
    }

    public int getAvailableVehiclesCount() throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM vehicles WHERE status = 'AVAILABLE'";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt("cnt") : 0;
        }
    }

    public int getActiveBookingsCount() throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM bookings WHERE status IN ('CONFIRMED', 'ON_HIRE')";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt("cnt") : 0;
        }
    }

    public Map<YearMonth, Double> getMonthlyRevenueLast6Months() throws SQLException {
        Map<YearMonth, Double> monthTotals = new LinkedHashMap<>();
        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            monthTotals.put(current.minusMonths(i), 0.0);
        }

        String sql = "SELECT DATE_FORMAT(payment_date, '%Y-%m') AS ym, "
                + "COALESCE(SUM(CASE WHEN payment_type = 'REFUND' THEN -amount ELSE amount END), 0) AS total "
                + "FROM payments WHERE payment_date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) GROUP BY ym";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                YearMonth ym = YearMonth.parse(rs.getString("ym"));
                if (monthTotals.containsKey(ym)) {
                    monthTotals.put(ym, rs.getDouble("total"));
                }
            }
        }
        return monthTotals;
    }

    public String getLatestBookingInfo() throws SQLException {
        String sql = "SELECT b.booking_id, c.name, b.status FROM bookings b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "ORDER BY b.created_at DESC LIMIT 1";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("booking_id") + " - " + rs.getString("name") + " (" + rs.getString("status") + ")";
            }
        }
        return "No bookings yet";
    }

    public String getLatestPaymentInfo() throws SQLException {
        String sql = "SELECT payment_id, amount, payment_type FROM payments ORDER BY payment_date DESC LIMIT 1";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return String.format("%s: Rs. %,.2f (%s)",
                        rs.getString("payment_id"), rs.getDouble("amount"), rs.getString("payment_type"));
            }
        }
        return "No payments yet";
    }

    public String getLatestHireInfo() throws SQLException {
        String sql = "SELECT h.agreement_id, v.reg_number, h.status FROM hire_agreements h "
                + "JOIN bookings b ON h.booking_id = b.booking_id "
                + "JOIN vehicles v ON b.vehicle_id = v.vehicle_id "
                + "ORDER BY h.issue_datetime DESC LIMIT 1";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("agreement_id") + " - " + rs.getString("reg_number") + " (" + rs.getString("status") + ")";
            }
        }
        return "No hires yet";
    }

    public String getLatestCustomerInfo() throws SQLException {
        String sql = "SELECT name, phone FROM customers ORDER BY customer_id DESC LIMIT 1";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("name") + " (" + rs.getString("phone") + ")";
            }
        }
        return "No customers yet";
    }
}
