package ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;

public class RoundedButton extends JButton {

    private final int radius;
    private Color normalColor;
    private Color hoverColor;
    private Color pressedColor;
    private Color borderColor;

    public RoundedButton(String text) {
        this(text, Theme.PRIMARY, Theme.WHITE, null, 16);
    }

    public RoundedButton(String text, Color background,
                         Color foreground, Color borderColor,
                         int radius) {

        super(text);

        this.radius = radius;
        this.normalColor = background;
        this.borderColor = borderColor;
        this.hoverColor = Theme.mix(background, Color.BLACK, 0.92);
        this.pressedColor = Theme.mix(background, Color.BLACK, 0.82);

        // 운영체제에 따른 버튼 디자인 차이 방지
        setUI(new BasicButtonUI());

        setForeground(foreground);
        setBackground(background);
        setFont(Theme.bold(13));

        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);

        setBorder(
                BorderFactory.createEmptyBorder(10, 16, 10, 16));

        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setHoverColor(Color color) {
        this.hoverColor = color;
        repaint();
    }

    public void setButtonColor(Color color) {
        this.normalColor = color;
        this.hoverColor = Theme.mix(color, Color.BLACK, 0.92);
        this.pressedColor = Theme.mix(color, Color.BLACK, 0.82);

        setBackground(color);
        repaint();
    }

    public void setButtonBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        ButtonModel model = getModel();
        Color color;

        // 버튼 상태에 따라 배경색 변경
        if (!isEnabled()) {
            color = Theme.COMPLETED_BG;
        } else if (model.isPressed() && model.isArmed()) {
            color = pressedColor;
        } else if (model.isRollover()) {
            color = hoverColor;
        } else {
            color = normalColor;
        }

        int width = getWidth();
        int height = getHeight();

        g2.setColor(color);
        g2.fillRoundRect(
                0, 0, width - 1, height - 1, radius, radius);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(
                    0, 0, width - 1, height - 1, radius, radius);
        }

        // 키보드 사용 시 포커스 표시
        if (hasFocus() && isEnabled()) {
            g2.setColor(Theme.SELECTED_BORDER);
            g2.drawRoundRect(
                    2, 2, width - 5, height - 5, radius, radius);
        }

        g2.dispose();

        // 직접 그린 배경 위에 기존 JButton의 텍스트 표시
        super.paintComponent(g);
    }
}
