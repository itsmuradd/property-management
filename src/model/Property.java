package model;

import enums.PropertyStatus;
import enums.PropertyType;

public class Property {
    private int propertyId;
    private String propertyName;
    private String address;
    private PropertyType propertyType;
    private double monthlyRent;
    private PropertyStatus status;
    private String ownerName;

    public Property() {}

    public Property(int propertyId, String propertyName, String address, PropertyType propertyType, double monthlyRent, PropertyStatus status, String ownerName) {
        this.propertyId = propertyId;
        this.propertyName = propertyName;
        this.address = address;
        this.propertyType = propertyType;
        this.monthlyRent = monthlyRent;
        this.status = status;
        this.ownerName = ownerName;
    }

    public Property(String propertyName, String address, PropertyType propertyType, double monthlyRent, PropertyStatus status, String ownerName) {
        this.propertyName = propertyName;
        this.address = address;
        this.propertyType = propertyType;
        this.monthlyRent = monthlyRent;
        this.status = status;
        this.ownerName = ownerName;
    }

    public int getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(int propertyId) {
        this.propertyId = propertyId;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(PropertyType propertyType) {
        this.propertyType = propertyType;
    }

    public double getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(double monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public PropertyStatus getStatus() {
        return status;
    }

    public void setStatus(PropertyStatus status) {
        this.status = status;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    @Override
    public String toString() {
        return propertyName + " (ID: " + propertyId + ")";
    }
}
