
package model;

public enum TimeType {

    POINT("시점"),
    RANGE("구간"),
    ALL_DAY("종일");

    private final String label;

    TimeType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
