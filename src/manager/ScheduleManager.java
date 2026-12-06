package manager;

import model.Category;
import model.Schedule;
import model.TimeType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;

public class ScheduleManager {

    private final ArrayList<Schedule> schedules = new ArrayList<>();
    private int nextId = 1;

    // 날짜순으로 정렬하고, 같은 날짜에서는 종일 일정 우선 및 시간순 정렬
    private static final Comparator<Schedule> SCHEDULE_ORDER =
            Comparator.comparing(Schedule::getDate)
                    .thenComparing(Schedule::getStartTime,
                            Comparator.nullsFirst(Comparator.naturalOrder()))
                    .thenComparingInt(Schedule::getId);

    // 새 일정 생성
    public Schedule createSchedule(
            String title, LocalDate date, Category category,
            TimeType timeType, LocalTime startTime,
            LocalTime endTime, String memo) {

        Schedule schedule = new Schedule(
                nextId, title, date, category, timeType,
                startTime, endTime, memo, false);

        addSchedule(schedule);
        return schedule;
    }

    // 기존 일정 등록 및 파일에서 불러온 일정 복원
    public void addSchedule(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("일정 정보가 없습니다.");
        }

        for (Schedule existing : schedules) {
            if (existing.getId() == schedule.getId()) {
                throw new IllegalArgumentException("이미 존재하는 일정 번호입니다.");
            }
        }

        schedules.add(schedule);

        // 기존 일정 번호와 중복되지 않도록 다음 ID 갱신
        if (schedule.getId() >= nextId) {
            nextId = schedule.getId() + 1;
        }
    }

    // 전체 일정의 정렬된 복사본 반환
    public ArrayList<Schedule> getAllSchedules() {
        ArrayList<Schedule> result = new ArrayList<>(schedules);
        result.sort(SCHEDULE_ORDER);
        return result;
    }

    public Schedule findById(int id) {
        for (Schedule schedule : schedules) {
            if (schedule.getId() == id) {
                return schedule;
            }
        }

        throw new IllegalArgumentException("해당 일정을 찾을 수 없습니다.");
    }

    // 기존 ID와 완료 상태를 유지하면서 일정 수정
    public Schedule updateSchedule(
            int id, String title, LocalDate date,
            Category category, TimeType timeType,
            LocalTime startTime, LocalTime endTime, String memo) {

        Schedule original = findById(id);

        Schedule updated = new Schedule(
                original.getId(), title, date, category,
                timeType, startTime, endTime, memo,
                original.isCompleted());

        int index = schedules.indexOf(original);
        schedules.set(index, updated);

        return updated;
    }

    public void removeSchedule(int id) {
        Schedule schedule = findById(id);
        schedules.remove(schedule);
    }

    public void setCompleted(int id, boolean completed) {
        Schedule schedule = findById(id);
        schedule.setCompleted(completed);
    }

    public void toggleCompleted(int id) {
        Schedule schedule = findById(id);
        schedule.toggleCompleted();
    }

    // 날짜별 일정 조회
    public ArrayList<Schedule> getSchedulesByDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("조회할 날짜를 선택하세요.");
        }

        ArrayList<Schedule> result = new ArrayList<>();

        for (Schedule schedule : schedules) {
            if (schedule.getDate().equals(date)) {
                result.add(schedule);
            }
        }

        result.sort(SCHEDULE_ORDER);
        return result;
    }

    // 월별 일정 조회
    public ArrayList<Schedule> getSchedulesByMonth(YearMonth month) {
        if (month == null) {
            throw new IllegalArgumentException("조회할 월을 선택하세요.");
        }

        ArrayList<Schedule> result = new ArrayList<>();

        for (Schedule schedule : schedules) {
            YearMonth scheduleMonth = YearMonth.from(schedule.getDate());

            if (scheduleMonth.equals(month)) {
                result.add(schedule);
            }
        }

        result.sort(SCHEDULE_ORDER);
        return result;
    }

    public int getTotalCount() {
        return schedules.size();
    }

    public int getDailyCount(LocalDate date) {
        return getSchedulesByDate(date).size();
    }

    // 특정 날짜의 완료 일정 개수
    public int getDailyCompletedCount(LocalDate date) {
        int count = 0;

        for (Schedule schedule : getSchedulesByDate(date)) {
            if (schedule.isCompleted()) {
                count++;
            }
        }

        return count;
    }
}
