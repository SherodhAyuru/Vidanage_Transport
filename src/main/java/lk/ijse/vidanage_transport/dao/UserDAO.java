package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.User;
import lk.ijse.vidanage_transport.util.PasswordUtil;

public class UserDAO {

    public User authenticate(String username, String plainPassword) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND status = 'ACTIVE'";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verify(plainPassword, storedHash)) {
                        return mapRow(rs);
                    }
                }
            }
        }
        return null;
    }

    public boolean verifyOwnerCredentials(String username, String plainPassword) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE username = ? AND role = 'OWNER' AND status = 'ACTIVE'";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return PasswordUtil.verify(plainPassword, rs.getString("password_hash"));
                }
            }
        }
        return false;
    }

    public User findById(int userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsActiveUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? AND status = 'ACTIVE'";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String findActiveOwnerEmail() throws SQLException {
        String sql = "SELECT email FROM users WHERE role = 'OWNER' AND status = 'ACTIVE' AND email IS NOT NULL AND email <> '' LIMIT 1";
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("email").trim();
            }
        }
        return null;
    }

    public List<User> findAll(String whereClause, String param) throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users " + (whereClause == null ? "" : whereClause) + " ORDER BY user_id";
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

    public boolean save(User u) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role, full_name, email, status) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRole());
            ps.setString(4, u.getFullName());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(User u, boolean updatePassword) throws SQLException {
        String sql = updatePassword
                ? "UPDATE users SET full_name=?, username=?, email=?, password_hash=?, role=?, status=? WHERE user_id=?"
                : "UPDATE users SET full_name=?, username=?, email=?, role=?, status=? WHERE user_id=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getEmail());
            if (updatePassword) {
                ps.setString(4, u.getPasswordHash());
                ps.setString(5, u.getRole());
                ps.setString(6, u.getStatus());
                ps.setInt(7, u.getUserId());
            } else {
                ps.setString(4, u.getRole());
                ps.setString(5, u.getStatus());
                ps.setInt(6, u.getUserId());
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deactivate(int userId) throws SQLException {
        String sql = "UPDATE users SET status = 'INACTIVE' WHERE user_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePasswordById(int userId, String newHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePasswordByUsername(String username, String newHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE username = ? AND status = 'ACTIVE'";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("role"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("status")
        );
    }
}
