package ui;

import manager.ScheduleManager;
import model.Schedule;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public final class UrgencyStyle {

    private UrgencyStyle() {
    }

    public static Color getColor(Schedule.Urgency urgency) {
        switch (urgency) {
            case URGENT:
                return Theme.URGENT_TEXT;

            case SOON:
                return Theme.SOON_TEXT;

            default:
                return null;
        }
    }

    public static Color getBackgroundColor(Schedule.Urgency urgency) {
        switch (urgency) {
            case URGENT:
                return Theme.URGENT_BG;

            case SOON:
                return Theme.SOON_BG;

            default:
                return Theme.COMPLETED_BG;
        }
    }

    public static String getMessage(Schedule.Urgency urgency) {
        switch (urgency) {
            case URGENT:
                return "3시간 이내 예정";

            case SOON:
                return "24시간 이내 예정";

            case PASSED:
                return "기준 시각 지남";

            case COMPLETED:
                return "완료";

            default:
                return "";
        }
    }

    // 달력 일정 칩의 왼쪽 테두리로 임박 상태 표시
    public static void applyChip(JLabel chip, Schedule schedule) {
        Schedule.Urgency urgency =
                schedule.getUrgency(LocalDateTime.now());

        Color color = getColor(urgency);

        if (color != null) {
            Border originalBorder = chip.getBorder();

            chip.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(
                                    0, 3, 0, 0, color),
                            originalBorder));
        }

        String message = getMessage(urgency);

        chip.setToolTipText(
                schedule.getTimeText()
                        + " | " + schedule.getTitle()
                        + (message.isEmpty() ? "" : " | " + message));
    }

    // 일정 상태를 표시하는 라벨 생성
    public static JPanel createBadge(Schedule.Urgency urgency) {
        if (urgency == Schedule.Urgency.NORMAL) {
            return null;
        }

        Color textColor = getColor(urgency);

        if (textColor == null) {
            textColor = Theme.MUTED;
        }

        RoundedPanel badge = new RoundedPanel(
                24, getBackgroundColor(urgency), null);

        badge.setLayout(new BorderLayout());
        badge.setBorder(
                BorderFactory.createEmptyBorder(4, 9, 4, 9));

        JLabel label = new JLabel(getMessage(urgency));
        label.setFont(Theme.bold(11));
        label.setForeground(textColor);

        badge.add(label, BorderLayout.CENTER);

        return badge;
    }

    // 상세 일정 카드에 상태 라벨 추가
    public static void applyCard(JPanel information, Schedule schedule) {
        Schedule.Urgency urgency =
                schedule.getUrgency(LocalDateTime.now());

        JPanel badge = createBadge(urgency);

        if (badge == null) {
            return;
        }

        JPanel badgeRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));

        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        badgeRow.add(badge);

        information.add(Box.createVerticalStrut(7));
        information.add(badgeRow);
    }

    // 일정 ID와 현재 임박 상태를 Map에 저장
    private static Map<Integer, Schedule.Urgency> getUrgencyStates(
            ScheduleManager manager) {

        Map<Integer, Schedule.Urgency> states = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();

        for (Schedule schedule : manager.getAllSchedules()) {
            states.put(schedule.getId(), schedule.getUrgency(now));
        }

        return states;
    }

    // 30초마다 일정의 임박 상태와 날짜 변경 여부 확인
    public static void startAutoRefresh(
            JFrame frame, ScheduleManager manager,
            Runnable refreshAction) {

        Timer timer = new Timer(30000, null);

        timer.addActionListener(new ActionListener() {

            private Map<Integer, Schedule.Urgency> previousStates =
                    getUrgencyStates(manager);

            private LocalDate previousDate = LocalDate.now();

            @Override
            public void actionPerformed(ActionEvent e) {
                Map<Integer, Schedule.Urgency> currentStates =
                        getUrgencyStates(manager);

                LocalDate currentDate = LocalDate.now();

                // 상태나 날짜가 변경된 경우에만 화면 갱신
                if (!currentStates.equals(previousStates)
                        || !currentDate.equals(previousDate)) {

                    previousStates = currentStates;
                    previousDate = currentDate;

                    refreshAction.run();
                }
            }
        });

        timer.start();

        // 프로그램 종료 시 타이머 중지
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                timer.stop();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                timer.stop();
            }
        });
    }
}
