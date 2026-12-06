package ui;

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {

    private final int radius;
    private final Color borderColor;

    public RoundedPanel(int radius) {
        this(radius, Theme.WHITE, Theme.BORDER);
    }

    public RoundedPanel(int radius, Color background, Color borderColor) {
        this.radius = radius;
        this.borderColor = borderColor;

        setBackground(background);

        // 기본 사각형 배경 제거
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        g2.setColor(getBackground());
        g2.fillRoundRect(
                0, 0, width - 1, height - 1, radius, radius);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(
                    0, 0, width - 1, height - 1, radius, radius);
        }

        g2.dispose();
    }
}
