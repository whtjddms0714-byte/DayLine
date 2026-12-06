package ui;

import model.Category;
import model.RepeatRule;
import model.RepeatRule.Frequency;
import model.Schedule;
import model.TimeType;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Consumer;

public class ScheduleDialog {

    @FunctionalInterface
    public interface SaveHandler {
        void save(String title, LocalDate date,
                  Category category, TimeType timeType,
                  LocalTime startTime, LocalTime endTime,
                  String memo) throws IOException;
    }

    @FunctionalInterface
    public interface RepeatSaveHandler {
        void save(String title, ArrayList<LocalDate> dates,
                  Category category, TimeType timeType,
                  LocalTime startTime, LocalTime endTime,
                  String memo) throws IOException;
    }

    // 기존 일정 수정
    public static LocalDate showDialog(
            Component parent, LocalDate defaultDate,
            Schedule original, SaveHandler saveHandler) {

        return showForm(
                parent, defaultDate, original, false,
                (title, dates, category, timeType,
                 startTime, endTime, memo) ->
                        saveHandler.save(
                                title, dates.get(0), category,
                                timeType, startTime, endTime, memo));
    }

    // 새로운 일정 등록
    public static LocalDate showAddDialog(
            Component parent, LocalDate defaultDate,
            RepeatSaveHandler saveHandler) {

        return showForm(
                parent, defaultDate, null, true, saveHandler);
    }

