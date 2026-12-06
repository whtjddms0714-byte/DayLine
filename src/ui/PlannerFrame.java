package ui;

import manager.ScheduleManager;
import model.Category;
import model.Schedule;
import storage.FileManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

public class PlannerFrame extends JFrame {

    private final ScheduleManager manager;
    private final FileManager fileManager;
    private final ScheduleFilter filter = new ScheduleFilter();

    private CalendarPanel calendarPanel;
    private RoundedTextField searchField;
    private JLabel selectedDateLabel;
    private JLabel countLabel;
    private JPanel dailyListPanel;
    private ProgressTrack progressTrack;

    public PlannerFrame(ScheduleManager manager, FileManager fileManager) {
        this.manager = manager;
        this.fileManager = fileManager;

        setTitle("DayLine");
        setSize(1200, 800);
        setMinimumSize(new Dimension(1050, 720));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createUI();
        showDailySchedules(calendarPanel.getSelectedDate());
        setVisible(true);

        UrgencyStyle.startAutoRefresh(this, manager, this::refreshAll);
    }

    // 전체 화면 구성
    private void createUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setBackground(Theme.BACKGROUND);
        main.setBorder(
                BorderFactory.createEmptyBorder(16, 22, 12, 22));

        main.add(createPageTitle(), BorderLayout.NORTH);

        calendarPanel = new CalendarPanel(
                manager, filter, this::showDailySchedules);

