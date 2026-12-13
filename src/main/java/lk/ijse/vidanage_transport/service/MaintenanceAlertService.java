package lk.ijse.vidanage_transport.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lk.ijse.vidanage_transport.dao.DriverDAO;
import lk.ijse.vidanage_transport.dao.MaintenanceDAO;
import lk.ijse.vidanage_transport.dao.SettingsDAO;
import lk.ijse.vidanage_transport.dao.VehicleDAO;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.CompanySettings;
import lk.ijse.vidanage_transport.model.Driver;
import lk.ijse.vidanage_transport.model.Maintenance;
import lk.ijse.vidanage_transport.model.Vehicle;
import lk.ijse.vidanage_transport.model.tables.AlertTbl;
import lk.ijse.vidanage_transport.model.tables.MaintenanceTbl;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class MaintenanceAlertService {

    private static final int METER_ALERT_BUFFER_KM = 500;

    private final MaintenanceDAO maintenanceDAO = new MaintenanceDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final DriverDAO driverDAO = new DriverDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();

    public List<MaintenanceTbl> searchMaintenance(String keyword) throws SQLException {
        return maintenanceDAO.findAllTableRows(keyword);
    }

    public Maintenance getMaintenanceById(int id) throws SQLException {
        return maintenanceDAO.findById(id);
    }

    public void saveMaintenance(Maintenance m) throws SQLException {
        requireOwner();
        validateMaintenance(m);

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            maintenanceDAO.insert(conn, m);
            String targetStatus = "IN_PROGRESS".equals(m.getStatus()) ? "IN_SERVICE" : "AVAILABLE";
            vehicleDAO.updateAfterMaintenance(
                    conn, m.getVehicleId(), m.getMeterReading(),
                    m.getNextServiceDate(), m.getNextServiceMeter(), targetStatus
            );

            conn.commit();
        } catch (SQLException | RuntimeException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw ex;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        }
    }

    public void updateMaintenance(Maintenance m) throws SQLException {
        requireOwner();
        validateMaintenance(m);

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            maintenanceDAO.update(conn, m);
            String targetStatus = "IN_PROGRESS".equals(m.getStatus()) ? "IN_SERVICE" : "AVAILABLE";
            vehicleDAO.updateAfterMaintenance(
                    conn, m.getVehicleId(), m.getMeterReading(),
                    m.getNextServiceDate(), m.getNextServiceMeter(), targetStatus
            );

            conn.commit();
        } catch (SQLException | RuntimeException ex) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw ex;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        }
    }

    public List<AlertTbl> getActiveAlerts() throws SQLException {
        int alertDays = 30;
        CompanySettings settings = settingsDAO.getSettings();
        if (settings != null) {
            if (!settings.isEnableExpiryAlerts()) {
                return List.of();
            }
            if (settings.getAlertDaysBefore() > 0) {
                alertDays = settings.getAlertDaysBefore();
            }
        }

        LocalDate today = LocalDate.now();
        List<AlertTbl> alerts = new ArrayList<>();

        for (Vehicle v : vehicleDAO.findAll("WHERE v.status <> 'INACTIVE'", null)) {
            String target = v.getRegNumber() + " (" + v.getMakeModel() + ")";
            addDateAlert(alerts, "VEHICLE", target, "Insurance Expiry", v.getInsuranceExpiry(), today, alertDays);
            addDateAlert(alerts, "VEHICLE", target, "Revenue Licence Expiry", v.getRevenueLicenceExpiry(), today, alertDays);

            if (v.getNextServiceDate() != null) {
                addDateAlert(alerts, "SERVICE", target, "Scheduled Service Date", v.getNextServiceDate(), today, alertDays);
            }
            if (v.getNextServiceMeter() != null) {
                int remainingKm = v.getNextServiceMeter() - v.getCurrentMeter();
                if (remainingKm <= 0) {
                    alerts.add(new AlertTbl(
                            "SERVICE", target, "Service Meter Overdue",
                            "Overdue by " + Math.abs(remainingKm) + " km (Current: " + v.getCurrentMeter() + " km)",
                            "EXPIRED / OVERDUE"
                    ));
                } else if (remainingKm <= METER_ALERT_BUFFER_KM) {
                    alerts.add(new AlertTbl(
                            "SERVICE", target, "Service Meter Due Soon",
                            remainingKm + " km remaining (Due at " + v.getNextServiceMeter() + " km)",
                            "DUE SOON"
                    ));
                }
            }
        }

        for (Driver d : driverDAO.findAll("WHERE status <> 'INACTIVE'", null)) {
            String target = d.getName() + " (" + d.getLicenceNo() + ")";
            addDateAlert(alerts, "DRIVER", target, "Driving Licence Expiry", d.getLicenceExpiry(), today, alertDays);
        }

        alerts.sort(Comparator.comparingInt(a -> "EXPIRED / OVERDUE".equals(a.getSeverity()) ? 0 : 1));
        return alerts;
    }

    private void addDateAlert(List<AlertTbl> alerts, String category, String target,
                              String alertType, LocalDate dueDate, LocalDate today, int alertDays) {
        if (dueDate == null) {
            return;
        }
        long daysLeft = ChronoUnit.DAYS.between(today, dueDate);
        if (daysLeft < 0) {
            alerts.add(new AlertTbl(
                    category, target, alertType,
                    "Expired " + Math.abs(daysLeft) + " day(s) ago (" + dueDate + ")",
                    "EXPIRED / OVERDUE"
            ));
        } else if (daysLeft <= alertDays) {
            alerts.add(new AlertTbl(
                    category, target, alertType,
                    daysLeft == 0 ? "Expires TODAY (" + dueDate + ")" : "Due in " + daysLeft + " day(s) (" + dueDate + ")",
                    "DUE SOON"
            ));
        }
    }

    private void validateMaintenance(Maintenance m) {
        if (m.getVehicleId() <= 0) {
            throw new IllegalArgumentException("Please select a Vehicle.");
        }
        if (m.getServiceDate() == null) {
            throw new IllegalArgumentException("Service date is required.");
        }
        if (ValidationUtil.isBlank(m.getServiceType())) {
            throw new IllegalArgumentException("Service type is required.");
        }
        if (ValidationUtil.isBlank(m.getDescription())) {
            throw new IllegalArgumentException("Service description is required.");
        }
        if (m.getCost() == null || m.getCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cost cannot be negative.");
        }
    }

    private void requireOwner() {
        if (!SessionContext.isOwner()) {
            throw new SecurityException("Only the Owner can record or update maintenance.");
        }
    }
}
