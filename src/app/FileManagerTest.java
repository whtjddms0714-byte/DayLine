package app;

import manager.ScheduleManager;
import model.Category;
import model.Schedule;
import model.TimeType;
import storage.FileManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;

public class FileManagerTest {

    public static void main(String[] args) throws IOException {
        ScheduleManager manager = new ScheduleManager();
        FileManager fileManager = new FileManager("data/schedules-test.txt");

        LocalDate date = LocalDate.of(2026, 12, 6);

        // 테스트 일정 생성
        Schedule assignment = manager.createSchedule(
                "JAVA 과제 제출", date,
                Category.DEADLINE, TimeType.POINT,
                LocalTime.of(18, 0), null,
                "코드 제출\n결과보고서 작성");

        Schedule exam = manager.createSchedule(
                "정보통신 시험", date.plusDays(1),
                Category.EXAM, TimeType.RANGE,
                LocalTime.of(10, 0), LocalTime.of(11, 30),
                "기말고사");

        Schedule lesson = manager.createSchedule(
                "JAVA 수업", date,
                Category.CLASS, TimeType.RANGE,
                LocalTime.of(9, 0), LocalTime.of(10, 30),
                "Swing 실습");

        Schedule study = manager.createSchedule(
                "자격증 공부", date,
                Category.PERSONAL, TimeType.ALL_DAY,
                null, null,
                "기출문제 풀이\t진행률 50%");

        manager.setCompleted(assignment.getId(), true);

        // 파일 저장
        System.out.println("=== 파일 저장 ===");

        fileManager.save(manager);

        System.out.println("저장 완료");
        System.out.println("저장된 일정: "
                + manager.getTotalCount() + "개");

        // 파일 불러오기
        ScheduleManager loadedManager = fileManager.load();

        System.out.println("\n=== 파일 불러오기 ===");
        System.out.println("불러온 일정: "
                + loadedManager.getTotalCount() + "개");

        for (Schedule schedule : loadedManager.getAllSchedules()) {
            System.out.println(schedule);
            System.out.println("메모: " + schedule.getMemo());
        }

        // 저장된 데이터 복원 검증
        System.out.println("\n=== 자동 검증 ===");

        Schedule loadedAssignment =
                loadedManager.findById(assignment.getId());

        Schedule loadedExam =
                loadedManager.findById(exam.getId());

        Schedule loadedLesson =
                loadedManager.findById(lesson.getId());

        Schedule loadedStudy =
                loadedManager.findById(study.getId());

        check(loadedManager.getTotalCount() == 4,
                "전체 일정 개수 복원");

        check(loadedAssignment.getTitle().equals("JAVA 과제 제출"),
                "한글 제목 복원");

        check(loadedAssignment.getDate().equals(date),
                "일정 날짜 복원");

        check(loadedAssignment.getCategory() == Category.DEADLINE
                        && loadedExam.getCategory() == Category.EXAM
                        && loadedLesson.getCategory() == Category.CLASS
                        && loadedStudy.getCategory() == Category.PERSONAL,
                "4가지 카테고리 복원");

        check(loadedAssignment.getTimeType() == TimeType.POINT
                        && loadedAssignment.getStartTime()
                        .equals(LocalTime.of(18, 0))
                        && loadedAssignment.getEndTime() == null,
                "시점 일정 복원");

        check(loadedExam.getTimeType() == TimeType.RANGE
                        && loadedExam.getStartTime()
                        .equals(LocalTime.of(10, 0))
                        && loadedExam.getEndTime()
                        .equals(LocalTime.of(11, 30)),
                "구간 일정 복원");

        check(loadedStudy.getTimeType() == TimeType.ALL_DAY
                        && loadedStudy.getStartTime() == null
                        && loadedStudy.getEndTime() == null,
                "종일 일정 복원");

        check(loadedAssignment.isCompleted(),
                "완료 상태 복원");

        check(!loadedExam.isCompleted(),
                "미완료 상태 복원");

        check(loadedAssignment.getMemo()
                        .equals("코드 제출\n결과보고서 작성"),
                "줄바꿈이 포함된 메모 복원");

        check(loadedStudy.getMemo()
                        .equals("기출문제 풀이\t진행률 50%"),
                "탭 및 퍼센트 기호 복원");

        check(loadedManager.getSchedulesByDate(date)
                        .get(0).getId() == study.getId(),
                "불러온 후 종일 일정 우선 정렬");

        // 파일을 불러온 후 새로운 일정 ID 검증
        Schedule newSchedule = loadedManager.createSchedule(
                "새로운 일정", date,
                Category.PERSONAL, TimeType.ALL_DAY,
                null, null, "");

        check(newSchedule.getId() == 5,
                "다음 일정 ID 정상 생성");

        // 삭제 및 완료 상태 변경 후 다시 저장
        loadedManager.removeSchedule(assignment.getId());
        loadedManager.setCompleted(exam.getId(), true);

        fileManager.save(loadedManager);

        ScheduleManager reloadedManager = fileManager.load();

        check(reloadedManager.getAllSchedules()
                        .stream()
                        .noneMatch(s -> s.getId() == assignment.getId()),
                "삭제된 일정 저장");

        check(reloadedManager.findById(exam.getId()).isCompleted(),
                "변경된 완료 상태 저장");

        check(reloadedManager.getTotalCount() == 4,
                "기존 파일 덮어쓰기");

        // 저장 파일이 없는 경우
        Path emptyPath = Path.of("data/missing-file-test.txt");
        Files.deleteIfExists(emptyPath);

        FileManager emptyFileManager =
                new FileManager(emptyPath.toString());

        check(emptyFileManager.load().getTotalCount() == 0,
                "파일이 없을 때 빈 일정 반환");

        // 잘못된 파일 형식에 대한 예외 처리 검증
        Path invalidPath = Path.of("data/invalid-file-test.txt");

        Files.writeString(
                invalidPath, "INVALID-DATA",
                StandardCharsets.UTF_8);

        FileManager invalidFileManager =
                new FileManager(invalidPath.toString());

        boolean errorDetected = false;

        try {
            invalidFileManager.load();

        } catch (IOException e) {
            errorDetected = true;
            System.out.println("오류 확인: " + e.getMessage());

        } finally {
            Files.deleteIfExists(invalidPath);
        }

        check(errorDetected, "잘못된 파일 형식 예외 처리");

        System.out.println("\n모든 파일 입출력 테스트 통과!");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("[FAIL] " + message);
        }

        System.out.println("[PASS] " + message);
    }
}
