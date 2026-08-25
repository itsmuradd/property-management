package enums;

public enum PaymentStatus {
    PAID,
    PENDING;

    @Override
    public String toString() {
        switch (this) {
            case PAID: return "Paid";
            case PENDING: return "Pending";
            default: return super.toString();
        }
    }
}
