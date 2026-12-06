package ui;

import manager.ScheduleManager;
import model.Category;
import model.Schedule;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public class CalendarPanel extends JPanel {

    private final ScheduleManager manager;
    private final ScheduleFilter filter;
    private final Consumer<LocalDate> onDateSelected;

    private YearMonth currentMonth = YearMonth.now();
    private LocalDate selectedDate = LocalDate.now();

    private JLabel monthLabel;
    private JLabel monthCountLabel;
    private JPanel calendarGrid;

    private final EnumMap<Category, RoundedButton> categoryButtons =
            new EnumMap<>(Category.class);

    public CalendarPanel(ScheduleManager manager,
                         ScheduleFilter filter,
                         Consumer<LocalDate> onDateSelected) {

        this.manager = manager;
        this.filter = filter;
        this.onDateSelected = onDateSelected;

        setLayout(new BorderLayout());
        setOpaque(false);

        createUI();
        refreshCalendar();
    }

    // 달력 화면 구성
    private void createUI() {
        RoundedPanel container = new RoundedPanel(
                24, Theme.WHITE, Theme.BORDER);

        container.setLayout(new BorderLayout(0, 0));
        container.setBorder(
                BorderFactory.createEmptyBorder(1, 1, 8, 1));

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.setBorder(
                BorderFactory.createEmptyBorder(12, 17, 10, 17));

        header.add(createNavigationPanel(), BorderLayout.NORTH);
        header.add(createFilterPanel(), BorderLayout.CENTER);

        container.add(header, BorderLayout.NORTH);

        calendarGrid = new CalendarGrid();
        calendarGrid.setOpaque(true);
        calendarGrid.setBackground(Theme.BORDER);

        JScrollPane scrollPane = new JScrollPane(calendarGrid);
        scrollPane.setBorder(null);
        scrollPane.setViewportBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getViewport().setBackground(Theme.WHITE);

        // 스크롤 시에도 요일과 날짜 칸의 열 위치를 일치시킴
        scrollPane.setColumnHeaderView(createWeekdayPanel());

        container.add(scrollPane, BorderLayout.CENTER);
        add(container, BorderLayout.CENTER);
    }

    // 월 이동 및 오늘 버튼
    private JPanel createNavigationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        RoundedButton previousButton = createNavigationButton("‹");
        RoundedButton nextButton = createNavigationButton("›");
        RoundedButton todayButton = createNavigationButton("오늘");

        previousButton.setFont(Theme.bold(19));
        nextButton.setFont(Theme.bold(19));

        previousButton.setPreferredSize(new Dimension(40, 40));
        nextButton.setPreferredSize(new Dimension(40, 40));
        todayButton.setPreferredSize(new Dimension(58, 40));

        previousButton.setToolTipText("이전 달");
        nextButton.setToolTipText("다음 달");

        monthLabel = new JLabel();
        monthLabel.setFont(Theme.bold(23));
        monthLabel.setForeground(Theme.TEXT);

        left.add(previousButton);
        left.add(monthLabel);
        left.add(nextButton);

        panel.add(left, BorderLayout.WEST);
        panel.add(todayButton, BorderLayout.EAST);

        previousButton.addActionListener(e -> moveMonth(-1));
        nextButton.addActionListener(e -> moveMonth(1));
        todayButton.addActionListener(e -> selectDate(LocalDate.now()));

        return panel;
    }

    private RoundedButton createNavigationButton(String text) {
        RoundedButton button = new RoundedButton(
                text, Theme.WHITE, Theme.TEXT, Theme.BORDER, 14);

        button.setHoverColor(Theme.HOVER);
        button.setBorder(
                BorderFactory.createEmptyBorder(7, 10, 7, 10));

        return button;
    }

    // 카테고리 필터 및 월별 일정 개수 표시
    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);

        JPanel filters = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 0));
        filters.setOpaque(false);

        for (Category category : Category.values()) {
            RoundedButton button = new RoundedButton(
                    category.getLabel(),
                    category.getBackgroundColor(),
                    category.getTextColor(),
                    null, 16);

            button.setFont(Theme.bold(12));
            button.setBorder(
                    BorderFactory.createEmptyBorder(9, 12, 9, 12));

            categoryButtons.put(category, button);
            updateCategoryButton(category);

            button.addActionListener(e -> {
                boolean visible = !filter.isCategoryVisible(category);

                filter.setCategoryVisible(category, visible);
                updateCategoryButton(category);
                refreshCalendar();
                onDateSelected.accept(selectedDate);
            });

            filters.add(button);
        }

        panel.add(filters, BorderLayout.CENTER);

        monthCountLabel = new JLabel();
        monthCountLabel.setForeground(Theme.MUTED);
        monthCountLabel.setFont(Theme.font(12));

        panel.add(monthCountLabel, BorderLayout.EAST);

        return panel;
    }

    // 필터 선택 여부에 따라 버튼 색상 변경
    private void updateCategoryButton(Category category) {
        RoundedButton button = categoryButtons.get(category);
        boolean selected = filter.isCategoryVisible(category);

        if (selected) {
            button.setButtonColor(category.getBackgroundColor());
            button.setForeground(category.getTextColor());
            button.setButtonBorderColor(null);

            button.setHoverColor(
                    Theme.mix(category.getBackgroundColor(),
                            Color.BLACK, 0.94));

        } else {
            button.setButtonColor(Theme.WHITE);
            button.setForeground(Theme.MUTED);
            button.setButtonBorderColor(Theme.BORDER);
            button.setHoverColor(Theme.HOVER);
        }

        button.setToolTipText(
                category.getLabel()
                        + (selected ? " 숨기기" : " 표시하기"));
    }

    public void resetCategoryChecks() {
        for (Category category : Category.values()) {
            updateCategoryButton(category);
        }
    }

    private JPanel createWeekdayPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 7, 1, 0));

        panel.setBackground(Theme.BORDER);
        panel.setBorder(
                BorderFactory.createMatteBorder(
                        1, 0, 1, 0, Theme.BORDER));

        String[] weekdays = {
                "일", "월", "화", "수", "목", "금", "토"
        };

        for (int i = 0; i < weekdays.length; i++) {
            JLabel label = new JLabel(
                    weekdays[i], SwingConstants.CENTER);

            label.setFont(Theme.bold(13));
            label.setOpaque(true);
            label.setBackground(Theme.CARD);
            label.setPreferredSize(new Dimension(50, 36));

            if (i == 0) {
                label.setForeground(Theme.SUNDAY);
            } else if (i == 6) {
                label.setForeground(Theme.SATURDAY);
            } else {
                label.setForeground(Theme.MUTED);
            }

            panel.add(label);
        }

        return panel;
    }

    private void moveMonth(int amount) {
        YearMonth nextMonth = currentMonth.plusMonths(amount);
        selectDate(nextMonth.atDay(1));
    }

    public void selectDate(LocalDate date) {
        selectedDate = date;
        currentMonth = YearMonth.from(date);

        refreshCalendar();
        onDateSelected.accept(date);
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    // 현재 선택된 월을 기준으로 달력 갱신
    public void refreshCalendar() {
        calendarGrid.removeAll();

        monthLabel.setText(
                currentMonth.getYear() + "년 "
                        + currentMonth.getMonthValue() + "월");

        LocalDate firstDay = currentMonth.atDay(1);

        // 일요일을 0으로 변환하여 첫 날짜의 위치 계산
        int startPosition = firstDay.getDayOfWeek().getValue() % 7;
        int totalDays = currentMonth.lengthOfMonth();

        // 해당 월을 표시하는 데 필요한 주차 계산
        int weeks = (startPosition + totalDays + 6) / 7;

        calendarGrid.setLayout(new GridLayout(weeks, 7, 1, 1));

        LocalDate gridStart = firstDay.minusDays(startPosition);

        for (int i = 0; i < weeks * 7; i++) {
            LocalDate date = gridStart.plusDays(i);
            boolean current = YearMonth.from(date).equals(currentMonth);

            calendarGrid.add(createDayCell(date, current));
        }

        // 전체 일정과 필터 조건에 맞는 일정 개수 계산
        int totalCount = 0;
        int visibleCount = 0;

        for (Schedule schedule : manager.getSchedulesByMonth(currentMonth)) {
            totalCount++;

            if (filter.matches(schedule)) {
                visibleCount++;
            }
        }

        if (filter.isActive()) {
            monthCountLabel.setText(
                    visibleCount + " / " + totalCount + "개 표시");
        } else {
            monthCountLabel.setText("이번 달 " + totalCount + "개");
        }

        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    // 날짜별 달력 칸 생성
    private JPanel createDayCell(LocalDate date, boolean current) {
        JPanel cell = new JPanel(new BorderLayout(0, 3));

        cell.setPreferredSize(new Dimension(90, 86));
        cell.setBackground(current ? Theme.WHITE : Theme.CARD);
        cell.setBorder(
                BorderFactory.createEmptyBorder(4, 6, 4, 6));

        // 선택된 날짜 강조
        if (current && date.equals(selectedDate)) {
            cell.setBackground(Theme.SELECTED);

            cell.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    Theme.SELECTED_BORDER, 2),
                            BorderFactory.createEmptyBorder(2, 4, 2, 4)));
        }

        JPanel dayHeader = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 3, 0));
        dayHeader.setOpaque(false);

        JLabel dayLabel;

        if (current && date.equals(LocalDate.now())) {
            dayLabel = new RoundedLabel(
                    String.valueOf(date.getDayOfMonth()), 24);

            dayLabel.setBackground(Theme.PRIMARY);
            dayLabel.setForeground(Theme.WHITE);
            dayLabel.setHorizontalAlignment(SwingConstants.CENTER);
            dayLabel.setPreferredSize(new Dimension(24, 24));

            dayHeader.add(dayLabel);

            JLabel todayLabel = new JLabel("오늘");
            todayLabel.setFont(Theme.bold(10));
            todayLabel.setForeground(Theme.PRIMARY);

            dayHeader.add(todayLabel);

        } else {
            dayLabel = new JLabel(String.valueOf(date.getDayOfMonth()));

            dayLabel.setHorizontalAlignment(SwingConstants.CENTER);
            dayLabel.setPreferredSize(new Dimension(24, 24));

            if (!current) {
                dayLabel.setForeground(new Color(155, 161, 176));
            } else if (date.getDayOfWeek().getValue() == 7) {
                dayLabel.setForeground(Theme.SUNDAY);
            } else if (date.getDayOfWeek().getValue() == 6) {
                dayLabel.setForeground(Theme.SATURDAY);
            } else {
                dayLabel.setForeground(Theme.TEXT);
            }

            dayHeader.add(dayLabel);
        }

        dayLabel.setFont(Theme.bold(13));
        cell.add(dayHeader, BorderLayout.NORTH);

        // 현재 월에 해당하는 날짜만 일정 표시 및 선택 가능
        if (current) {
            cell.add(createChipPanel(date), BorderLayout.CENTER);
            addDateClickListener(cell, date);
        }

        return cell;
    }

    // 날짜별 일정 칩 표시
    private JPanel createChipPanel(LocalDate date) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        ArrayList<Schedule> dailySchedules =
                filter.getVisibleSchedules(manager, date);

        int visibleCount = Math.min(dailySchedules.size(), 2);

        for (int i = 0; i < visibleCount; i++) {
            JLabel chip = createScheduleChip(dailySchedules.get(i));

            panel.add(chip);
            panel.add(Box.createVerticalStrut(2));
        }

        // 일정은 최대 2개까지 표시하고 나머지는 개수로 표시
        if (dailySchedules.size() > 2) {
            JLabel moreLabel = new JLabel(
                    "+" + (dailySchedules.size() - 2) + "개");

            moreLabel.setFont(Theme.font(10));
            moreLabel.setForeground(Theme.MUTED);
            moreLabel.setBorder(
                    BorderFactory.createEmptyBorder(0, 4, 0, 0));
            moreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            panel.add(moreLabel);
        }

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JLabel createScheduleChip(Schedule schedule) {
        Category category = schedule.getCategory();

        RoundedLabel chip = new RoundedLabel("", 8);
        chip.putClientProperty("html.disable", true);
        chip.setText(schedule.getTitle());

        chip.setFont(Theme.bold(11));
        chip.setBackground(category.getBackgroundColor());
        chip.setForeground(category.getTextColor());

        chip.setBorder(
                BorderFactory.createEmptyBorder(2, 5, 2, 5));

        chip.setPreferredSize(new Dimension(80, 19));
        chip.setMinimumSize(new Dimension(0, 19));
        chip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 19));
        chip.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 완료된 일정은 회색 및 취소선으로 표시
        if (schedule.isCompleted()) {
            chip.setBackground(Theme.COMPLETED_BG);
            chip.setForeground(Theme.COMPLETED_TEXT);

            chip.setFont(chip.getFont().deriveFont(
                    Map.of(TextAttribute.STRIKETHROUGH,
                            TextAttribute.STRIKETHROUGH_ON)));
        }

        UrgencyStyle.applyChip(chip, schedule);

        return chip;
    }

    // 날짜 칸 내부의 모든 컴포넌트에서 날짜 선택이 가능하도록 설정
    private void addDateClickListener(Component component, LocalDate date) {
        component.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    selectDate(date);
                }
            }
        });

        if (component instanceof Container) {
            Container container = (Container) component;

            for (Component child : container.getComponents()) {
                addDateClickListener(child, date);
            }
        }
    }

    // 날짜 및 일정 칩에 사용하는 둥근 라벨
    private static class RoundedLabel extends JLabel {

        private final int radius;

        public RoundedLabel(String text, int radius) {
            super(text);
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(), radius, radius);

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // 달력 격자 크기 및 스크롤 관리
    private static class CalendarGrid extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle visibleRect, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle visibleRect, int orientation, int direction) {
            return Math.max(20, visibleRect.height - 20);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport
                    && getParent().getHeight() >= getPreferredSize().height;
        }
    }
}
