package lk.ijse.vidanage_transport.service;

import java.sql.SQLException;
import lk.ijse.vidanage_transport.dao.SettingsDAO;
import lk.ijse.vidanage_transport.model.CompanySettings;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class SettingsService {

    private final SettingsDAO settingsDAO = new SettingsDAO();

    public CompanySettings getSettings() throws SQLException {
        return settingsDAO.getSettings();
    }

    public boolean saveSettings(CompanySettings s) throws SQLException {
        if (!SessionContext.isOwner()) {
            throw new SecurityException("Only the Owner can modify system settings.");
        }
        if (ValidationUtil.isBlank(s.getCompanyName())) {
            throw new IllegalArgumentException("Company Name is required.");
        }
        if (s.getAlertDaysBefore() < 1 || s.getAlertDaysBefore() > 365) {
            throw new IllegalArgumentException("Alert days threshold must be between 1 and 365.");
        }
        return settingsDAO.updateSettings(s);
    }
}
