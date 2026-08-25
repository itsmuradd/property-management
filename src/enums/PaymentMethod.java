package enums;

public enum PaymentMethod {
    CASH,
    BANK_TRANSFER,
    MOBILE_BANKING;

    @Override
    public String toString() {
        switch (this) {
            case CASH: return "Cash";
            case BANK_TRANSFER: return "Bank Transfer";
            case MOBILE_BANKING: return "Mobile Banking";
            default: return super.toString();
        }
    }
}
