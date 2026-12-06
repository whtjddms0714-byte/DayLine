package model;

import java.awt.Color;

public enum Category {

    DEADLINE("과제", TimeType.POINT,
            new Color(195, 120, 94),
            new Color(248, 232, 224),
            new Color(155, 83, 58)),

    EXAM("시험", TimeType.RANGE,
            new Color(152, 117, 187),
            new Color(237, 229, 246),
            new Color(120, 84, 154)),

    CLASS("수업", TimeType.RANGE,
            new Color(105, 148, 190),
            new Color(225, 235, 246),
            new Color(60, 107, 153)),

    PERSONAL("개인 일정", TimeType.ALL_DAY,
            new Color(119, 125, 180),
            new Color(233, 234, 247),
            new Color(69, 76, 135));

    private final String label;
    private final TimeType defaultTimeType;
    private final Color color;
    private final Color backgroundColor;
    private final Color textColor;

    Category(String label, TimeType defaultTimeType,
             Color color, Color backgroundColor, Color textColor) {

        this.label = label;
        this.defaultTimeType = defaultTimeType;
        this.color = color;
        this.backgroundColor = backgroundColor;
        this.textColor = textColor;
    }

    public String getLabel() {
        return label;
    }

    public TimeType getDefaultTimeType() {
        return defaultTimeType;
    }

    public Color getColor() {
        return color;
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public Color getTextColor() {
        return textColor;
    }

    @Override
    public String toString() {
        return label;
    }
}
