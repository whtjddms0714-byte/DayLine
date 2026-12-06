package app;

import model.Category;
import model.Schedule;
import model.TimeType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ScheduleTest {

    public static void main(String[] args) {
        // 일정한 테스트 결과를 얻기 위해 기준 시각 고정
        LocalDate date = LocalDate.of(2026, 12, 6);
        LocalDateTime now = LocalDateTime.of(2026, 12, 6, 15, 0);

        // 시점 일정
        Schedule assignment = new Schedule(
                1, "JAVA 과제 제출", date,
                Category.DEADLINE, TimeType.POINT,
                LocalTime.of(18, 0), null,
                "실습 과제 제출", false);

        // 구간 일정
        Schedule exam = new Schedule(
                2, "정보통신 시험", date.plusDays(1),
                Category.EXAM, TimeType.RANGE,
                LocalTime.of(10, 0), LocalTime.of(11, 30),
                "기말고사", false);

        // 종일 일정
        Schedule personal = new Schedule(
                3, "자격증 공부", date.plusDays(2),
                Category.PERSONAL, TimeType.ALL_DAY,
                null, null,
                "기출문제 풀이", false);

        System.out.println("=== 일정 생성 ===");
        System.out.println(assignment);
        System.out.println(exam);
        System.out.println(personal);

        // 카테고리별 기본 시간 형태 확인
        System.out.println("\n=== 기본 시간 형태 ===");

        for (Category category : Category.values()) {
            System.out.println(
                    category + ": " + category.getDefaultTimeType());
        }

        // 임박 상태 확인
        System.out.println("\n=== 임박 상태 ===");
        System.out.println("현재: " + now);

        System.out.println(
                assignment.getTitle() + ": " + assignment.getUrgency(now));

        System.out.println(
                exam.getTitle() + ": " + exam.getUrgency(now));

        System.out.println(
                personal.getTitle() + ": " + personal.getUrgency(now));

        // 완료 및 미완료 상태 전환
        System.out.println("\n=== 완료 상태 전환 ===");

        assignment.toggleCompleted();

        System.out.println("완료 여부: " + assignment.isCompleted());
        System.out.println("임박 상태: " + assignment.getUrgency(now));

        assignment.toggleCompleted();

        System.out.println("다시 미완료: " + assignment.isCompleted());

        // 기준 시각이 지난 경우
        System.out.println("\n=== 지난 일정 ===");

        LocalDateTime late = LocalDateTime.of(2026, 12, 6, 19, 0);

        System.out.println(assignment.getUrgency(late));

        // 잘못된 시간 입력에 대한 예외 처리
        System.out.println("\n=== 예외 처리 ===");

        try {
            new Schedule(
                    4, "잘못된 수업 일정", date,
                    Category.CLASS, TimeType.RANGE,
                    LocalTime.of(15, 0), LocalTime.of(13, 0),
                    "", false);

        } catch (IllegalArgumentException e) {
            System.out.println("오류: " + e.getMessage());
        }

        // 임박 상태 및 경계값 자동 검증
        System.out.println("\n=== 자동 검증 ===");

        check(assignment.getUrgency(now) == Schedule.Urgency.URGENT,
                "3시간 이내 빨간색 기준");

        check(exam.getUrgency(now) == Schedule.Urgency.SOON,
                "24시간 이내 주황색 기준");

        check(personal.getUrgency(now) == Schedule.Urgency.NORMAL,
                "24시간 초과 일반 상태");

        check(assignment.getUrgency(late) == Schedule.Urgency.PASSED,
                "기준 시각 초과 판단");

        check(personal.getReferenceTime().equals(
                        LocalDateTime.of(2026, 12, 9, 0, 0)),
                "종일 일정 기준 시각");

        check(assignment.getUrgency(
                        assignment.getReferenceTime().minusHours(24))
                        == Schedule.Urgency.SOON,
                "정확히 24시간 남은 경우");

        check(assignment.getUrgency(
                        assignment.getReferenceTime()
                                .minusHours(3).minusSeconds(1))
                        == Schedule.Urgency.SOON,
                "3시간을 초과한 경우");

        assignment.setCompleted(true);

        check(assignment.getUrgency(now) == Schedule.Urgency.COMPLETED,
                "완료 일정 임박 강조 제외");

        System.out.println("\n모든 기본 일정 테스트 통과!");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("[FAIL] " + message);
        }

        System.out.println("[PASS] " + message);
    }
}
