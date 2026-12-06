package model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Schedule {

    private final int id;
    private final String title;
    private final LocalDate date;
    private final Category category;
    private final TimeType timeType;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final String memo;
    private boolean completed;

    public enum Urgency {
        NORMAL,
        SOON,
        URGENT,
        PASSED,
        COMPLETED
    }

    public Schedule(int id, String title, LocalDate date,
                    Category category, TimeType timeType,
                    LocalTime startTime, LocalTime endTime,
                    String memo, boolean completed) {

        if (id <= 0) {
            throw new IllegalArgumentException("일정 번호가 올바르지 않습니다.");
        }

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("일정 제목을 입력하세요.");
        }

        if (date == null) {
            throw new IllegalArgumentException("날짜를 선택하세요.");
        }

        if (category == null) {
            throw new IllegalArgumentException("카테고리를 선택하세요.");
        }

        if (timeType == null) {
            throw new IllegalArgumentException("시간 형태를 선택하세요.");
        }

        validateTime(timeType, startTime, endTime);

        this.id = id;
        this.title = title.trim();
        this.date = date;
        this.category = category;
        this.timeType = timeType;
        this.startTime = startTime;
        this.endTime = endTime;
        this.memo = memo == null ? "" : memo;
        this.completed = completed;
    }

    // 시간 형태에 따른 입력값 검증
    private void validateTime(TimeType timeType,
                              LocalTime startTime, LocalTime endTime) {

        switch (timeType) {
            case ALL_DAY:
                if (startTime != null || endTime != null) {
                    throw new IllegalArgumentException(
                            "종일 일정은 시간을 입력하지 않습니다.");
                }
                break;

            case POINT:
                if (startTime == null) {
                    throw new IllegalArgumentException("기준 시각을 입력하세요.");
                }

                if (endTime != null) {
                    throw new IllegalArgumentException(
                            "시점 일정은 종료 시간이 필요하지 않습니다.");
                }
                break;

            case RANGE:
                if (startTime == null || endTime == null) {
                    throw new IllegalArgumentException(
                            "시작 시간과 종료 시간을 입력하세요.");
                }

                if (!endTime.isAfter(startTime)) {
                    throw new IllegalArgumentException(
                            "종료 시간은 시작 시간보다 늦어야 합니다.");
                }
                break;
        }
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDate() {
        return date;
    }

    public Category getCategory() {
        return category;
    }

    public TimeType getTimeType() {
        return timeType;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getMemo() {
        return memo;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void toggleCompleted() {
        this.completed = !this.completed;
    }

    // 화면에 표시할 시간 문자열
    public String getTimeText() {
        switch (timeType) {
            case POINT:
                return startTime.toString();

            case RANGE:
                return startTime + " ~ " + endTime;

            case ALL_DAY:
                return "종일";

            default:
                return "";
        }
    }

    // 임박 여부를 판단하는 기준 시각
    public LocalDateTime getReferenceTime() {

        // 종일 일정은 다음 날 0시를 기준으로 계산
        if (timeType == TimeType.ALL_DAY) {
            return date.plusDays(1).atStartOfDay();
        }

        // 시점 및 구간 일정은 시작 시각을 기준으로 계산
        return LocalDateTime.of(date, startTime);
    }

    public Duration getRemainingTime(LocalDateTime now) {
        return Duration.between(now, getReferenceTime());
    }

    public Urgency getUrgency(LocalDateTime now) {

        // 완료된 일정은 임박 상태에서 제외
        if (completed) {
            return Urgency.COMPLETED;
        }

        Duration remaining = getRemainingTime(now);

        if (remaining.isNegative()) {
            return Urgency.PASSED;
        }

        // 3시간 이내를 우선 판단
        if (remaining.compareTo(Duration.ofHours(3)) <= 0) {
            return Urgency.URGENT;
        }

        if (remaining.compareTo(Duration.ofHours(24)) <= 0) {
            return Urgency.SOON;
        }

        return Urgency.NORMAL;
    }

    @Override
    public String toString() {
        return "[" + category + "] " + title
                + " | " + date
                + " | " + getTimeText()
                + " | " + (completed ? "완료" : "미완료");
    }
}
