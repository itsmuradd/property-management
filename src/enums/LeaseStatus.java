package enums;

public enum LeaseStatus {
    ACTIVE,
    EXPIRED,
    TERMINATED;

    @Override
    public String toString() {
        switch (this) {
            case ACTIVE: return "Active";
            case EXPIRED: return "Expired";
            case TERMINATED: return "Terminated";
            default: return super.toString();
        }
    }
}
