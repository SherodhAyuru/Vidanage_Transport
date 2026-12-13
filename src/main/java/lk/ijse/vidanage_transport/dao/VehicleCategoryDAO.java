package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.VehicleCategory;

public class VehicleCategoryDAO {

    public List<VehicleCategory> findAll(boolean activeOnly) throws SQLException {
        List<VehicleCategory> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicle_categories "
                + (activeOnly ? "WHERE status = 'ACTIVE' " : "")
                + "ORDER BY category_id";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public VehicleCategory findById(int categoryId) throws SQLException {
        String sql = "SELECT * FROM vehicle_categories WHERE category_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean save(VehicleCategory c) throws SQLException {
        String sql = "INSERT INTO vehicle_categories (name, daily_rate, rate_per_km, extra_hour_rate, status) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setBigDecimal(2, c.getDailyRate());
            ps.setBigDecimal(3, c.getRatePerKm());
            ps.setBigDecimal(4, c.getExtraHourRate());
            ps.setString(5, c.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(VehicleCategory c) throws SQLException {
        String sql = "UPDATE vehicle_categories SET name=?, daily_rate=?, rate_per_km=?, extra_hour_rate=?, status=? WHERE category_id=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setBigDecimal(2, c.getDailyRate());
            ps.setBigDecimal(3, c.getRatePerKm());
            ps.setBigDecimal(4, c.getExtraHourRate());
            ps.setString(5, c.getStatus());
            ps.setInt(6, c.getCategoryId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deactivate(int categoryId) throws SQLException {
        String sql = "UPDATE vehicle_categories SET status = 'INACTIVE' WHERE category_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            return ps.executeUpdate() > 0;
        }
    }

    private VehicleCategory mapRow(ResultSet rs) throws SQLException {
        return new VehicleCategory(
                rs.getInt("category_id"),
                rs.getString("name"),
                rs.getBigDecimal("daily_rate"),
                rs.getBigDecimal("rate_per_km"),
                rs.getBigDecimal("extra_hour_rate"),
                rs.getString("status")
        );
    }
}
