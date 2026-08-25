package model;

import java.time.LocalDate;
import enums.LeaseStatus;

public class Lease {
    private int leaseId;
    private int propertyId;
    private int tenantId;
    private String propertyName;
    private String tenantName;
    private LocalDate startDate;
    private LocalDate endDate;
    private double monthlyRent;
    private double securityDeposit;
    private LeaseStatus status;

    public Lease() {}

    public Lease(int leaseId, int propertyId, int tenantId, String propertyName, String tenantName,
                 LocalDate startDate, LocalDate endDate, double monthlyRent, double securityDeposit, LeaseStatus status) {
        this.leaseId = leaseId;
        this.propertyId = propertyId;
        this.tenantId = tenantId;
        this.propertyName = propertyName;
        this.tenantName = tenantName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlyRent = monthlyRent;
        this.securityDeposit = securityDeposit;
        this.status = status;
    }

    public Lease(int propertyId, int tenantId, LocalDate startDate, LocalDate endDate,
                 double monthlyRent, double securityDeposit, LeaseStatus status) {
        this.propertyId = propertyId;
        this.tenantId = tenantId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlyRent = monthlyRent;
        this.securityDeposit = securityDeposit;
        this.status = status;
    }

    public int getLeaseId() {
        return leaseId;
    }

    public void setLeaseId(int leaseId) {
        this.leaseId = leaseId;
    }

    public int getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(int propertyId) {
        this.propertyId = propertyId;
    }

    public int getTenantId() {
        return tenantId;
    }

    public void setTenantId(int tenantId) {
        this.tenantId = tenantId;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public double getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(double monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public double getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(double securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public LeaseStatus getStatus() {
        return status;
    }

    public void setStatus(LeaseStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Lease #" + leaseId + " - " + (propertyName != null ? propertyName : "Prop " + propertyId)
                + " (" + (tenantName != null ? tenantName : "Tenant " + tenantId) + ")";
    }
}
