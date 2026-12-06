package app;

import manager.ScheduleManager;
import model.Category;
import model.Schedule;
import model.TimeType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;

public class ScheduleManagerTest {

    public static void main(String[] args) {
        ScheduleManager manager = new ScheduleManager();
        LocalDate date = LocalDate.of(2026, 12, 6);

        // 테스트 일정 등록
        Schedule assignment = manager.createSchedule(
                "JAVA 과제 제출", date,
                Category.DEADLINE, TimeType.POINT,
                LocalTime.of(18, 0), null,
                "실습 과제 제출");

        Schedule exam = manager.createSchedule(
                "정보통신 시험", date,
                Category.EXAM, TimeType.RANGE,
                LocalTime.of(13, 0), LocalTime.of(14, 0),
                "기말고사");

        Schedule study = manager.createSchedule(
                "자격증 공부", date,
                Category.PERSONAL, TimeType.ALL_DAY,
                null, null,
                "기출문제 풀이");

        Schedule lesson = manager.createSchedule(
                "JAVA 수업", date,
                Category.CLASS, TimeType.RANGE,
                LocalTime.of(9, 0), LocalTime.of(10, 30),
                "Swing 실습");

        Schedule meeting = manager.createSchedule(
                "친구와 약속", date,
                Category.PERSONAL, TimeType.RANGE,
                LocalTime.of(20, 0), LocalTime.of(21, 0),
                "저녁 식사");

        // 월별 조회를 검증하기 위한 다른 달의 일정
        Schedule travel = manager.createSchedule(
                "일본 여행", LocalDate.of(2027, 1, 20),
                Category.PERSONAL, TimeType.ALL_DAY,
                null, null, "");

        System.out.println("=== 일정 추가 ===");
        System.out.println("전체 일정: "
                + manager.getTotalCount() + "개");

        check(manager.getTotalCount() == 6,
                "일정 6개 등록");

        check(assignment.getId() == 1 && travel.getId() == 6,
                "고유 ID 자동 생성");

        // 날짜별 일정 조회 및 정렬
        System.out.println("\n=== 12월 6일 일정 ===");

        ArrayList<Schedule> daily = manager.getSchedulesByDate(date);

        for (Schedule schedule : daily) {
            System.out.println(schedule);
        }

        check(daily.size() == 5,
                "날짜별 일정 조회");

        check(daily.get(0).getId() == study.getId(),
                "종일 일정 우선 정렬");

        check(daily.get(1).getId() == lesson.getId()
                        && daily.get(2).getId() == exam.getId()
                        && daily.get(3).getId() == assignment.getId()
                        && daily.get(4).getId() == meeting.getId(),
                "시간순 정렬");

        // 완료 및 미완료 상태 전환
        System.out.println("\n=== 완료 상태 전환 ===");

        manager.toggleCompleted(study.getId());

        System.out.println("자격증 공부 완료: "
                + manager.findById(study.getId()).isCompleted());

        check(manager.findById(study.getId()).isCompleted(),
                "완료 상태 전환");

        check(manager.getDailyCompletedCount(date) == 1,
                "완료 일정 개수 조회");

        manager.toggleCompleted(study.getId());

        check(!manager.findById(study.getId()).isCompleted(),
                "미완료 상태 전환");

        // 일정 수정 및 기존 완료 상태 유지 검증
        System.out.println("\n=== 일정 수정 ===");

        manager.setCompleted(assignment.getId(), true);

        manager.updateSchedule(
                assignment.getId(),
                "JAVA 최종 과제 제출", date.plusDays(1),
                Category.DEADLINE, TimeType.POINT,
                LocalTime.of(23, 59), null,
                "최종 코드 및 보고서 제출");

        Schedule updated = manager.findById(assignment.getId());

        System.out.println(updated);

        check(updated.getTitle().equals("JAVA 최종 과제 제출"),
                "일정 제목 수정");

        check(updated.getDate().equals(date.plusDays(1)),
                "일정 날짜 수정");

        check(updated.getStartTime().equals(LocalTime.of(23, 59)),
                "일정 시간 수정");

        check(updated.getId() == assignment.getId(),
                "수정 후 ID 유지");

        check(updated.isCompleted(),
                "수정 후 완료 상태 유지");

        check(manager.getDailyCount(date) == 4,
                "날짜 변경 후 기존 날짜에서 제외");

        // 월별 일정 조회
        System.out.println("\n=== 월별 일정 조회 ===");

        int decemberCount = manager.getSchedulesByMonth(
                YearMonth.of(2026, 12)).size();

        int januaryCount = manager.getSchedulesByMonth(
                YearMonth.of(2027, 1)).size();

        System.out.println("2026년 12월: " + decemberCount + "개");
        System.out.println("2027년 1월: " + januaryCount + "개");

        check(decemberCount == 5,
                "12월 일정 조회");

        check(januaryCount == 1,
                "1월 일정 조회");

        // 잘못된 일정 수정 시 기존 데이터 유지 확인
        System.out.println("\n=== 잘못된 일정 수정 ===");

        expectError(() -> manager.updateSchedule(
                        lesson.getId(),
                        "잘못된 수업", date,
                        Category.CLASS, TimeType.RANGE,
                        LocalTime.of(15, 0), LocalTime.of(12, 0),
                        ""),
                "잘못된 시간 수정 방지");

        check(manager.findById(lesson.getId())
                        .getTitle().equals("JAVA 수업"),
                "수정 실패 후 기존 데이터 유지");

        // 중복 ID 검사
        System.out.println("\n=== 중복 ID 검사 ===");

        expectError(() -> manager.addSchedule(lesson),
                "중복 일정 ID 방지");

        // 일정 삭제
        System.out.println("\n=== 일정 삭제 ===");

        manager.removeSchedule(meeting.getId());

        System.out.println("삭제 후 전체 일정: "
                + manager.getTotalCount() + "개");

        check(manager.getTotalCount() == 5,
                "일정 삭제");

        expectError(() -> manager.findById(meeting.getId()),
                "삭제된 일정 조회 방지");

        // 삭제된 일정의 ID를 재사용하지 않는지 확인
        Schedule newSchedule = manager.createSchedule(
                "새로운 일정", date,
                Category.PERSONAL, TimeType.ALL_DAY,
                null, null, "");

        check(newSchedule.getId() == 7,
                "삭제 후 새로운 ID 생성");

        System.out.println("\n모든 일정 관리 테스트 통과!");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("[FAIL] " + message);
        }

        System.out.println("[PASS] " + message);
    }

    // 예상한 예외가 발생하는지 검증
    private static void expectError(Runnable action, String message) {
        try {
            action.run();

        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] " + message);
            System.out.println("  오류: " + e.getMessage());
            return;
        }

        throw new IllegalStateException("[FAIL] " + message);
    }
}
