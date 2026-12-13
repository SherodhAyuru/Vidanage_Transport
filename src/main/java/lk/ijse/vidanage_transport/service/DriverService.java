package lk.ijse.vidanage_transport.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.dao.DriverDAO;
import lk.ijse.vidanage_transport.model.Driver;
import lk.ijse.vidanage_transport.model.tables.DriverTbl;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class DriverService {

    private final DriverDAO driverDAO = new DriverDAO();

    public List<DriverTbl> searchDrivers(String searchType, String keyword) throws SQLException {
        String where = "";
        String param = null;
        if (!ValidationUtil.isBlank(keyword)) {
            String k = keyword.trim();
            if ("By NIC".equals(searchType)) {
                where = "WHERE nic LIKE ?";
                param = "%" + k + "%";
            } else if ("By Licence No".equals(searchType)) {
                where = "WHERE licence_no LIKE ?";
                param = "%" + k + "%";
            } else if ("By Status".equals(searchType)) {
                where = "WHERE status LIKE ?";
                param = "%" + k + "%";
            } else {
                where = "WHERE name LIKE ?";
                param = "%" + k + "%";
            }
        }
        List<DriverTbl> list = new ArrayList<>();
        for (Driver d : driverDAO.findAll(where, param)) {
            list.add(new DriverTbl(
                    d.getDriverId(),
                    d.getName(),
                    d.getNic(),
                    d.getPhone(),
                    d.getLicenceNo(),
                    d.getLicenceExpiry().toString(),
                    d.getDailyCharge().doubleValue(),
                    d.getStatus()
            ));
        }
        return list;
    }

    public Driver getDriverById(int driverId) throws SQLException {
        return driverDAO.findById(driverId);
    }

    public void saveDriver(Driver d) throws SQLException {
        requireOwner();
        validateDriver(d);
        driverDAO.save(d);
    }

    public void updateDriver(Driver d) throws SQLException {
        requireOwner();
        validateDriver(d);
        driverDAO.update(d);
    }

    public void deactivateDriver(int driverId) throws SQLException {
        requireOwner();
        driverDAO.deactivate(driverId);
    }

    private void validateDriver(Driver d) {
        if (ValidationUtil.isBlank(d.getName()) || !d.getName().trim().matches(ValidationUtil.NAME_REGEX)) {
            throw new IllegalArgumentException("Invalid Driver Name.");
        }
        if (ValidationUtil.isBlank(d.getNic()) || !d.getNic().trim().matches(ValidationUtil.NIC_REGEX)) {
            throw new IllegalArgumentException("Invalid NIC Number (9 digits+V/X or 12 digits).");
        }
        d.setNic(d.getNic().trim().toUpperCase());
        if (ValidationUtil.isBlank(d.getPhone()) || !d.getPhone().trim().matches(ValidationUtil.PHONE_REGEX)) {
            throw new IllegalArgumentException("Invalid Phone Number (e.g. 0771234567).");
        }
        if (ValidationUtil.isBlank(d.getLicenceNo()) || !d.getLicenceNo().trim().matches(ValidationUtil.LICENCE_REGEX)) {
            throw new IllegalArgumentException("Invalid Driving Licence Number.");
        }
        d.setLicenceNo(d.getLicenceNo().trim().toUpperCase());
        if (d.getLicenceExpiry() == null) {
            throw new IllegalArgumentException("Licence Expiry Date is required.");
        }
        if (d.getDailyCharge() == null || d.getDailyCharge().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Daily charge cannot be negative.");
        }
    }

    private void requireOwner() {
        if (!SessionContext.isOwner()) {
            throw new SecurityException("Only the Owner can add, update, or deactivate drivers.");
        }
    }
}
