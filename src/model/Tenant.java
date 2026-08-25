package model;

public class Tenant {
    private int tenantId;
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private String identificationNumber;

    public Tenant() {}

    public Tenant(int tenantId, String fullName, String phone, String email, String address, String identificationNumber) {
        this.tenantId = tenantId;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.identificationNumber = identificationNumber;
    }

    public Tenant(String fullName, String phone, String email, String address, String identificationNumber) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.identificationNumber = identificationNumber;
    }

    public int getTenantId() {
        return tenantId;
    }

    public void setTenantId(int tenantId) {
        this.tenantId = tenantId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getIdentificationNumber() {
        return identificationNumber;
    }

    public void setIdentificationNumber(String identificationNumber) {
        this.identificationNumber = identificationNumber;
    }

    @Override
    public String toString() {
        return fullName + " (ID: " + tenantId + ")";
    }
}
