package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.Vehicle;

public class VehicleDAO {

    public List<Vehicle> findAll(String whereClause, String param) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT v.*, vc.name AS category_name "
                + "FROM vehicles v JOIN vehicle_categories vc ON v.category_id = vc.category_id "
                + (whereClause == null ? "" : whereClause + " ")
                + "ORDER BY v.vehicle_id";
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

    public Vehicle findById(int vehicleId) throws SQLException {
        String sql = "SELECT v.*, vc.name AS category_name "
                + "FROM vehicles v JOIN vehicle_categories vc ON v.category_id = vc.category_id "
                + "WHERE v.vehicle_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Vehicle> findAvailableForRange(LocalDateTime pickup, LocalDateTime returnDt, Integer categoryId, String excludeBookingId)
            throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT v.*, vc.name AS category_name "
                + "FROM vehicles v "
                + "JOIN vehicle_categories vc ON v.category_id = vc.category_id "
                + "WHERE v.status NOT IN ('INACTIVE', 'IN_SERVICE') "
                + "AND vc.status = 'ACTIVE' "
                + (categoryId != null ? "AND v.category_id = ? " : "")
                + "AND v.vehicle_id NOT IN ("
                + "    SELECT b.vehicle_id FROM bookings b "
                + "    WHERE b.status IN ('CONFIRMED', 'ON_HIRE') "
                + (excludeBookingId != null ? "AND b.booking_id <> ? " : "")
                + "    AND b.pickup_datetime < ? AND b.return_datetime > ?"
                + ") ORDER BY vc.name, v.reg_number";

        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (categoryId != null) {
                ps.setInt(idx++, categoryId);
            }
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

    public boolean save(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicles "
                + "(reg_number, category_id, make_model, seats, fuel_type, status, insurance_expiry, revenue_licence_expiry, current_meter, next_service_date, next_service_meter) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindFields(ps, v);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Vehicle v) throws SQLException {
        String sql = "UPDATE vehicles SET reg_number=?, category_id=?, make_model=?, seats=?, fuel_type=?, status=?, "
                + "insurance_expiry=?, revenue_licence_expiry=?, current_meter=?, next_service_date=?, next_service_meter=? "
                + "WHERE vehicle_id=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindFields(ps, v);
            ps.setInt(12, v.getVehicleId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deactivate(int vehicleId) throws SQLException {
        return updateStatus(DBConnection.getInstance().getConnection(), vehicleId, "INACTIVE");
    }

    public boolean updateStatus(Connection conn, int vehicleId, String status) throws SQLException {
        String sql = "UPDATE vehicles SET status = ? WHERE vehicle_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateMeterAndStatus(Connection conn, int vehicleId, int newMeter, String newStatus) throws SQLException {
        String sql = "UPDATE vehicles SET current_meter = ?, status = ? WHERE vehicle_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newMeter);
            ps.setString(2, newStatus);
            ps.setInt(3, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateAfterMaintenance(Connection conn, int vehicleId, Integer meterReading,
                                          java.time.LocalDate nextServiceDate, Integer nextServiceMeter, String newStatus)
            throws SQLException {
        String sql = "UPDATE vehicles SET "
                + "current_meter = COALESCE(?, current_meter), "
                + "next_service_date = COALESCE(?, next_service_date), "
                + "next_service_meter = COALESCE(?, next_service_meter), "
                + "status = ? "
                + "WHERE vehicle_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (meterReading != null) ps.setInt(1, meterReading); else ps.setNull(1, Types.INTEGER);
            if (nextServiceDate != null) ps.setDate(2, Date.valueOf(nextServiceDate)); else ps.setNull(2, Types.DATE);
            if (nextServiceMeter != null) ps.setInt(3, nextServiceMeter); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, newStatus);
            ps.setInt(5, vehicleId);
            return ps.executeUpdate() > 0;
        }
    }

    private void bindFields(PreparedStatement ps, Vehicle v) throws SQLException {
        ps.setString(1, v.getRegNumber());
        ps.setInt(2, v.getCategoryId());
        ps.setString(3, v.getMakeModel());
        ps.setInt(4, v.getSeats());
        ps.setString(5, v.getFuelType());
        ps.setString(6, v.getStatus());
        ps.setDate(7, Date.valueOf(v.getInsuranceExpiry()));
        ps.setDate(8, Date.valueOf(v.getRevenueLicenceExpiry()));
        ps.setInt(9, v.getCurrentMeter());
        if (v.getNextServiceDate() != null) ps.setDate(10, Date.valueOf(v.getNextServiceDate()));
        else ps.setNull(10, Types.DATE);
        if (v.getNextServiceMeter() != null) ps.setInt(11, v.getNextServiceMeter());
        else ps.setNull(11, Types.INTEGER);
    }

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle();
        v.setVehicleId(rs.getInt("vehicle_id"));
        v.setRegNumber(rs.getString("reg_number"));
        v.setCategoryId(rs.getInt("category_id"));
        v.setCategoryName(rs.getString("category_name"));
        v.setMakeModel(rs.getString("make_model"));
        v.setSeats(rs.getInt("seats"));
        v.setFuelType(rs.getString("fuel_type"));
        v.setStatus(rs.getString("status"));
        v.setInsuranceExpiry(rs.getDate("insurance_expiry").toLocalDate());
        v.setRevenueLicenceExpiry(rs.getDate("revenue_licence_expiry").toLocalDate());
        v.setCurrentMeter(rs.getInt("current_meter"));
        Date nsDate = rs.getDate("next_service_date");
        v.setNextServiceDate(nsDate != null ? nsDate.toLocalDate() : null);
        int nsMeter = rs.getInt("next_service_meter");
        v.setNextServiceMeter(rs.wasNull() ? null : nsMeter);
        return v;
    }
}
