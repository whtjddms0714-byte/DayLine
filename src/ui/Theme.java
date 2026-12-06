package ui;

import java.awt.*;

public final class Theme {

    // 기본 테마 색상
    public static final Color PRIMARY = new Color(52, 53, 120);
    public static final Color BACKGROUND = new Color(243, 244, 249);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(32, 36, 56);
    public static final Color MUTED = new Color(102, 112, 133);
    public static final Color BORDER = new Color(223, 227, 238);
    public static final Color CARD = new Color(246, 247, 251);
    public static final Color SELECTED = new Color(237, 237, 251);
    public static final Color SELECTED_BORDER = new Color(119, 125, 202);

    // 요일 색상
    public static final Color SUNDAY = new Color(176, 75, 66);
    public static final Color SATURDAY = new Color(66, 101, 138);

    // 임박 일정 색상
    public static final Color URGENT_TEXT = new Color(183, 62, 70);
    public static final Color URGENT_BG = new Color(251, 229, 230);
    public static final Color SOON_TEXT = new Color(153, 96, 33);
    public static final Color SOON_BG = new Color(250, 236, 212);

    // 완료 일정 색상
    public static final Color COMPLETED_TEXT = new Color(133, 138, 149);
    public static final Color COMPLETED_BG = new Color(233, 235, 239);

    // 버튼 색상
    public static final Color HOVER = new Color(235, 237, 246);
    public static final Color DELETE = new Color(163, 66, 56);

    public static final String FONT_NAME = "SansSerif";

    public static Font font(int size) {
        return new Font(FONT_NAME, Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return new Font(FONT_NAME, Font.BOLD, size);
    }

    // 지정된 비율에 따라 두 색상 혼합
    public static Color mix(Color first, Color second, double ratio) {
        ratio = Math.max(0, Math.min(1, ratio));

        int red = (int) (first.getRed() * ratio
                + second.getRed() * (1 - ratio));

        int green = (int) (first.getGreen() * ratio
                + second.getGreen() * (1 - ratio));

        int blue = (int) (first.getBlue() * ratio
                + second.getBlue() * (1 - ratio));

        return new Color(red, green, blue);
    }

    private Theme() {
    }
}
