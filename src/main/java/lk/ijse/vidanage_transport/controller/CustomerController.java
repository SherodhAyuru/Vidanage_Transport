package lk.ijse.vidanage_transport.controller;

import java.net.URL;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.ijse.vidanage_transport.model.Customer;
import lk.ijse.vidanage_transport.model.tables.CustomerTbl;
import lk.ijse.vidanage_transport.service.CustomerService;
import lk.ijse.vidanage_transport.util.AlertUtil;
import lk.ijse.vidanage_transport.util.SessionContext;

public class CustomerController implements Initializable {

    @FXML private Label lblTotalCustomers;
    @FXML private Label lblDate;
    @FXML private ComboBox<String> cmbSearchType;
    @FXML private TextField txtSearch;

    @FXML private TextField txtCustomerId;
    @FXML private TextField txtName;
    @FXML private TextField txtNic;
    @FXML private TextField txtPhone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtAddress;
    @FXML private TextField txtLicenceNo;
    @FXML private ComboBox<String> cmbStatus;

    @FXML private Button btnAdd;
    @FXML private Button btnUpdate;
    @FXML private Button btnDeactivate;

    @FXML private TableView<CustomerTbl> tblCustomers;
    @FXML private TableColumn<CustomerTbl, Integer> colId;
    @FXML private TableColumn<CustomerTbl, String> colName;
    @FXML private TableColumn<CustomerTbl, String> colNic;
    @FXML private TableColumn<CustomerTbl, String> colPhone;
    @FXML private TableColumn<CustomerTbl, String> colLicence;
    @FXML private TableColumn<CustomerTbl, String> colAddress;
    @FXML private TableColumn<CustomerTbl, String> colStatus;

    private final CustomerService customerService = new CustomerService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        colId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colNic.setCellValueFactory(new PropertyValueFactory<>("nicOrPassport"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colLicence.setCellValueFactory(new PropertyValueFactory<>("licenceNo"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cmbSearchType.setItems(FXCollections.observableArrayList("By Name", "By NIC / Passport", "By Phone", "By Customer ID"));
        cmbSearchType.getSelectionModel().selectFirst();

        cmbStatus.setItems(FXCollections.observableArrayList("ACTIVE", "INACTIVE"));
        cmbStatus.getSelectionModel().selectFirst();

        tblCustomers.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                populateForm(newV.getCustomerId());
            }
        });

        boolean isOwner = SessionContext.isOwner();
        btnDeactivate.setDisable(!isOwner);
        cmbStatus.setDisable(!isOwner);

        loadCustomers();
    }

    private void loadCustomers() {
        try {
            List<CustomerTbl> list = customerService.searchCustomers(cmbSearchType.getValue(), txtSearch.getText());
            tblCustomers.setItems(FXCollections.observableArrayList(list));
            lblTotalCustomers.setText(String.valueOf(list.size()));
        } catch (Exception e) {
            AlertUtil.warn("Search / Error", e.getMessage());
        }
    }

    private void populateForm(int customerId) {
        try {
            Customer c = customerService.getCustomerById(customerId);
            if (c == null) return;
            txtCustomerId.setText(String.valueOf(c.getCustomerId()));
            txtName.setText(c.getName());
            txtNic.setText(c.getNicOrPassport());
            txtPhone.setText(c.getPhone());
            txtEmail.setText(c.getEmail() == null ? "" : c.getEmail());
            txtAddress.setText(c.getAddress() == null ? "" : c.getAddress());
            txtLicenceNo.setText(c.getLicenceNo() == null ? "" : c.getLicenceNo());
            cmbStatus.setValue(c.getStatus());
        } catch (SQLException e) {
            AlertUtil.error("Error", e.getMessage());
        }
    }

    private Customer readForm() {
        Customer c = new Customer();
        c.setName(txtName.getText().trim());
        c.setNicOrPassport(txtNic.getText().trim());
        c.setPhone(txtPhone.getText().trim());
        c.setEmail(txtEmail.getText().trim());
        c.setAddress(txtAddress.getText().trim());
        c.setLicenceNo(txtLicenceNo.getText().trim());
        c.setStatus(cmbStatus.getValue());
        return c;
    }

    @FXML
    void clickAddCustomer(ActionEvent event) {
        try {
            customerService.saveCustomer(readForm());
            AlertUtil.info("Success", "Customer saved successfully!");
            clickClear(null);
            loadCustomers();
        } catch (SQLIntegrityConstraintViolationException e) {
            AlertUtil.warn("Duplicate", "A customer with this NIC/Passport already exists.");
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickUpdateCustomer(ActionEvent event) {
        if (txtCustomerId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a customer from the table first.");
            return;
        }
        try {
            Customer c = readForm();
            c.setCustomerId(Integer.parseInt(txtCustomerId.getText().trim()));
            customerService.updateCustomer(c);
            AlertUtil.info("Success", "Customer updated successfully!");
            clickClear(null);
            loadCustomers();
        } catch (SQLIntegrityConstraintViolationException e) {
            AlertUtil.warn("Duplicate", "This NIC/Passport belongs to another customer.");
        } catch (Exception e) {
            AlertUtil.warn("Validation / Error", e.getMessage());
        }
    }

    @FXML
    void clickDeactivateCustomer(ActionEvent event) {
        if (txtCustomerId.getText().trim().isEmpty()) {
            AlertUtil.warn("Selection Required", "Select a customer from the table first.");
            return;
        }
        if (AlertUtil.confirm("Confirm Deactivate", "Mark this customer as INACTIVE? Past bookings remain intact.")) {
            try {
                customerService.deactivateCustomer(Integer.parseInt(txtCustomerId.getText().trim()));
                AlertUtil.info("Deactivated", "Customer marked as INACTIVE.");
                clickClear(null);
                loadCustomers();
            } catch (Exception e) {
                AlertUtil.error("Error", e.getMessage());
            }
        }
    }

    @FXML
    void clickSearchCustomer(ActionEvent event) {
        loadCustomers();
    }

    @FXML
    void clickClear(ActionEvent event) {
        txtCustomerId.clear();
        txtName.clear();
        txtNic.clear();
        txtPhone.clear();
        txtEmail.clear();
        txtAddress.clear();
        txtLicenceNo.clear();
        cmbStatus.getSelectionModel().selectFirst();
        tblCustomers.getSelectionModel().clearSelection();
    }
}
