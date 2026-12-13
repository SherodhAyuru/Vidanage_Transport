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
import lk.ijse.vidanage_transport.model.Invoice;
import lk.ijse.vidanage_transport.model.tables.InvoiceTbl;

public class InvoiceDAO {

    public String generateNextId(Connection conn) throws SQLException {
        String sql = "SELECT invoice_id FROM invoices ORDER BY CAST(SUBSTRING(invoice_id, 4) AS UNSIGNED) DESC LIMIT 1";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("invoice_id").replaceAll("\\D+", "")) + 1;
                return String.format("INV%03d", num);
            }
        }
        return "INV001";
    }

    public String findInvoiceIdByBookingId(Connection conn, String bookingId) throws SQLException {
        String sql = "SELECT i.invoice_id FROM invoices i "
                + "JOIN hire_agreements h ON i.agreement_id = h.agreement_id "
                + "WHERE h.booking_id = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("invoice_id");
                }
            }
        }
        return null;
    }

    public List<InvoiceTbl> findAllTableRows(String keyword) throws SQLException {
        List<InvoiceTbl> list = new ArrayList<>();
        boolean filter = keyword != null && !keyword.trim().isEmpty();
        String sql = "SELECT i.invoice_id, i.agreement_id, h.booking_id, c.name AS customer_name, "
                + "DATE_FORMAT(i.issue_date, '%Y-%m-%d %H:%i') AS dt, "
                + "i.total_amount, i.paid_amount, i.balance "
                + "FROM invoices i "
                + "JOIN hire_agreements h ON i.agreement_id = h.agreement_id "
                + "JOIN bookings b ON h.booking_id = b.booking_id "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + (filter ? "WHERE i.invoice_id LIKE ? OR h.booking_id LIKE ? OR c.name LIKE ? " : "")
                + "ORDER BY i.issue_date DESC, i.invoice_id DESC";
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
                    list.add(new InvoiceTbl(
                            rs.getString("invoice_id"),
                            rs.getString("agreement_id"),
                            rs.getString("booking_id"),
                            rs.getString("customer_name"),
                            rs.getString("dt"),
                            rs.getDouble("total_amount"),
                            rs.getDouble("paid_amount"),
                            rs.getDouble("balance")
                    ));
                }
            }
        }
        return list;
    }

    public boolean insert(Connection conn, Invoice inv) throws SQLException {
        String sql = "INSERT INTO invoices "
                + "(invoice_id, agreement_id, issue_date, rental_charge, distance_charge, driver_charge, "
                + "extra_hour_charge, extra_charges, damage_charge, discount_amount, total_amount, paid_amount, balance) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inv.getInvoiceId());
            ps.setString(2, inv.getAgreementId());
            ps.setTimestamp(3, Timestamp.valueOf(inv.getIssueDate()));
            ps.setBigDecimal(4, inv.getRentalCharge());
            ps.setBigDecimal(5, inv.getDistanceCharge());
            ps.setBigDecimal(6, inv.getDriverCharge());
            ps.setBigDecimal(7, inv.getExtraHourCharge());
            ps.setBigDecimal(8, inv.getExtraCharges());
            ps.setBigDecimal(9, inv.getDamageCharge());
            ps.setBigDecimal(10, inv.getDiscountAmount());
            ps.setBigDecimal(11, inv.getTotalAmount());
            ps.setBigDecimal(12, inv.getPaidAmount());
            ps.setBigDecimal(13, inv.getBalance());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean syncPaidAndBalanceForBooking(Connection conn, String bookingId, BigDecimal netPaid) throws SQLException {
        String sql = "UPDATE invoices i "
                + "JOIN hire_agreements h ON i.agreement_id = h.agreement_id "
                + "SET i.paid_amount = ?, i.balance = (i.total_amount - ?) "
                + "WHERE h.booking_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, netPaid);
            ps.setBigDecimal(2, netPaid);
            ps.setString(3, bookingId);
            return ps.executeUpdate() > 0;
        }
    }
}
