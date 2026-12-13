package lk.ijse.vidanage_transport.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lk.ijse.vidanage_transport.dao.CustomerDAO;
import lk.ijse.vidanage_transport.model.Customer;
import lk.ijse.vidanage_transport.model.tables.CustomerTbl;
import lk.ijse.vidanage_transport.util.SessionContext;
import lk.ijse.vidanage_transport.util.ValidationUtil;

public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public List<CustomerTbl> searchCustomers(String searchType, String keyword) throws SQLException {
        String where = "";
        String param = null;
        if (!ValidationUtil.isBlank(keyword)) {
            String k = keyword.trim();
            if ("By Customer ID".equals(searchType)) {
                if (!ValidationUtil.isValidInt(k)) {
                    throw new IllegalArgumentException("Customer ID must be a number.");
                }
                where = "WHERE customer_id = ?";
                param = k;
            } else if ("By NIC / Passport".equals(searchType)) {
                where = "WHERE nic_or_passport LIKE ?";
                param = "%" + k + "%";
            } else if ("By Phone".equals(searchType)) {
                where = "WHERE phone LIKE ?";
                param = "%" + k + "%";
            } else {
                where = "WHERE name LIKE ?";
                param = "%" + k + "%";
            }
        }
        List<CustomerTbl> list = new ArrayList<>();
        for (Customer c : customerDAO.findAll(where, param)) {
            list.add(new CustomerTbl(
                    c.getCustomerId(),
                    c.getName(),
                    c.getNicOrPassport(),
                    c.getPhone(),
                    c.getLicenceNo() == null ? "-" : c.getLicenceNo(),
                    c.getAddress() == null ? "-" : c.getAddress(),
                    c.getStatus()
            ));
        }
        return list;
    }

    public List<Customer> getActiveCustomers() throws SQLException {
        return customerDAO.findAll("WHERE status = 'ACTIVE'", null);
    }

    public Customer getCustomerById(int customerId) throws SQLException {
        return customerDAO.findById(customerId);
    }

    public void saveCustomer(Customer c) throws SQLException {
        validateCustomer(c);
        c.setStatus("ACTIVE");
        customerDAO.save(c);
    }

    public void updateCustomer(Customer c) throws SQLException {
        validateCustomer(c);
        if (!SessionContext.isOwner() && "INACTIVE".equalsIgnoreCase(c.getStatus())) {
            throw new SecurityException("Only the Owner can deactivate customer records.");
        }
        customerDAO.update(c);
    }

    public void deactivateCustomer(int customerId) throws SQLException {
        if (!SessionContext.isOwner()) {
            throw new SecurityException("Only the Owner can deactivate customer records.");
        }
        customerDAO.deactivate(customerId);
    }

    private void validateCustomer(Customer c) {
        if (ValidationUtil.isBlank(c.getName()) || !c.getName().trim().matches(ValidationUtil.NAME_REGEX)) {
            throw new IllegalArgumentException("Invalid Customer Name.");
        }
        if (ValidationUtil.isBlank(c.getNicOrPassport()) || !c.getNicOrPassport().trim().matches(ValidationUtil.NIC_OR_PASSPORT_REGEX)) {
            throw new IllegalArgumentException("Invalid NIC or Passport number.");
        }
        c.setNicOrPassport(c.getNicOrPassport().trim().toUpperCase());
        if (ValidationUtil.isBlank(c.getPhone()) || !c.getPhone().trim().matches(ValidationUtil.PHONE_REGEX)) {
            throw new IllegalArgumentException("Invalid Phone Number (e.g. 0771234567).");
        }
        if (!ValidationUtil.isBlank(c.getEmail()) && !c.getEmail().trim().matches(ValidationUtil.EMAIL_REGEX)) {
            throw new IllegalArgumentException("Invalid Email Address.");
        }
        c.setEmail(ValidationUtil.isBlank(c.getEmail()) ? null : c.getEmail().trim());
        c.setAddress(ValidationUtil.isBlank(c.getAddress()) ? null : c.getAddress().trim());
        c.setLicenceNo(ValidationUtil.isBlank(c.getLicenceNo()) ? null : c.getLicenceNo().trim().toUpperCase());
    }
}
