package app;

import model.RepeatRule;
import model.RepeatRule.Frequency;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class RepeatRuleTest {

    public static void main(String[] args) {
        LocalDate start = LocalDate.of(2026, 12, 7);

        // 반복 안 함
        System.out.println("=== 반복 안 함 ===");

        ArrayList<LocalDate> single = RepeatRule.createDates(
                start, null, Frequency.NONE, null);

        printDates(single);

        check(single.size() == 1
                        && single.get(0).equals(start),
                "일정 1개 생성");

        // 매일 반복
        System.out.println("\n=== 매일 반복 ===");

        ArrayList<LocalDate> daily = RepeatRule.createDates(
                start, LocalDate.of(2026, 12, 13),
                Frequency.DAILY, null);

        printDates(daily);

        check(daily.size() == 7,
                "매일 반복 일정 7개 생성");

        check(daily.get(0).equals(start)
                        && daily.get(6).equals(LocalDate.of(2026, 12, 13)),
                "시작일과 종료일 포함");

        // 매주 반복
        System.out.println("\n=== 매주 월·수 반복 ===");

        ArrayList<LocalDate> weekly = RepeatRule.createDates(
                start, LocalDate.of(2026, 12, 31),
                Frequency.WEEKLY,
                EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY));

        printDates(weekly);

        check(weekly.size() == 8,
                "매주 월·수 일정 8개 생성");

        check(weekly.equals(List.of(
                        LocalDate.of(2026, 12, 7),
                        LocalDate.of(2026, 12, 9),
                        LocalDate.of(2026, 12, 14),
                        LocalDate.of(2026, 12, 16),
                        LocalDate.of(2026, 12, 21),
                        LocalDate.of(2026, 12, 23),
                        LocalDate.of(2026, 12, 28),
                        LocalDate.of(2026, 12, 30))),
                "선택한 요일 및 날짜 일치");

        // 연도가 바뀌는 경우
        System.out.println("\n=== 연도 변경 ===");

        ArrayList<LocalDate> crossYear = RepeatRule.createDates(
                LocalDate.of(2026, 12, 29),
                LocalDate.of(2027, 1, 3),
                Frequency.DAILY, null);

        printDates(crossYear);

        check(crossYear.size() == 6,
                "연도가 바뀌어도 정상 생성");

        check(crossYear.contains(LocalDate.of(2027, 1, 1)),
                "다음 연도 일정 포함");

        // 윤년 날짜 검증
        System.out.println("\n=== 윤년 테스트 ===");

        ArrayList<LocalDate> leapYear = RepeatRule.createDates(
                LocalDate.of(2028, 2, 28),
                LocalDate.of(2028, 3, 1),
                Frequency.DAILY, null);

        printDates(leapYear);

        check(leapYear.size() == 3
                        && leapYear.contains(LocalDate.of(2028, 2, 29)),
                "윤년 2월 29일 포함");

        // 잘못된 반복 조건에 대한 예외 처리
        System.out.println("\n=== 예외 처리 ===");

        expectError(() -> RepeatRule.createDates(
                        start, start.minusDays(1),
                        Frequency.DAILY, null),
                "잘못된 종료 날짜 방지");

        expectError(() -> RepeatRule.createDates(
                        start, start.plusWeeks(2),
                        Frequency.WEEKLY,
                        EnumSet.noneOf(DayOfWeek.class)),
                "요일 미선택 방지");

        expectError(() -> RepeatRule.createDates(
                        start, start.plusDays(366),
                        Frequency.DAILY, null),
                "최대 반복 기간 초과 방지");

        expectError(() -> RepeatRule.createDates(
                        start, start, Frequency.WEEKLY,
                        EnumSet.of(DayOfWeek.SUNDAY)),
                "조건에 맞는 날짜가 없는 경우");

        System.out.println("\n모든 반복 일정 테스트 통과!");
    }

    private static void printDates(ArrayList<LocalDate> dates) {
        for (LocalDate date : dates) {
            System.out.println(date + " | " + date.getDayOfWeek());
        }

        System.out.println("총 " + dates.size() + "개");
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
            System.out.println("오류: " + e.getMessage());
            return;
        }

        throw new IllegalStateException("[FAIL] " + message);
    }
}
