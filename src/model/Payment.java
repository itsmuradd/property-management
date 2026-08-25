package model;

import java.time.LocalDate;
import enums.PaymentMethod;
import enums.PaymentStatus;

public class Payment {
    private int paymentId;
    private int leaseId;
    private String leaseInfo;
    private double amount;
    private LocalDate paymentDate;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private String description;

    public Payment() {}

    public Payment(int paymentId, int leaseId, String leaseInfo, double amount,
                   LocalDate paymentDate, PaymentMethod paymentMethod, PaymentStatus status, String description) {
        this.paymentId = paymentId;
        this.leaseId = leaseId;
        this.leaseInfo = leaseInfo;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.description = description;
    }

    public Payment(int leaseId, double amount, LocalDate paymentDate,
                   PaymentMethod paymentMethod, PaymentStatus status, String description) {
        this.leaseId = leaseId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.description = description;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getLeaseId() {
        return leaseId;
    }

    public void setLeaseId(int leaseId) {
        this.leaseId = leaseId;
    }

    public String getLeaseInfo() {
        return leaseInfo;
    }

    public void setLeaseInfo(String leaseInfo) {
        this.leaseInfo = leaseInfo;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
