package lk.ijse.vidanage_transport.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.tables.ReportTbl;

public class ReportService {

    public static final String REPORT_BOOKINGS = "Booking Report";
    public static final String REPORT_INCOME = "Income Report";
    public static final String REPORT_UTILIZATION = "Vehicle Utilization Report";
    public static final String REPORT_PAYMENTS = "Payment Report";
    public static final String REPORT_MAINTENANCE = "Maintenance Report";

    public record ReportSummary(double totalRevenue, double totalMaintenanceCost, int totalTransactions) {
    }

    public ReportSummary getSummary(LocalDate from, LocalDate to) throws SQLException {
        double income = 0.0;
        double maint = 0.0;
        int txCount = 0;

        String incSql = "SELECT COALESCE(SUM(CASE WHEN payment_type='REFUND' THEN -amount ELSE amount END), 0) AS total, "
                + "COUNT(*) AS cnt FROM payments WHERE DATE(payment_date) BETWEEN ? AND ?";
        String maintSql = "SELECT COALESCE(SUM(cost), 0) AS total FROM maintenance WHERE service_date BETWEEN ? AND ?";

        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(incSql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    income = rs.getDouble("total");
                    txCount = rs.getInt("cnt");
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(maintSql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    maint = rs.getDouble("total");
                }
            }
        }
        return new ReportSummary(income, maint, txCount);
    }

    public List<ReportTbl> loadPreviewRows(String reportType, LocalDate from, LocalDate to) throws SQLException {
        List<ReportTbl> rows = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();

        switch (reportType) {
            case REPORT_BOOKINGS -> loadBookingRows(conn, from, to, rows);
            case REPORT_INCOME -> loadIncomeRows(conn, from, to, rows);
            case REPORT_UTILIZATION -> loadUtilizationRows(conn, from, to, rows);
            case REPORT_PAYMENTS -> loadPaymentRows(conn, from, to, rows);
            case REPORT_MAINTENANCE -> loadMaintenanceRows(conn, from, to, rows);
            default -> {
            }
        }
        return rows;
    }

    private void loadBookingRows(Connection conn, LocalDate from, LocalDate to, List<ReportTbl> rows) throws SQLException {
        String sql = "SELECT b.booking_id, DATE_FORMAT(b.pickup_datetime, '%Y-%m-%d') AS dt, "
                + "CONCAT(c.name, ' — ', v.reg_number, ' (', b.hire_type, ', ', b.status, ')') AS descr, "
                + "GREATEST(1, TIMESTAMPDIFF(DAY, b.pickup_datetime, b.return_datetime)) AS days_cnt, "
                + "b.estimated_total "
                + "FROM bookings b "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "JOIN vehicles v ON b.vehicle_id = v.vehicle_id "
                + "WHERE DATE(b.pickup_datetime) BETWEEN ? AND ? "
                + "ORDER BY b.pickup_datetime DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ReportTbl(
                            rs.getString("booking_id"),
                            rs.getString("dt"),
                            rs.getString("descr"),
                            rs.getInt("days_cnt"),
                            rs.getDouble("estimated_total")
                    ));
                }
            }
        }
    }

    private void loadIncomeRows(Connection conn, LocalDate from, LocalDate to, List<ReportTbl> rows) throws SQLException {
        String sql = "SELECT i.invoice_id, DATE_FORMAT(i.issue_date, '%Y-%m-%d') AS dt, "
                + "CONCAT(c.name, ' — ', v.reg_number, ' (', h.agreement_id, ')') AS descr, "
                + "GREATEST(0, COALESCE(h.end_meter - h.start_meter, 0)) AS km_driven, "
                + "i.total_amount "
                + "FROM invoices i "
                + "JOIN hire_agreements h ON i.agreement_id = h.agreement_id "
                + "JOIN bookings b ON h.booking_id = b.booking_id "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "JOIN vehicles v ON b.vehicle_id = v.vehicle_id "
                + "WHERE DATE(i.issue_date) BETWEEN ? AND ? "
                + "ORDER BY i.issue_date DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ReportTbl(
                            rs.getString("invoice_id"),
                            rs.getString("dt"),
                            rs.getString("descr"),
                            rs.getInt("km_driven"),
                            rs.getDouble("total_amount")
                    ));
                }
            }
        }
    }

    private void loadUtilizationRows(Connection conn, LocalDate from, LocalDate to, List<ReportTbl> rows) throws SQLException {
        String sql = "SELECT v.reg_number, v.status AS st, "
                + "CONCAT(v.make_model, ' [', vc.name, ']') AS descr, "
                + "COUNT(DISTINCT b.booking_id) AS trip_count, "
                + "COALESCE(SUM(CASE WHEN h.status = 'RETURNED' THEN h.total_amount ELSE 0 END), 0) AS earned "
                + "FROM vehicles v "
                + "JOIN vehicle_categories vc ON v.category_id = vc.category_id "
                + "LEFT JOIN bookings b ON v.vehicle_id = b.vehicle_id "
                + "AND b.status <> 'CANCELLED' AND DATE(b.pickup_datetime) BETWEEN ? AND ? "
                + "LEFT JOIN hire_agreements h ON b.booking_id = h.booking_id "
                + "WHERE v.status <> 'INACTIVE' "
                + "GROUP BY v.vehicle_id, v.reg_number, v.status, v.make_model, vc.name "
                + "ORDER BY earned DESC, trip_count DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ReportTbl(
                            rs.getString("reg_number"),
                            rs.getString("st"),
                            rs.getString("descr"),
                            rs.getInt("trip_count"),
                            rs.getDouble("earned")
                    ));
                }
            }
        }
    }

    private void loadPaymentRows(Connection conn, LocalDate from, LocalDate to, List<ReportTbl> rows) throws SQLException {
        String sql = "SELECT p.payment_id, DATE_FORMAT(p.payment_date, '%Y-%m-%d') AS dt, "
                + "CONCAT(c.name, ' — ', p.booking_id, ' [', p.payment_type, ' / ', p.method, ']') AS descr, "
                + "1 AS cnt, "
                + "CASE WHEN p.payment_type = 'REFUND' THEN -p.amount ELSE p.amount END AS signed_amt "
                + "FROM payments p "
                + "JOIN bookings b ON p.booking_id = b.booking_id "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "WHERE DATE(p.payment_date) BETWEEN ? AND ? "
                + "ORDER BY p.payment_date DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ReportTbl(
                            rs.getString("payment_id"),
                            rs.getString("dt"),
                            rs.getString("descr"),
                            rs.getInt("cnt"),
                            rs.getDouble("signed_amt")
                    ));
                }
            }
        }
    }

    private void loadMaintenanceRows(Connection conn, LocalDate from, LocalDate to, List<ReportTbl> rows) throws SQLException {
        String sql = "SELECT CONCAT('MNT-', m.maintenance_id) AS ref_no, "
                + "DATE_FORMAT(m.service_date, '%Y-%m-%d') AS dt, "
                + "CONCAT(v.reg_number, ' — ', m.service_type, ': ', m.description) AS descr, "
                + "COALESCE(m.meter_reading, 0) AS km, m.cost "
                + "FROM maintenance m "
                + "JOIN vehicles v ON m.vehicle_id = v.vehicle_id "
                + "WHERE m.service_date BETWEEN ? AND ? "
                + "ORDER BY m.service_date DESC, m.maintenance_id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ReportTbl(
                            rs.getString("ref_no"),
                            rs.getString("dt"),
                            rs.getString("descr"),
                            rs.getInt("km"),
                            rs.getDouble("cost")
                    ));
                }
            }
        }
    }
}
