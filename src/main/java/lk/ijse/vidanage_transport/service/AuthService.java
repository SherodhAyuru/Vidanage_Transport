package lk.ijse.vidanage_transport.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.dao.UserDAO;
import lk.ijse.vidanage_transport.model.User;
import lk.ijse.vidanage_transport.model.tables.UserTbl;
import lk.ijse.vidanage_transport.util.PasswordUtil;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws SQLException {
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            throw new IllegalArgumentException("Username and Password are required.");
        }
        return userDAO.authenticate(username.trim(), password);
    }

    public boolean verifyOwnerApproval(String ownerUsername, String ownerPassword) throws SQLException {
        if (ValidationUtil.isBlank(ownerUsername) || ValidationUtil.isBlank(ownerPassword)) {
            return false;
        }
        return userDAO.verifyOwnerCredentials(ownerUsername.trim(), ownerPassword);
    }

    public boolean existsActiveUsername(String username) throws SQLException {
        return userDAO.existsActiveUsername(username.trim());
    }

    public String getOwnerEmail() throws SQLException {
        return userDAO.findActiveOwnerEmail();
    }

    public boolean resetPasswordByUsername(String username, String newPassword) throws SQLException {
        if (newPassword == null || newPassword.trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        return userDAO.updatePasswordByUsername(username.trim(), PasswordUtil.hash(newPassword.trim()));
    }

    public void changeOwnPassword(int userId, String username, String currentPassword, String newPassword) throws SQLException {
        if (userDAO.authenticate(username, currentPassword) == null) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.trim().length() < 4) {
            throw new IllegalArgumentException("New password must be at least 4 characters.");
        }
        userDAO.updatePasswordById(userId, PasswordUtil.hash(newPassword.trim()));
    }

    public List<UserTbl> getUsers(String searchType, String keyword) throws SQLException {
        String where = "";
        String param = null;
        if (!ValidationUtil.isBlank(keyword)) {
            String k = keyword.trim();
            if ("By User ID".equals(searchType)) {
                if (!ValidationUtil.isValidInt(k)) {
                    throw new IllegalArgumentException("User ID must be a valid number.");
                }
                where = "WHERE user_id = ?";
                param = k;
            } else if ("By Full Name".equals(searchType)) {
                where = "WHERE full_name LIKE ?";
                param = "%" + k + "%";
            } else {
                where = "WHERE username LIKE ?";
                param = "%" + k + "%";
            }
        }
        List<UserTbl> rows = new ArrayList<>();
        for (User u : userDAO.findAll(where, param)) {
            rows.add(new UserTbl(
                    u.getUserId(),
                    u.getFullName(),
                    u.getUsername(),
                    u.getEmail() == null ? "-" : u.getEmail(),
                    u.getRole(),
                    u.getStatus()
            ));
        }
        return rows;
    }

    public User getUserById(int userId) throws SQLException {
        return userDAO.findById(userId);
    }

    public void addUser(String fullName, String username, String email, String plainPassword, String role, String status)
            throws SQLException {
        requireOwner();
        validateUserInputs(fullName, username, email, role, status);
        if (plainPassword == null || plainPassword.trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        User u = new User(0, username.trim(), PasswordUtil.hash(plainPassword.trim()), role, fullName.trim(),
                ValidationUtil.isBlank(email) ? null : email.trim(), status);
        userDAO.save(u);
    }

    public void updateUser(int userId, String fullName, String username, String email, String plainPassword, String role, String status)
            throws SQLException {
        requireOwner();
        validateUserInputs(fullName, username, email, role, status);
        if (userId == SessionContext.getUserId() && "INACTIVE".equalsIgnoreCase(status)) {
            throw new IllegalArgumentException("You cannot deactivate your own currently logged-in account.");
        }
        boolean updatePass = !ValidationUtil.isBlank(plainPassword);
        if (updatePass && plainPassword.trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        User u = new User(userId, username.trim(),
                updatePass ? PasswordUtil.hash(plainPassword.trim()) : null,
                role, fullName.trim(),
                ValidationUtil.isBlank(email) ? null : email.trim(),
                status);
        userDAO.update(u, updatePass);
    }

    public void deactivateUser(int userId) throws SQLException {
        requireOwner();
        if (userId == SessionContext.getUserId()) {
            throw new IllegalArgumentException("You cannot deactivate your own currently logged-in account.");
        }
        userDAO.deactivate(userId);
    }

    private void validateUserInputs(String fullName, String username, String email, String role, String status) {
        if (ValidationUtil.isBlank(fullName) || !fullName.trim().matches(ValidationUtil.NAME_REGEX)) {
            throw new IllegalArgumentException("Invalid Full Name.");
        }
        if (ValidationUtil.isBlank(username) || !username.trim().matches(ValidationUtil.USERNAME_REGEX)) {
            throw new IllegalArgumentException("Username must be 3-30 letters, numbers, or underscores.");
        }
        if (!ValidationUtil.isBlank(email) && !email.trim().matches(ValidationUtil.EMAIL_REGEX)) {
            throw new IllegalArgumentException("Invalid Email address.");
        }
        if (ValidationUtil.isBlank(role) || ValidationUtil.isBlank(status)) {
            throw new IllegalArgumentException("Role and Status are required.");
        }
    }

    private void requireOwner() {
        if (!SessionContext.isOwner()) {
            throw new SecurityException("Only the Owner can manage user accounts.");
        }
    }
}
