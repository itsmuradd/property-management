package enums;

public enum PropertyType {
    APARTMENT,
    HOUSE,
    OFFICE,
    SHOP;

    @Override
    public String toString() {
        switch (this) {
            case APARTMENT: return "Apartment";
            case HOUSE: return "House";
            case OFFICE: return "Office";
            case SHOP: return "Shop";
            default: return super.toString();
        }
    }
}
