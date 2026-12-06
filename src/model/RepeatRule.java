package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Set;

public class RepeatRule {

    public enum Frequency {
        NONE("반복 안 함"),
        DAILY("매일"),
        WEEKLY("매주");

        private final String label;

        Frequency(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    // 반복 조건에 맞는 날짜 생성
    public static ArrayList<LocalDate> createDates(
            LocalDate start, LocalDate end,
            Frequency frequency, Set<DayOfWeek> weekdays) {

        ArrayList<LocalDate> dates = new ArrayList<>();

        if (start == null || frequency == null) {
            throw new IllegalArgumentException("날짜와 반복 형태를 선택하세요.");
        }

        if (frequency == Frequency.NONE) {
            dates.add(start);
            return dates;
        }

        if (end == null || end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "반복 종료 날짜는 시작 날짜보다 빠를 수 없습니다.");
        }

        // 지나치게 많은 일정이 생성되지 않도록 반복 기간 제한
        if (ChronoUnit.DAYS.between(start, end) > 365) {
            throw new IllegalArgumentException(
                    "반복 기간은 시작일부터 최대 365일 후까지 설정할 수 있습니다.");
        }

        if (frequency == Frequency.WEEKLY
                && (weekdays == null || weekdays.isEmpty())) {
            throw new IllegalArgumentException("반복할 요일을 하나 이상 선택하세요.");
        }

        LocalDate date = start;

        // 시작일부터 종료일까지 반복 조건에 맞는 날짜 추가
        while (!date.isAfter(end)) {
            if (frequency == Frequency.DAILY) {
                dates.add(date);
            } else if (frequency == Frequency.WEEKLY) {
                if (weekdays.contains(date.getDayOfWeek())) {
                    dates.add(date);
                }
            }

            if (date.equals(end)) {
                break;
            }

            date = date.plusDays(1);
        }

        if (dates.isEmpty()) {
            throw new IllegalArgumentException(
                    "선택한 기간에 해당하는 반복 날짜가 없습니다.");
        }

        return dates;
    }
}
