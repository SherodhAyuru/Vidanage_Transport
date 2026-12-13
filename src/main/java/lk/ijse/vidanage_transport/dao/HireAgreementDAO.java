package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.HireAgreement;
import lk.ijse.vidanage_transport.model.tables.HireTbl;

public class HireAgreementDAO {

    public String generateNextId() throws SQLException {
        String sql = "SELECT agreement_id FROM hire_agreements ORDER BY CAST(SUBSTRING(agreement_id, 3) AS UNSIGNED) DESC LIMIT 1";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("agreement_id").replaceAll("\\D+", "")) + 1;
                return String.format("AG%03d", num);
            }
        }
        return "AG001";
    }

    public HireAgreement findById(String agreementId) throws SQLException {
        String sql = "SELECT * FROM hire_agreements WHERE agreement_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, agreementId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public HireAgreement findByBookingId(String bookingId) throws SQLException {
        String sql = "SELECT * FROM hire_agreements WHERE booking_id = ?";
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

    public List<HireTbl> findAllTableRows(String keyword) throws SQLException {
        List<HireTbl> list = new ArrayList<>();
        boolean filter = keyword != null && !keyword.trim().isEmpty();
        String sql = "SELECT h.agreement_id, h.booking_id, c.name AS customer_name, "
                + "CONCAT(v.reg_number, ' - ', v.make_model) AS vehicle_label, "
                + "DATE_FORMAT(h.issue_datetime, '%Y-%m-%d %H:%i') AS issue_dt, "
                + "h.start_meter, h.end_meter, h.total_amount, h.status "
                + "FROM hire_agreements h "
                + "JOIN bookings b ON h.booking_id = b.booking_id "
                + "JOIN customers c ON b.customer_id = c.customer_id "
                + "JOIN vehicles v ON b.vehicle_id = v.vehicle_id "
                + (filter ? "WHERE h.agreement_id LIKE ? OR h.booking_id LIKE ? OR c.name LIKE ? OR v.reg_number LIKE ? " : "")
                + "ORDER BY h.issue_datetime DESC, h.agreement_id DESC";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filter) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int endM = rs.getInt("end_meter");
                    String endMStr = rs.wasNull() ? "-" : String.valueOf(endM);
                    list.add(new HireTbl(
                            rs.getString("agreement_id"),
                            rs.getString("booking_id"),
                            rs.getString("customer_name"),
                            rs.getString("vehicle_label"),
                            rs.getString("issue_dt"),
                            rs.getInt("start_meter"),
                            endMStr,
                            rs.getDouble("total_amount"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return list;
    }

    public boolean insert(Connection conn, HireAgreement h) throws SQLException {
        String sql = "INSERT INTO hire_agreements "
                + "(agreement_id, booking_id, user_id, issue_datetime, start_meter, issue_condition, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'ISSUED')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, h.getAgreementId());
            ps.setString(2, h.getBookingId());
            ps.setInt(3, h.getUserId());
            ps.setTimestamp(4, Timestamp.valueOf(h.getIssueDatetime()));
            ps.setInt(5, h.getStartMeter());
            ps.setString(6, h.getIssueCondition());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateOnReturn(Connection conn, HireAgreement h) throws SQLException {
        String sql = "UPDATE hire_agreements SET end_meter=?, actual_return_datetime=?, return_condition=?, "
                + "extra_hours=?, extra_charges=?, damage_charges=?, discount_amount=?, total_amount=?, status='RETURNED' "
                + "WHERE agreement_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, h.getEndMeter());
            ps.setTimestamp(2, Timestamp.valueOf(h.getActualReturnDatetime()));
            ps.setString(3, h.getReturnCondition());
            ps.setBigDecimal(4, h.getExtraHours());
            ps.setBigDecimal(5, h.getExtraCharges());
            ps.setBigDecimal(6, h.getDamageCharges());
            ps.setBigDecimal(7, h.getDiscountAmount());
            ps.setBigDecimal(8, h.getTotalAmount());
            ps.setString(9, h.getAgreementId());
            return ps.executeUpdate() > 0;
        }
    }

    private HireAgreement mapRow(ResultSet rs) throws SQLException {
        HireAgreement h = new HireAgreement();
        h.setAgreementId(rs.getString("agreement_id"));
        h.setBookingId(rs.getString("booking_id"));
        h.setUserId(rs.getInt("user_id"));
        h.setIssueDatetime(rs.getTimestamp("issue_datetime").toLocalDateTime());
        h.setStartMeter(rs.getInt("start_meter"));
        h.setIssueCondition(rs.getString("issue_condition"));
        int em = rs.getInt("end_meter");
        h.setEndMeter(rs.wasNull() ? null : em);
        Timestamp ret = rs.getTimestamp("actual_return_datetime");
        h.setActualReturnDatetime(ret != null ? ret.toLocalDateTime() : null);
        h.setReturnCondition(rs.getString("return_condition"));
        h.setExtraHours(rs.getBigDecimal("extra_hours"));
        h.setExtraCharges(rs.getBigDecimal("extra_charges"));
        h.setDamageCharges(rs.getBigDecimal("damage_charges"));
        h.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        h.setTotalAmount(rs.getBigDecimal("total_amount"));
        h.setStatus(rs.getString("status"));
        return h;
    }
}
