package ui;

import javax.swing.*;
import java.awt.*;

public class RoundedTextField extends JTextField {

    private final int radius;
    private String placeholder = "";
    private boolean searchIcon = false;

    public RoundedTextField(int columns) {
        this(columns, 16);
    }

    public RoundedTextField(int columns, int radius) {
        super(columns);

        this.radius = radius;

        setOpaque(false);
        setBackground(Theme.CARD);
        setForeground(Theme.TEXT);
        setFont(Theme.font(14));
        setCaretColor(Theme.PRIMARY);

        updatePadding();
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        repaint();
    }

    public void setSearchIcon(boolean searchIcon) {
        this.searchIcon = searchIcon;

        updatePadding();
        revalidate();
        repaint();
    }

    // 검색 아이콘 표시 여부에 따라 왼쪽 여백 조절
    private void updatePadding() {
        int left = searchIcon ? 38 : 12;

        setBorder(
                BorderFactory.createEmptyBorder(10, left, 10, 12));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        g2.setColor(getBackground());
        g2.fillRoundRect(
                0, 0, width - 1, height - 1, radius, radius);

        g2.setColor(
                hasFocus() ? Theme.SELECTED_BORDER : Theme.BORDER);

        g2.drawRoundRect(
                0, 0, width - 1, height - 1, radius, radius);

        g2.dispose();

        // 직접 그린 배경 위에 입력 문자열 표시
        super.paintComponent(g);

        Graphics2D decoration = (Graphics2D) g.create();

        decoration.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if (searchIcon) {
            decoration.setColor(Theme.MUTED);

            decoration.setStroke(new BasicStroke(
                    1.6f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            int y = height / 2 - 8;

            decoration.drawOval(13, y, 12, 12);
            decoration.drawLine(23, y + 10, 29, y + 16);
        }

        // 입력값이 없을 때 안내 문구 표시
        if (getText().isEmpty()) {
            decoration.setFont(getFont());
            decoration.setColor(new Color(150, 156, 173));

            FontMetrics fm = decoration.getFontMetrics();

            int y = (height - fm.getHeight()) / 2 + fm.getAscent();

            // 커서와 안내 문구가 겹치지 않도록 여백 추가
            int x = getInsets().left + 5;

            decoration.drawString(placeholder, x, y);
        }

        decoration.dispose();
    }
}
