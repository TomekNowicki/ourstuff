package pollub.labs.ourstuff.domain;

public enum ItemStatus {

    AVAILABLE,
    SUSPENDED,
    BOOKED,
    RENTED,
    RETIRED;

    public static ItemStatus [] getUserEditableValues() {
        return new ItemStatus[] { 
            AVAILABLE, SUSPENDED, RETIRED };
    }

    public static ItemStatus [] getDefaultFilterValues() {
        return new ItemStatus[] { 
            AVAILABLE, SUSPENDED, BOOKED, RENTED };
    }

    public boolean isStatusEditable() {
        return this == AVAILABLE || this == SUSPENDED;
    }

    public boolean isStatusUserCanSet() {
        return this == AVAILABLE || this == SUSPENDED
            || this == RETIRED;
    }

    public static ItemStatus [] getActiveItemStatuses() {
        return new ItemStatus[] {AVAILABLE, BOOKED, RENTED};
    }
}