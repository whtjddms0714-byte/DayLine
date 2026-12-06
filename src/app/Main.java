package app;

import manager.ScheduleManager;
import storage.FileManager;
import ui.PlannerFrame;

import javax.swing.*;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());

            } catch (Exception e) {
                System.out.println("기본 UI 스타일을 사용합니다.");
            }

            // 실제 데이터와 테스트 데이터 분리
            boolean preview = args.length > 0
                    && "--preview".equals(args[0]);

            String path = preview
                    ? "data/schedules-test.txt"
                    : "data/schedules.txt";

            FileManager fileManager = new FileManager(path);

            try {
                ScheduleManager manager = fileManager.load();
                new PlannerFrame(manager, fileManager);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "일정 데이터를 불러오지 못했습니다.\n"
                                + e.getMessage(),
                        "DayLine 실행 오류",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