    // 일정 등록과 수정에 공통으로 사용하는 입력창
    private static LocalDate showForm(
            Component parent, LocalDate defaultDate,
            Schedule original, boolean allowRepeat,
            RepeatSaveHandler saveHandler) {

        boolean editing = original != null;

        Window owner = parent instanceof Window
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
                owner,
                editing ? "일정 수정" : "새 일정 등록",
                Dialog.ModalityType.APPLICATION_MODAL);

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.WHITE);
        dialog.setContentPane(root);

        LocalDate[] savedDate = {null};

        // 입력창 상단 제목
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Theme.WHITE);

        header.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, Theme.BORDER),
                        BorderFactory.createEmptyBorder(
                                20, 24, 20, 24)));

        RoundedPanel headerIcon = new RoundedPanel(
                14, new Color(233, 234, 247), null);

        headerIcon.setLayout(new BorderLayout());
        headerIcon.setPreferredSize(new Dimension(46, 46));

        JLabel iconLabel = new JLabel(
                editing ? "✎" : "+", SwingConstants.CENTER);

        iconLabel.setFont(Theme.bold(25));
        iconLabel.setForeground(Theme.PRIMARY);

        headerIcon.add(iconLabel, BorderLayout.CENTER);

        JPanel iconWrapper = new JPanel(new GridBagLayout());
        iconWrapper.setOpaque(false);
        iconWrapper.add(headerIcon);

        header.add(iconWrapper, BorderLayout.WEST);

        JPanel headingText = new JPanel();
        headingText.setLayout(
                new BoxLayout(headingText, BoxLayout.Y_AXIS));
        headingText.setOpaque(false);

        JLabel headingLabel = new JLabel(
                editing ? "일정 수정" : "새 일정 등록");

        headingLabel.setFont(Theme.bold(23));
        headingLabel.setForeground(Theme.TEXT);

        JLabel descriptionLabel = new JLabel(
                editing
                        ? "일정 정보를 변경하세요."
                        : "새로운 일정을 추가하세요.");

        descriptionLabel.setFont(Theme.font(12));
        descriptionLabel.setForeground(Theme.MUTED);

        headingText.add(headingLabel);
        headingText.add(Box.createVerticalStrut(5));
        headingText.add(descriptionLabel);

        header.add(headingText, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // 제목 및 날짜 입력
        RoundedTextField titleField = new RoundedTextField(24);
        titleField.setPlaceholder("일정 제목을 입력하세요.");
        titleField.setText(editing ? original.getTitle() : "");
        titleField.setPreferredSize(new Dimension(250, 38));

        RoundedTextField dateField = new RoundedTextField(16);
        dateField.setText(
                editing
                        ? original.getDate().toString()
                        : defaultDate.toString());

        dateField.setPreferredSize(new Dimension(250, 38));

        Category initialCategory = editing
                ? original.getCategory()
                : Category.DEADLINE;

        TimeType initialType = editing
                ? original.getTimeType()
                : initialCategory.getDefaultTimeType();

        ChoiceBar<Category> categoryBar =
                new ChoiceBar<>(Category.values(), initialCategory);

        ChoiceBar<TimeType> timeTypeBar =
                new ChoiceBar<>(TimeType.values(), initialType);

        TimePicker pointPicker = new TimePicker(LocalTime.of(23, 59));
        TimePicker startPicker = new TimePicker(LocalTime.of(9, 0));
        TimePicker endPicker = new TimePicker(LocalTime.of(10, 0));

        // 일정 수정 시 기존 시간 복원
        if (editing) {
            if (original.getTimeType() == TimeType.POINT) {
                pointPicker.setTime(original.getStartTime());

            } else if (original.getTimeType() == TimeType.RANGE) {
                startPicker.setTime(original.getStartTime());
                endPicker.setTime(original.getEndTime());
            }
        }

        CardLayout timeLayout = new CardLayout();

        // 현재 표시된 시간 입력 패널에 맞춰 높이 조절
        JPanel timePanel = new JPanel(timeLayout) {
            @Override
            public Dimension getPreferredSize() {
                for (Component component : getComponents()) {
                    if (component.isVisible()) {
                        return component.getPreferredSize();
                    }
                }

                return super.getPreferredSize();
            }
        };

        timePanel.setOpaque(false);

        JPanel pointPanel = new JPanel(new BorderLayout());
        pointPanel.setOpaque(false);
        pointPanel.add(
                createTimeRow("기준 시각", pointPicker),
                BorderLayout.NORTH);

        JPanel rangePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        rangePanel.setOpaque(false);
        rangePanel.add(createTimeRow("시작 시간", startPicker));
        rangePanel.add(createTimeRow("종료 시간", endPicker));

        JPanel allDayPanel = new JPanel(new BorderLayout());
        allDayPanel.setOpaque(false);

        JLabel allDayLabel = new JLabel(
                "종일 일정은 시간 입력이 필요하지 않습니다.");

        allDayLabel.setFont(Theme.font(12));
        allDayLabel.setForeground(Theme.MUTED);

        allDayPanel.add(allDayLabel, BorderLayout.NORTH);

        timePanel.add(pointPanel, TimeType.POINT.name());
        timePanel.add(rangePanel, TimeType.RANGE.name());
        timePanel.add(allDayPanel, TimeType.ALL_DAY.name());

        timeLayout.show(timePanel, initialType.name());

        // 카테고리 변경 시 기본 시간 형태 적용
        categoryBar.setOnChanged(category -> {
            TimeType type = category.getDefaultTimeType();

            timeTypeBar.setSelected(type);
            timeLayout.show(timePanel, type.name());
        });

        timeTypeBar.setOnChanged(type -> {
            timeLayout.show(timePanel, type.name());
        });

        // 반복 설정은 새 일정 등록 시에만 사용
        RepeatOptions repeatOptions = allowRepeat
                ? new RepeatOptions(dateField, defaultDate)
                : null;

        // 메모 입력 영역
        JTextArea memoField = new JTextArea(
                editing ? original.getMemo() : "", 3, 24);

        memoField.setFont(Theme.font(13));
        memoField.setForeground(Theme.TEXT);
        memoField.setCaretColor(Theme.PRIMARY);
        memoField.setLineWrap(true);
        memoField.setWrapStyleWord(true);

        memoField.setOpaque(false);
        memoField.setBorder(BorderFactory.createEmptyBorder());

        JScrollPane memoScroll = new JScrollPane(memoField);
        memoScroll.setBorder(null);
        memoScroll.setViewportBorder(null);
        memoScroll.setOpaque(false);
        memoScroll.getViewport().setOpaque(false);

        memoScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        RoundedPanel memoPanel = new RoundedPanel(
                16, Theme.CARD, Theme.BORDER);

        memoPanel.setLayout(new BorderLayout());
        memoPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 12, 10, 12));

        memoPanel.add(memoScroll, BorderLayout.CENTER);
        memoPanel.setPreferredSize(new Dimension(300, 85));

        // 입력 항목 배치
        FormPanel form = new FormPanel();
        form.setLayout(new GridBagLayout());
        form.setBackground(Theme.WHITE);
        form.setBorder(
                BorderFactory.createEmptyBorder(18, 24, 18, 24));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        addField(form, gbc, "일정 제목", titleField);
        addField(form, gbc, "날짜 (YYYY-MM-DD)", dateField);
        addField(form, gbc, "카테고리", categoryBar);
        addField(form, gbc, "시간 형태", timeTypeBar);
        addField(form, gbc, "시간", timePanel);

        if (allowRepeat) {
            addField(form, gbc, "반복 설정", repeatOptions);
        }

        addField(form, gbc, "메모", memoPanel);

        gbc.weighty = 1;
        form.add(Box.createVerticalGlue(), gbc);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.setViewportBorder(null);
        formScroll.getViewport().setBackground(Theme.WHITE);

        formScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);

        root.add(formScroll, BorderLayout.CENTER);

        // 저장 및 취소 버튼
        JPanel footer = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setBackground(Theme.WHITE);

        footer.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                1, 0, 0, 0, Theme.BORDER),
                        BorderFactory.createEmptyBorder(
                                14, 24, 14, 24)));

        RoundedButton cancelButton = new RoundedButton(
                "취소", Theme.WHITE, Theme.MUTED,
                Theme.BORDER, 14);

        cancelButton.setHoverColor(Theme.HOVER);

        RoundedButton saveButton = new RoundedButton(
                editing ? "변경 사항 저장" : "일정 저장");

        cancelButton.addActionListener(e -> dialog.dispose());

        footer.add(cancelButton);
        footer.add(saveButton);
        root.add(footer, BorderLayout.SOUTH);

        // 입력값 검증 및 일정 저장
        saveButton.addActionListener(e -> {
            try {
                String title = titleField.getText();

                LocalDate date = LocalDate.parse(
                        dateField.getText().trim());

                Category category = categoryBar.getSelected();
                TimeType timeType = timeTypeBar.getSelected();

                LocalTime startTime = null;
                LocalTime endTime = null;

                if (timeType == TimeType.POINT) {
                    startTime = pointPicker.getTime();

                } else if (timeType == TimeType.RANGE) {
                    startTime = startPicker.getTime();
                    endTime = endPicker.getTime();

                    if (!endTime.isAfter(startTime)) {
                        throw new IllegalArgumentException(
                                "종료 시간은 시작 시간보다 늦어야 합니다.");
                    }
                }

                String memo = memoField.getText();

                // Schedule 생성자의 검증 로직 재사용
                new Schedule(
                        1, title, date, category, timeType,
                        startTime, endTime, memo, false);

                ArrayList<LocalDate> dates;

                if (allowRepeat) {
                    dates = repeatOptions.getDates();
                } else {
                    dates = RepeatRule.createDates(
                            date, null, Frequency.NONE, null);
                }

                // 반복 일정 등록 전 생성 개수 확인
                if (dates.size() > 1) {
                    int confirm = JOptionPane.showConfirmDialog(
                            dialog,
                            "총 " + dates.size()
                                    + "개의 일정을 등록하시겠습니까?",
                            "반복 일정 등록",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE);

                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                saveHandler.save(
                        title, dates, category, timeType,
                        startTime, endTime, memo);

                savedDate[0] = dates.get(0);
                dialog.dispose();

            } catch (DateTimeParseException ex) {
                showInputError(
                        dialog, "날짜를 YYYY-MM-DD 형식으로 입력하세요.");

            } catch (IllegalArgumentException ex) {
                showInputError(dialog, ex.getMessage());

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "일정 저장에 실패했습니다.\n" + ex.getMessage(),
                        "저장 오류",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Enter 키로 저장, ESC 키로 취소
        dialog.getRootPane().setDefaultButton(saveButton);

        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // 화면 크기에 맞게 입력창 높이 조절
        int screenHeight = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds().height;

        int dialogHeight = Math.min(750, screenHeight - 40);

        dialog.setSize(510, dialogHeight);
        dialog.setMinimumSize(
                new Dimension(440, Math.min(480, dialogHeight)));

        dialog.setResizable(true);
        dialog.setLocationRelativeTo(parent);

        SwingUtilities.invokeLater(titleField::requestFocusInWindow);

        dialog.setVisible(true);

        return savedDate[0];
    }

    // 입력 항목의 제목과 컴포넌트를 세로로 배치
    private static void addField(
            JPanel panel, GridBagConstraints gbc,
            String text, Component component) {

        JLabel label = new JLabel(text);
        label.setFont(Theme.bold(13));
        label.setForeground(Theme.TEXT);

        gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(label, gbc);
        gbc.gridy++;

        gbc.insets = new Insets(0, 0, 15, 0);
        panel.add(component, gbc);
        gbc.gridy++;
    }

    private static JPanel createTimeRow(String text, TimePicker picker) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);

        JLabel label = new JLabel(text);
        label.setFont(Theme.font(12));
        label.setForeground(Theme.MUTED);

        row.add(label, BorderLayout.WEST);
        row.add(picker, BorderLayout.CENTER);

        return row;
    }

    private static void showInputError(Component parent, String message) {
        JOptionPane.showMessageDialog(
                parent, message, "입력 오류",
                JOptionPane.WARNING_MESSAGE);
    }

    // 카테고리와 시간 형태 선택에 사용하는 공통 버튼 그룹
    private static class ChoiceBar<T> extends JPanel {

        private final Map<T, RoundedButton> buttons =
                new LinkedHashMap<>();

        private T selected;
        private Consumer<T> onChanged;

        public ChoiceBar(T[] values, T initialValue) {
            setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
            setOpaque(false);

            for (T value : values) {
                RoundedButton button = new RoundedButton(
                        value.toString(), Theme.WHITE,
                        Theme.TEXT, Theme.BORDER, 14);

                button.setFont(Theme.bold(12));
                button.setBorder(
                        BorderFactory.createEmptyBorder(9, 12, 9, 12));

                buttons.put(value, button);

                button.addActionListener(e -> {
                    setSelected(value);

                    if (onChanged != null) {
                        onChanged.accept(value);
                    }
                });

                add(button);
            }

            setSelected(initialValue);
        }

        public T getSelected() {
            return selected;
        }

        public void setOnChanged(Consumer<T> listener) {
            this.onChanged = listener;
        }

        public void setSelected(T value) {
            selected = value;

            for (Map.Entry<T, RoundedButton> entry : buttons.entrySet()) {
                T item = entry.getKey();
                RoundedButton button = entry.getValue();

                boolean active = item.equals(selected);

                if (item instanceof Category) {
                    Category category = (Category) item;

                    button.setButtonColor(
                            active
                                    ? category.getBackgroundColor()
                                    : Theme.WHITE);

                    button.setForeground(category.getTextColor());

                    button.setButtonBorderColor(
                            active ? category.getColor() : Theme.BORDER);

                    button.setHoverColor(category.getBackgroundColor());

                } else {
                    button.setButtonColor(
                            active ? Theme.PRIMARY : Theme.WHITE);

                    button.setForeground(
                            active ? Theme.WHITE : Theme.MUTED);

                    button.setButtonBorderColor(
                            active ? Theme.PRIMARY : Theme.BORDER);

                    button.setHoverColor(
                            active
                                    ? Theme.mix(
                                    Theme.PRIMARY, Color.BLACK, 0.92)
                                    : Theme.HOVER);
                }
            }
        }
    }

    // 반복 형태, 요일, 종료 날짜 및 생성 개수 관리
    private static class RepeatOptions extends JPanel {

        private final JTextField dateField;
        private final RoundedTextField endField;
        private final JComboBox<Frequency> frequencyBox;
        private final JPanel weekdayPanel;
        private final JPanel endPanel;
        private final JLabel previewLabel;

        private final EnumSet<DayOfWeek> selectedDays =
                EnumSet.noneOf(DayOfWeek.class);

        public RepeatOptions(JTextField dateField, LocalDate defaultDate) {
            this.dateField = dateField;

            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);

            selectedDays.add(defaultDate.getDayOfWeek());

            frequencyBox = new RoundedComboBox<>(Frequency.values());
            frequencyBox.setFont(Theme.font(13));
            frequencyBox.setBackground(Theme.CARD);
            frequencyBox.setForeground(Theme.TEXT);

            frequencyBox.setPreferredSize(new Dimension(200, 36));
            frequencyBox.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 36));

            frequencyBox.setAlignmentX(Component.LEFT_ALIGNMENT);

            add(frequencyBox);

            // 반복할 요일 선택
            weekdayPanel = new JPanel(
                    new FlowLayout(FlowLayout.LEFT, 4, 6));

            weekdayPanel.setOpaque(false);
            weekdayPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            String[] names = {
                    "월", "화", "수", "목", "금", "토", "일"
            };

            DayOfWeek[] weekdays = DayOfWeek.values();

            for (int i = 0; i < weekdays.length; i++) {
                DayOfWeek day = weekdays[i];

                RoundedButton button = new RoundedButton(
                        names[i], Theme.CARD, Theme.MUTED,
                        Theme.BORDER, 12);

                button.setPreferredSize(new Dimension(36, 34));
                button.setBorder(
                        BorderFactory.createEmptyBorder(4, 4, 4, 4));

                updateDayButton(button, day);

                button.addActionListener(e -> {
                    if (selectedDays.contains(day)) {
                        selectedDays.remove(day);
                    } else {
                        selectedDays.add(day);
                    }

                    updateDayButton(button, day);
                    updatePreview();
                });

                weekdayPanel.add(button);
            }

            add(weekdayPanel);

            endField = new RoundedTextField(12);
            endField.setText(defaultDate.plusWeeks(4).toString());
            endField.setPreferredSize(new Dimension(200, 36));

            endPanel = new JPanel(new BorderLayout(10, 0));
            endPanel.setOpaque(false);
            endPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            endPanel.setBorder(
                    BorderFactory.createEmptyBorder(6, 0, 6, 0));

            JLabel endLabel = new JLabel("종료 날짜");
            endLabel.setFont(Theme.font(12));
            endLabel.setForeground(Theme.MUTED);

            endPanel.add(endLabel, BorderLayout.WEST);
            endPanel.add(endField, BorderLayout.CENTER);

            add(endPanel);

            previewLabel = new JLabel("생성될 일정: 1개");
            previewLabel.setFont(Theme.bold(12));
            previewLabel.setForeground(Theme.PRIMARY);
            previewLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            previewLabel.setBorder(
                    BorderFactory.createEmptyBorder(6, 0, 0, 0));

            add(previewLabel);

            frequencyBox.addActionListener(e -> {
                updateVisibility();
                updatePreview();
            });

            // 날짜가 변경되면 생성될 일정 개수를 다시 계산
            DocumentListener listener = new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    updatePreview();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    updatePreview();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    updatePreview();
                }
            };

            dateField.getDocument().addDocumentListener(listener);
            endField.getDocument().addDocumentListener(listener);

            updateVisibility();
            updatePreview();
        }

        private void updateDayButton(RoundedButton button, DayOfWeek day) {
            boolean selected = selectedDays.contains(day);

            button.setButtonColor(
                    selected ? Theme.PRIMARY : Theme.CARD);

            button.setForeground(
                    selected ? Theme.WHITE : Theme.MUTED);

            button.setButtonBorderColor(
                    selected ? Theme.PRIMARY : Theme.BORDER);
        }

        // 반복 형태에 따라 필요한 입력 항목만 표시
        private void updateVisibility() {
            Frequency frequency =
                    (Frequency) frequencyBox.getSelectedItem();

            weekdayPanel.setVisible(frequency == Frequency.WEEKLY);
            endPanel.setVisible(frequency != Frequency.NONE);
            previewLabel.setVisible(frequency != Frequency.NONE);

            revalidate();
            repaint();
        }

        public ArrayList<LocalDate> getDates() {
            LocalDate start = LocalDate.parse(
                    dateField.getText().trim());

            Frequency frequency =
                    (Frequency) frequencyBox.getSelectedItem();

            LocalDate end = frequency == Frequency.NONE
                    ? null
                    : LocalDate.parse(endField.getText().trim());

            return RepeatRule.createDates(
                    start, end, frequency, selectedDays);
        }

        private void updatePreview() {
            try {
                ArrayList<LocalDate> dates = getDates();

                previewLabel.setText(
                        "생성될 일정: " + dates.size() + "개");

                previewLabel.setForeground(Theme.PRIMARY);

            } catch (DateTimeParseException | IllegalArgumentException e) {
                previewLabel.setText("반복 기간과 요일을 확인하세요.");
                previewLabel.setForeground(Theme.URGENT_TEXT);
            }
        }
    }

    // 시와 분을 선택하는 공통 컴포넌트
    private static class TimePicker extends JPanel {

        private final JComboBox<String> hourBox;
        private final JComboBox<String> minuteBox;

        public TimePicker(LocalTime defaultTime) {
            setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
            setOpaque(false);

            hourBox = new RoundedComboBox<>(new String[0]);
            minuteBox = new RoundedComboBox<>(new String[0]);

            for (int i = 0; i < 24; i++) {
                hourBox.addItem(
                        String.format(Locale.ROOT, "%02d", i));
            }

            for (int i = 0; i < 60; i++) {
                minuteBox.addItem(
                        String.format(Locale.ROOT, "%02d", i));
            }

            styleTimeBox(hourBox);
            styleTimeBox(minuteBox);

            JLabel hourLabel = new JLabel("시");
            JLabel minuteLabel = new JLabel("분");

            hourLabel.setFont(Theme.font(12));
            minuteLabel.setFont(Theme.font(12));

            hourLabel.setForeground(Theme.MUTED);
            minuteLabel.setForeground(Theme.MUTED);

            add(hourBox);
            add(hourLabel);
            add(minuteBox);
            add(minuteLabel);

            setTime(defaultTime);
        }

        private void styleTimeBox(JComboBox<String> box) {
            box.setFont(Theme.font(13));
            box.setBackground(Theme.CARD);
            box.setForeground(Theme.TEXT);
            box.setPreferredSize(new Dimension(76, 36));
        }

        public LocalTime getTime() {
            return LocalTime.of(
                    hourBox.getSelectedIndex(),
                    minuteBox.getSelectedIndex());
        }

        public void setTime(LocalTime time) {
            hourBox.setSelectedIndex(time.getHour());
            minuteBox.setSelectedIndex(time.getMinute());
        }
    }

    // 입력창 스크롤 관리
    private static class FormPanel extends JPanel implements Scrollable {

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