        JPanel dailyPanel = createDailyPanel();

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                calendarPanel, dailyPanel);

        splitPane.setResizeWeight(0.73);
        splitPane.setContinuousLayout(true);
        splitPane.setBackground(Theme.BACKGROUND);

        // 달력과 상세 패널 사이의 구분 영역을 배경색으로 처리
        splitPane.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g) {
                        g.setColor(Theme.BACKGROUND);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });

        splitPane.setDividerSize(16);
        splitPane.setDividerLocation(810);

        // 기본 UI 적용 후 불필요한 테두리 제거
        splitPane.setBorder(BorderFactory.createEmptyBorder());

        BasicSplitPaneUI splitUI = (BasicSplitPaneUI) splitPane.getUI();
        splitUI.getDivider().setBorder(
                BorderFactory.createEmptyBorder());

        main.add(splitPane, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);

        // 검색어가 변경될 때마다 화면 갱신
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateSearch();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateSearch();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateSearch();
            }
        });
    }

    // 상단 로고 및 검색 영역
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(Theme.WHITE);

        header.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, Theme.BORDER),
                        BorderFactory.createEmptyBorder(
                                10, 22, 10, 22)));

        JPanel logoPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoPanel.setOpaque(false);

        CalendarLogo logo = new CalendarLogo();

        JLabel logoText = new JLabel("DayLine.");
        logoText.setFont(Theme.bold(23));
        logoText.setForeground(Theme.TEXT);

        logoPanel.add(logo);
        logoPanel.add(logoText);
        header.add(logoPanel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        searchField = new RoundedTextField(16);
        searchField.setSearchIcon(true);
        searchField.setPlaceholder("일정 검색");
        searchField.setPreferredSize(new Dimension(210, 40));
        searchField.setToolTipText("현재 달의 일정 제목 또는 메모 검색");

        RoundedButton resetButton = new RoundedButton(
                "초기화", Theme.WHITE, Theme.TEXT,
                Theme.BORDER, 14);

        resetButton.setPreferredSize(new Dimension(82, 40));
        resetButton.setBorder(
                BorderFactory.createEmptyBorder(8, 10, 8, 10));
        resetButton.setHoverColor(Theme.HOVER);
        resetButton.addActionListener(e -> resetFilters());

        searchPanel.add(searchField);
        searchPanel.add(resetButton);

        header.add(searchPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createPageTitle() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(
                new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel title = new JLabel("나의 캘린더");
        title.setFont(Theme.bold(32));
        title.setForeground(Theme.TEXT);

        JLabel description = new JLabel(
                "날짜를 선택해 하루의 일정을 확인하세요.");
        description.setFont(Theme.font(13));
        description.setForeground(Theme.MUTED);

        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(description);

        panel.add(textPanel, BorderLayout.WEST);

        RoundedButton addButton = new RoundedButton("+ 새 일정");
        addButton.setPreferredSize(new Dimension(100, 42));
        addButton.addActionListener(e -> addSchedule());

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 8));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);

        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private void updateSearch() {
        filter.setKeyword(searchField.getText());
        refreshAll();
    }

    private void resetFilters() {
        filter.reset();
        calendarPanel.resetCategoryChecks();
        searchField.setText("");
        refreshAll();
    }

    // 날짜별 상세 일정 패널
    private JPanel createDailyPanel() {
        RoundedPanel panel = new RoundedPanel(
                24, Theme.WHITE, Theme.BORDER);

        panel.setLayout(new BorderLayout(0, 15));
        panel.setPreferredSize(new Dimension(320, 500));
        panel.setMinimumSize(new Dimension(280, 350));
        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 18, 18, 18));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        JLabel sectionLabel = new JLabel("선택한 날짜");
        sectionLabel.setFont(Theme.bold(12));
        sectionLabel.setForeground(Theme.PRIMARY);
        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        selectedDateLabel = new JLabel();
        selectedDateLabel.setFont(Theme.bold(23));
        selectedDateLabel.setForeground(Theme.TEXT);
        selectedDateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        countLabel = new JLabel();
        countLabel.setFont(Theme.font(12));
        countLabel.setForeground(Theme.MUTED);
        countLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        progressTrack = new ProgressTrack();
        progressTrack.setAlignmentX(Component.LEFT_ALIGNMENT);

        heading.add(sectionLabel);
        heading.add(Box.createVerticalStrut(15));
        heading.add(selectedDateLabel);
        heading.add(Box.createVerticalStrut(5));
        heading.add(countLabel);
        heading.add(Box.createVerticalStrut(15));
        heading.add(progressTrack);

        panel.add(heading, BorderLayout.NORTH);

        dailyListPanel = new DailyListPanel();
        dailyListPanel.setLayout(
                new BoxLayout(dailyListPanel, BoxLayout.Y_AXIS));
        dailyListPanel.setBackground(Theme.WHITE);

        JScrollPane scrollPane = new JScrollPane(dailyListPanel);
        scrollPane.setBorder(null);
        scrollPane.setViewportBorder(null);
        scrollPane.getViewport().setBackground(Theme.WHITE);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(scrollPane, BorderLayout.CENTER);

        RoundedButton addButton = new RoundedButton("+ 일정 추가");
        addButton.setFont(Theme.bold(13));
        addButton.setPreferredSize(new Dimension(250, 42));
        addButton.addActionListener(e -> addSchedule());

        panel.add(addButton, BorderLayout.SOUTH);

        return panel;
    }

    // 선택한 날짜의 일정 목록 갱신
    private void showDailySchedules(LocalDate date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "M월 d일 EEEE", Locale.KOREAN);

        selectedDateLabel.setText(date.format(formatter));

        ArrayList<Schedule> schedules =
                filter.getVisibleSchedules(manager, date);

        int totalCount = manager.getDailyCount(date);
        int completedCount = 0;

        for (Schedule schedule : schedules) {
            if (schedule.isCompleted()) {
                completedCount++;
            }
        }

        if (filter.isActive()) {
            countLabel.setText(
                    schedules.size() + " / " + totalCount
                            + "개 표시 · " + completedCount + "개 완료");
        } else {
            countLabel.setText(
                    schedules.size() + "개 일정 · "
                            + completedCount + "개 완료");
        }

        // 완료율은 현재 필터 조건에 맞는 일정을 기준으로 계산
        progressTrack.setProgress(completedCount, schedules.size());

        dailyListPanel.removeAll();

        if (schedules.isEmpty()) {
            String message = totalCount == 0
                    ? "등록된 일정이 없습니다."
                    : "조건에 맞는 일정이 없습니다.";

            String guide = totalCount == 0
                    ? "아래 버튼을 눌러 일정을 추가하세요."
                    : "검색어 또는 카테고리를 변경하세요.";

            JLabel emptyLabel = new JLabel(message);
            emptyLabel.setFont(Theme.bold(13));
            emptyLabel.setForeground(Theme.MUTED);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel guideLabel = new JLabel(guide);
            guideLabel.setFont(Theme.font(11));
            guideLabel.setForeground(Theme.MUTED);
            guideLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            dailyListPanel.add(Box.createVerticalStrut(35));
            dailyListPanel.add(emptyLabel);
            dailyListPanel.add(Box.createVerticalStrut(8));
            dailyListPanel.add(guideLabel);
        }

        for (Schedule schedule : schedules) {
            dailyListPanel.add(createScheduleCard(schedule));
            dailyListPanel.add(Box.createVerticalStrut(10));
        }

        dailyListPanel.add(Box.createVerticalGlue());
        dailyListPanel.revalidate();
        dailyListPanel.repaint();
    }

    // 일정 정보 및 완료, 수정, 삭제 버튼을 포함한 카드
    private JPanel createScheduleCard(Schedule schedule) {
        RoundedPanel card = new RoundedPanel(
                22, Theme.CARD, Theme.BORDER);

        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(
                BorderFactory.createEmptyBorder(13, 13, 13, 13));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox completeBox = new JCheckBox();
        completeBox.setSelected(schedule.isCompleted());
        completeBox.setOpaque(false);

        completeBox.setToolTipText(
                schedule.isCompleted() ? "미완료로 변경" : "완료 처리");

        completeBox.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        completeBox.addActionListener(e ->
                changeCompleted(
                        schedule.getId(), completeBox.isSelected()));

        JPanel checkPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 4));
        checkPanel.setOpaque(false);
        checkPanel.add(completeBox);

        JPanel information = new JPanel();
        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS));
        information.setOpaque(false);

        information.add(createCategoryBadge(schedule));
        information.add(Box.createVerticalStrut(6));

        JLabel titleLabel = new JLabel();
        titleLabel.putClientProperty("html.disable", true);
        titleLabel.setText(shortenText(schedule.getTitle(), 20));
        titleLabel.setToolTipText("일정: " + schedule.getTitle());
        titleLabel.setFont(Theme.bold(15));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        information.add(titleLabel);
        information.add(Box.createVerticalStrut(6));

        JLabel timeLabel = new JLabel(schedule.getTimeText());
        timeLabel.setFont(Theme.font(12));
        timeLabel.setForeground(Theme.MUTED);
        timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        information.add(timeLabel);

        // 메모는 한 줄로 표시하고 전체 내용은 툴팁으로 확인
        if (!schedule.getMemo().isBlank()) {
            String memo = schedule.getMemo()
                    .replace("\n", " ")
                    .replace("\r", " ")
                    .replace("\t", " ");

            JLabel memoLabel = new JLabel();
            memoLabel.putClientProperty("html.disable", true);
            memoLabel.setText(shortenText(memo, 23));
            memoLabel.setToolTipText("메모: " + memo);
            memoLabel.setFont(Theme.font(11));
            memoLabel.setForeground(Theme.MUTED);
            memoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            information.add(Box.createVerticalStrut(5));
            information.add(memoLabel);
        }

        if (schedule.isCompleted()) {
            titleLabel.setForeground(Theme.COMPLETED_TEXT);
            titleLabel.setFont(titleLabel.getFont().deriveFont(
                    Map.of(TextAttribute.STRIKETHROUGH,
                            TextAttribute.STRIKETHROUGH_ON)));
        }

        UrgencyStyle.applyCard(information, schedule);

        JPanel mainPanel = new JPanel(new BorderLayout(8, 0));
        mainPanel.setOpaque(false);
        mainPanel.add(checkPanel, BorderLayout.WEST);
        mainPanel.add(information, BorderLayout.CENTER);

        card.add(mainPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttonPanel.setOpaque(false);

        RoundedButton editButton = new RoundedButton(
                "수정", Theme.WHITE, Theme.TEXT,
                Theme.BORDER, 14);

        editButton.setFont(Theme.bold(12));
        editButton.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 8, 12));
        editButton.setHoverColor(Theme.HOVER);

        RoundedButton deleteButton = new RoundedButton(
                "삭제", Theme.CARD, Theme.DELETE, null, 14);

        deleteButton.setFont(Theme.bold(12));
        deleteButton.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 8, 12));
        deleteButton.setHoverColor(Theme.URGENT_BG);

        editButton.addActionListener(e ->
                editSchedule(schedule.getId()));

        deleteButton.addActionListener(e ->
                deleteSchedule(schedule.getId()));

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        card.add(buttonPanel, BorderLayout.SOUTH);

        // 목록에서 카드의 높이가 불필요하게 늘어나는 것을 방지
        card.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, card.getPreferredSize().height));

        return card;
    }

    private JPanel createCategoryBadge(Schedule schedule) {
        Category category = schedule.getCategory();

        RoundedPanel badge = new RoundedPanel(
                20,
                schedule.isCompleted()
                        ? Theme.COMPLETED_BG
                        : category.getBackgroundColor(),
                null);

        badge.setLayout(new BorderLayout());
        badge.setBorder(
                BorderFactory.createEmptyBorder(4, 9, 4, 9));

        JLabel label = new JLabel(category.getLabel());
        label.setFont(Theme.bold(11));
        label.setForeground(
                schedule.isCompleted()
                        ? Theme.COMPLETED_TEXT
                        : category.getTextColor());

        badge.add(label, BorderLayout.CENTER);

        JPanel row = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(badge);

        return row;
    }

    // 일정 추가 및 반복 일정 등록
    private void addSchedule() {
        LocalDate selectedDate = calendarPanel.getSelectedDate();

        LocalDate savedDate = ScheduleDialog.showAddDialog(
                this, selectedDate,
                (title, dates, category, timeType,
                 startTime, endTime, memo) -> {

                    ArrayList<Schedule> addedSchedules = new ArrayList<>();

                    try {
                        for (LocalDate date : dates) {
                            Schedule added = manager.createSchedule(
                                    title, date, category, timeType,
                                    startTime, endTime, memo);

                            addedSchedules.add(added);
                        }

                        fileManager.save(manager);

                    } catch (IOException | RuntimeException e) {
                        // 저장 실패 시 이번에 추가한 일정 전체를 제거
                        for (Schedule added : addedSchedules) {
                            manager.removeSchedule(added.getId());
                        }

                        throw e;
                    }
                });

        if (savedDate != null) {
            resetFilters();
            calendarPanel.selectDate(savedDate);
        }
    }

    private void editSchedule(int id) {
        Schedule original = manager.findById(id);

        LocalDate savedDate = ScheduleDialog.showDialog(
                this, original.getDate(), original,
                (title, date, category, timeType,
                 startTime, endTime, memo) -> {

                    manager.updateSchedule(
                            id, title, date, category, timeType,
                            startTime, endTime, memo);

                    try {
                        fileManager.save(manager);

                    } catch (IOException e) {
                        // 저장 실패 시 수정 전 일정 복원
                        manager.removeSchedule(id);
                        manager.addSchedule(original);
                        throw e;
                    }
                });

        if (savedDate != null) {
            resetFilters();
            calendarPanel.selectDate(savedDate);
        }
    }

    private void deleteSchedule(int id) {
        Schedule original = manager.findById(id);

        int result = JOptionPane.showConfirmDialog(
                this,
                "'" + original.getTitle() + "' 일정을 삭제하시겠습니까?",
                "일정 삭제",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result != JOptionPane.YES_OPTION) {
            return;
        }

        manager.removeSchedule(id);

        try {
            fileManager.save(manager);

        } catch (IOException e) {
            manager.addSchedule(original);

            showError("일정 삭제 내용을 저장하지 못했습니다.\n"
                    + e.getMessage());
        }

        refreshAll();
    }

    private void changeCompleted(int id, boolean completed) {
        Schedule schedule = manager.findById(id);
        boolean oldState = schedule.isCompleted();

        manager.setCompleted(id, completed);

        try {
            fileManager.save(manager);

        } catch (IOException e) {
            manager.setCompleted(id, oldState);

            showError("완료 상태를 저장하지 못했습니다.\n"
                    + e.getMessage());
        }

        refreshAll();
    }

    public void refreshAll() {
        calendarPanel.refreshCalendar();
        showDailySchedules(calendarPanel.getSelectedDate());
    }

    // 유니코드 코드 포인트를 기준으로 긴 문자열 생략
    private String shortenText(String text, int maxLength) {
        int length = text.codePointCount(0, text.length());

        if (length > maxLength) {
            int end = text.offsetByCodePoints(0, maxLength);
            return text.substring(0, end) + "...";
        }

        return text;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "DayLine 오류",
                JOptionPane.ERROR_MESSAGE);
    }

    // Graphics2D를 이용한 달력 로고
    private static class CalendarLogo extends JComponent {

        public CalendarLogo() {
            setPreferredSize(new Dimension(42, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Theme.PRIMARY);
            g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 14, 14);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(
                    1.6f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            int x = getWidth() / 2 - 8;
            int y = getHeight() / 2 - 8;

            g2.drawRoundRect(x, y, 16, 16, 4, 4);
            g2.drawLine(x, y + 5, x + 16, y + 5);

            g2.drawLine(x + 4, y - 2, x + 4, y + 3);
            g2.drawLine(x + 12, y - 2, x + 12, y + 3);

            g2.fillRoundRect(x + 4, y + 8, 3, 2, 1, 1);
            g2.fillRoundRect(x + 10, y + 8, 3, 2, 1, 1);

            g2.dispose();
        }
    }

    // 일정 완료율 진행 막대
    private static class ProgressTrack extends JComponent {

        private double progress = 0;

        public ProgressTrack() {
            setPreferredSize(new Dimension(200, 6));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
            setMinimumSize(new Dimension(0, 6));
        }

        public void setProgress(int completed, int total) {
            progress = total == 0 ? 0 : (double) completed / total;

            setToolTipText(
                    "표시된 일정 완료율: "
                            + Math.round(progress * 100) + "%");

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            g2.setColor(new Color(233, 234, 247));
            g2.fillRoundRect(0, 0, width, height, height, height);

            int progressWidth = (int) Math.round(width * progress);

            if (progressWidth > 0) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(
                        0, 0, progressWidth, height, height, height);
            }

            g2.dispose();
        }
    }

    // 상세 일정 목록의 스크롤 및 가로 크기 관리
    private static class DailyListPanel extends JPanel implements Scrollable {

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle visibleRect, int orientation, int direction) {
            return Math.max(16, visibleRect.height - 16);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
