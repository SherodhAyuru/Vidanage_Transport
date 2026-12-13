package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.CompanySettings;

public class SettingsDAO {

    public CompanySettings getSettings() throws SQLException {
        String sql = "SELECT * FROM company_settings WHERE setting_id = 1";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                CompanySettings s = new CompanySettings();
                s.setSettingId(rs.getInt("setting_id"));
                s.setCompanyName(rs.getString("company_name"));
                s.setContact(rs.getString("contact"));
                s.setAddress(rs.getString("address"));
                s.setBrTaxNo(rs.getString("br_tax_no"));
                s.setInvoiceFooter(rs.getString("invoice_footer"));
                s.setCurrency(rs.getString("currency"));
                s.setAlertDaysBefore(rs.getInt("alert_days_before"));
                s.setAutoPrintInvoice(rs.getBoolean("auto_print_invoice"));
                s.setEnableExpiryAlerts(rs.getBoolean("enable_expiry_alerts"));
                return s;
            }
        }
        return null;
    }

    public boolean updateSettings(CompanySettings s) throws SQLException {
        String sql = "UPDATE company_settings SET company_name=?, contact=?, address=?, br_tax_no=?, "
                + "invoice_footer=?, currency=?, alert_days_before=?, auto_print_invoice=?, enable_expiry_alerts=? "
                + "WHERE setting_id = 1";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getCompanyName());
            ps.setString(2, s.getContact());
            ps.setString(3, s.getAddress());
            ps.setString(4, s.getBrTaxNo());
            ps.setString(5, s.getInvoiceFooter());
            ps.setString(6, s.getCurrency());
            ps.setInt(7, s.getAlertDaysBefore());
            ps.setBoolean(8, s.isAutoPrintInvoice());
            ps.setBoolean(9, s.isEnableExpiryAlerts());
            return ps.executeUpdate() > 0;
        }
    }
}
