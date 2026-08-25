package enums;

public enum PropertyStatus {
    AVAILABLE,
    RENTED,
    MAINTENANCE;

    @Override
    public String toString() {
        switch (this) {
            case AVAILABLE: return "Available";
            case RENTED: return "Rented";
            case MAINTENANCE: return "Maintenance";
            default: return super.toString();
        }
    }
}
