package ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;

public class RoundedComboBox<T> extends JComboBox<T> {

    private final int radius = 16;

    public RoundedComboBox(T[] items) {
        super(items);

        // 기본 Swing 디자인을 재정의
        setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();

                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

                        g2.setColor(Theme.MUTED);
                        g2.setStroke(new BasicStroke(
                                1.5f,
                                BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND));

                        int x = getWidth() / 2;
                        int y = getHeight() / 2;

                        g2.drawLine(x - 4, y - 2, x, y + 2);
                        g2.drawLine(x, y + 2, x + 4, y - 2);

                        g2.dispose();
                    }
                };

                button.setOpaque(false);
                button.setContentAreaFilled(false);
                button.setBorderPainted(false);
                button.setFocusPainted(false);
                button.setFocusable(false);

                return button;
            }

            @Override
            public void paintCurrentValueBackground(
                    Graphics g, Rectangle bounds, boolean hasFocus) {
                // 기본 사각형 배경을 그리지 않음
            }

            @Override
            public void paintCurrentValue(
                    Graphics g, Rectangle bounds, boolean hasFocus) {
                super.paintCurrentValue(g, bounds, false);
            }
        });

        setOpaque(false);
        setBackground(Theme.CARD);
        setForeground(Theme.TEXT);
        setFont(Theme.font(13));

        setBorder(
                BorderFactory.createEmptyBorder(0, 10, 0, 4));
        setPreferredSize(new Dimension(200, 36));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // 선택된 값과 드롭다운 목록의 디자인 구분
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                setFont(Theme.font(13));

                if (index == -1) {
                    setOpaque(false);
                    setForeground(Theme.TEXT);
                    setBorder(
                            BorderFactory.createEmptyBorder(0, 0, 0, 0));

                } else {
                    setOpaque(true);
                    setBackground(
                            isSelected ? Theme.SELECTED : Theme.WHITE);
                    setForeground(
                            isSelected ? Theme.PRIMARY : Theme.TEXT);
                    setBorder(
                            BorderFactory.createEmptyBorder(6, 10, 6, 10));
                }

                return this;
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(getBackground());
        g2.fillRoundRect(
                0, 0, getWidth() - 1, getHeight() - 1,
                radius, radius);

        g2.setColor(
                hasFocus() ? Theme.SELECTED_BORDER : Theme.BORDER);

        g2.drawRoundRect(
                0, 0, getWidth() - 1, getHeight() - 1,
                radius, radius);

        g2.dispose();

        super.paintComponent(g);
    }
}
