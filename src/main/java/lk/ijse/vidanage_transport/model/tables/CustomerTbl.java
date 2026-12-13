package lk.ijse.vidanage_transport.model.tables;

public class CustomerTbl {
    private int customerId;
    private String name;
    private String nicOrPassport;
    private String phone;
    private String licenceNo;
    private String address;
    private String status;

    public CustomerTbl(int customerId, String name, String nicOrPassport, String phone,
                       String licenceNo, String address, String status) {
        this.customerId = customerId;
        this.name = name;
        this.nicOrPassport = nicOrPassport;
        this.phone = phone;
        this.licenceNo = licenceNo;
        this.address = address;
        this.status = status;
    }

    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getNicOrPassport() { return nicOrPassport; }
    public String getPhone() { return phone; }
    public String getLicenceNo() { return licenceNo; }
    public String getAddress() { return address; }
    public String getStatus() { return status; }
}
