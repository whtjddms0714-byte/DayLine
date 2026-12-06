package ui;

import manager.ScheduleManager;
import model.Category;
import model.Schedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Locale;

public class ScheduleFilter {

    private String keyword = "";

    // 처음에는 모든 카테고리 표시
    private final EnumSet<Category> selectedCategories =
            EnumSet.allOf(Category.class);

    public void setKeyword(String keyword) {
        this.keyword = keyword == null
                ? ""
                : keyword.trim().toLowerCase(Locale.ROOT);
    }

    public void setCategoryVisible(Category category, boolean visible) {
        if (visible) {
            selectedCategories.add(category);
        } else {
            selectedCategories.remove(category);
        }
    }

    public boolean isCategoryVisible(Category category) {
        return selectedCategories.contains(category);
    }

    // 카테고리와 검색어 조건을 모두 만족하는지 확인
    public boolean matches(Schedule schedule) {
        if (!selectedCategories.contains(schedule.getCategory())) {
            return false;
        }

        // 대소문자 구분 없이 제목과 메모 검색
        String title = schedule.getTitle().toLowerCase(Locale.ROOT);
        String memo = schedule.getMemo().toLowerCase(Locale.ROOT);

        return keyword.isEmpty()
                || title.contains(keyword)
                || memo.contains(keyword);
    }

    public ArrayList<Schedule> getVisibleSchedules(
            ScheduleManager manager, LocalDate date) {

        ArrayList<Schedule> result = new ArrayList<>();

        for (Schedule schedule : manager.getSchedulesByDate(date)) {
            if (matches(schedule)) {
                result.add(schedule);
            }
        }

        return result;
    }

    public boolean isActive() {
        return !keyword.isEmpty()
                || selectedCategories.size() != Category.values().length;
    }

    public void reset() {
        keyword = "";

        selectedCategories.clear();
        selectedCategories.addAll(EnumSet.allOf(Category.class));
    }
}
