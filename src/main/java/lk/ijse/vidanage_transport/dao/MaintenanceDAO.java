package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.Maintenance;
import lk.ijse.vidanage_transport.model.tables.MaintenanceTbl;

public class MaintenanceDAO {

    public List<MaintenanceTbl> findAllTableRows(String keyword) throws SQLException {
        List<MaintenanceTbl> list = new ArrayList<>();
        boolean filter = keyword != null && !keyword.trim().isEmpty();
        String sql = "SELECT m.maintenance_id, CONCAT(v.reg_number, ' - ', v.make_model) AS vehicle_label, "
                + "m.service_date, m.service_type, m.description, m.cost, m.next_service_date, m.status "
                + "FROM maintenance m "
                + "JOIN vehicles v ON m.vehicle_id = v.vehicle_id "
                + (filter ? "WHERE v.reg_number LIKE ? OR v.make_model LIKE ? OR m.description LIKE ? " : "")
                + "ORDER BY m.service_date DESC, m.maintenance_id DESC";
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
                    Date nextDt = rs.getDate("next_service_date");
                    list.add(new MaintenanceTbl(
                            rs.getInt("maintenance_id"),
                            rs.getString("vehicle_label"),
                            rs.getDate("service_date").toString(),
                            rs.getString("service_type"),
                            rs.getString("description"),
                            rs.getDouble("cost"),
                            nextDt == null ? "-" : nextDt.toString(),
                            rs.getString("status")
                    ));
                }
            }
        }
        return list;
    }

    public Maintenance findById(int maintenanceId) throws SQLException {
        String sql = "SELECT m.*, CONCAT(v.reg_number, ' - ', v.make_model) AS vehicle_label "
                + "FROM maintenance m JOIN vehicles v ON m.vehicle_id = v.vehicle_id WHERE m.maintenance_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maintenanceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Maintenance m = new Maintenance();
                    m.setMaintenanceId(rs.getInt("maintenance_id"));
                    m.setVehicleId(rs.getInt("vehicle_id"));
                    m.setVehicleRegNo(rs.getString("vehicle_label"));
                    m.setServiceDate(rs.getDate("service_date").toLocalDate());
                    m.setServiceType(rs.getString("service_type"));
                    m.setDescription(rs.getString("description"));
                    int mr = rs.getInt("meter_reading");
                    m.setMeterReading(rs.wasNull() ? null : mr);
                    m.setCost(rs.getBigDecimal("cost"));
                    Date nsd = rs.getDate("next_service_date");
                    m.setNextServiceDate(nsd == null ? null : nsd.toLocalDate());
                    int nsm = rs.getInt("next_service_meter");
                    m.setNextServiceMeter(rs.wasNull() ? null : nsm);
                    m.setStatus(rs.getString("status"));
                    return m;
                }
            }
        }
        return null;
    }

    public boolean insert(Connection conn, Maintenance m) throws SQLException {
        String sql = "INSERT INTO maintenance "
                + "(vehicle_id, service_date, service_type, description, meter_reading, cost, next_service_date, next_service_meter, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, m);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Connection conn, Maintenance m) throws SQLException {
        String sql = "UPDATE maintenance SET vehicle_id=?, service_date=?, service_type=?, description=?, "
                + "meter_reading=?, cost=?, next_service_date=?, next_service_meter=?, status=? WHERE maintenance_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, m);
            ps.setInt(10, m.getMaintenanceId());
            return ps.executeUpdate() > 0;
        }
    }

    private void bind(PreparedStatement ps, Maintenance m) throws SQLException {
        ps.setInt(1, m.getVehicleId());
        ps.setDate(2, Date.valueOf(m.getServiceDate()));
        ps.setString(3, m.getServiceType());
        ps.setString(4, m.getDescription());
        if (m.getMeterReading() != null) ps.setInt(5, m.getMeterReading()); else ps.setNull(5, Types.INTEGER);
        ps.setBigDecimal(6, m.getCost());
        if (m.getNextServiceDate() != null) ps.setDate(7, Date.valueOf(m.getNextServiceDate())); else ps.setNull(7, Types.DATE);
        if (m.getNextServiceMeter() != null) ps.setInt(8, m.getNextServiceMeter()); else ps.setNull(8, Types.INTEGER);
        ps.setString(9, m.getStatus());
    }
}
