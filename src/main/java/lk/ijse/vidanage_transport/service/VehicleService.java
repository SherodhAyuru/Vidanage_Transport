package lk.ijse.vidanage_transport.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.dao.VehicleCategoryDAO;
import lk.ijse.vidanage_transport.dao.VehicleDAO;
import lk.ijse.vidanage_transport.model.Vehicle;
import lk.ijse.vidanage_transport.model.VehicleCategory;
import lk.ijse.vidanage_transport.model.tables.CategoryTbl;
import lk.ijse.vidanage_transport.model.tables.VehicleTbl;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class VehicleService {

    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final VehicleCategoryDAO categoryDAO = new VehicleCategoryDAO();

    public List<VehicleTbl> searchVehicles(String searchType, String keyword) throws SQLException {
        String where = "";
        String param = null;
        if (!ValidationUtil.isBlank(keyword)) {
            String k = keyword.trim();
            if ("By Reg Number".equals(searchType)) {
                where = "WHERE v.reg_number LIKE ?";
                param = "%" + k + "%";
            } else if ("By Category".equals(searchType)) {
                where = "WHERE vc.name LIKE ?";
                param = "%" + k + "%";
            } else if ("By Status".equals(searchType)) {
                where = "WHERE v.status LIKE ?";
                param = "%" + k + "%";
            } else {
                where = "WHERE v.make_model LIKE ?";
                param = "%" + k + "%";
            }
        }
        List<VehicleTbl> rows = new ArrayList<>();
        for (Vehicle v : vehicleDAO.findAll(where, param)) {
            rows.add(new VehicleTbl(
                    v.getVehicleId(),
                    v.getRegNumber(),
                    v.getCategoryName(),
                    v.getMakeModel(),
                    v.getSeats(),
                    v.getFuelType(),
                    v.getStatus(),
                    v.getCurrentMeter(),
                    v.getInsuranceExpiry().toString(),
                    v.getRevenueLicenceExpiry().toString()
            ));
        }
        return rows;
    }

    public List<Vehicle> getAllVehicleModels() throws SQLException {
        return vehicleDAO.findAll("", null);
    }

    public Vehicle getVehicleById(int vehicleId) throws SQLException {
        return vehicleDAO.findById(vehicleId);
    }

    public void saveVehicle(Vehicle v) throws SQLException {
        requireOwner();
        validateVehicle(v);
        vehicleDAO.save(v);
    }

    public void updateVehicle(Vehicle v) throws SQLException {
        requireOwner();
        validateVehicle(v);
        vehicleDAO.update(v);
    }

    public void deactivateVehicle(int vehicleId) throws SQLException {
        requireOwner();
        vehicleDAO.deactivate(vehicleId);
    }

    public List<VehicleCategory> getActiveCategories() throws SQLException {
        return categoryDAO.findAll(true);
    }

    public List<CategoryTbl> getAllCategoriesTable() throws SQLException {
        List<CategoryTbl> list = new ArrayList<>();
        for (VehicleCategory c : categoryDAO.findAll(false)) {
            list.add(new CategoryTbl(
                    c.getCategoryId(),
                    c.getName(),
                    c.getDailyRate().doubleValue(),
                    c.getRatePerKm().doubleValue(),
                    c.getExtraHourRate().doubleValue(),
                    c.getStatus()
            ));
        }
        return list;
    }

    public VehicleCategory getCategoryById(int categoryId) throws SQLException {
        return categoryDAO.findById(categoryId);
    }

    public void saveCategory(VehicleCategory c) throws SQLException {
        requireOwner();
        validateCategory(c);
        categoryDAO.save(c);
    }

    public void updateCategory(VehicleCategory c) throws SQLException {
        requireOwner();
        validateCategory(c);
        categoryDAO.update(c);
    }

    public void deactivateCategory(int categoryId) throws SQLException {
        requireOwner();
        categoryDAO.deactivate(categoryId);
    }

    private void validateVehicle(Vehicle v) {
        if (ValidationUtil.isBlank(v.getRegNumber()) || !v.getRegNumber().trim().toUpperCase().matches(ValidationUtil.VEHICLE_REG_REGEX)) {
            throw new IllegalArgumentException("Invalid Registration Number (e.g. WP CAB-4512 or CAB-4512).");
        }
        v.setRegNumber(v.getRegNumber().trim().toUpperCase());
        if (v.getCategoryId() <= 0) {
            throw new IllegalArgumentException("Please select a Vehicle Category.");
        }
        if (ValidationUtil.isBlank(v.getMakeModel())) {
            throw new IllegalArgumentException("Make & Model is required.");
        }
        if (v.getSeats() < 1 || v.getSeats() > 80) {
            throw new IllegalArgumentException("Seats must be between 1 and 80.");
        }
        if (v.getInsuranceExpiry() == null || v.getRevenueLicenceExpiry() == null) {
            throw new IllegalArgumentException("Insurance and Revenue Licence expiry dates are required.");
        }
        if (v.getCurrentMeter() < 0) {
            throw new IllegalArgumentException("Current meter reading cannot be negative.");
        }
    }

    private void validateCategory(VehicleCategory c) {
        if (ValidationUtil.isBlank(c.getName())) {
            throw new IllegalArgumentException("Category name is required.");
        }
        if (c.getDailyRate() == null || c.getDailyRate().compareTo(BigDecimal.ZERO) <= 0
                || c.getRatePerKm() == null || c.getRatePerKm().compareTo(BigDecimal.ZERO) < 0
                || c.getExtraHourRate() == null || c.getExtraHourRate().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Rates must be valid positive numbers.");
        }
    }

    private void requireOwner() {
        if (!SessionContext.isOwner()) {
            throw new SecurityException("Only the Owner can modify vehicles or hire rates.");
        }
    }
}
