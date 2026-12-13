package lk.ijse.vidanage_transport.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.db.DBConnection;
import lk.ijse.vidanage_transport.model.Customer;

public class CustomerDAO {

    public List<Customer> findAll(String whereClause, String param) throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers " + (whereClause == null ? "" : whereClause + " ") + "ORDER BY customer_id";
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

    public Customer findById(int customerId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean save(Customer c) throws SQLException {
        String sql = "INSERT INTO customers (name, nic_or_passport, phone, email, address, licence_no, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getNicOrPassport());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getAddress());
            ps.setString(6, c.getLicenceNo());
            ps.setString(7, c.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Customer c) throws SQLException {
        String sql = "UPDATE customers SET name=?, nic_or_passport=?, phone=?, email=?, address=?, licence_no=?, status=? WHERE customer_id=?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getNicOrPassport());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getAddress());
            ps.setString(6, c.getLicenceNo());
            ps.setString(7, c.getStatus());
            ps.setInt(8, c.getCustomerId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deactivate(int customerId) throws SQLException {
        String sql = "UPDATE customers SET status = 'INACTIVE' WHERE customer_id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setName(rs.getString("name"));
        c.setNicOrPassport(rs.getString("nic_or_passport"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setAddress(rs.getString("address"));
        c.setLicenceNo(rs.getString("licence_no"));
        c.setStatus(rs.getString("status"));
        return c;
    }
}
