package storage;

import manager.ScheduleManager;
import model.Category;
import model.Schedule;
import model.TimeType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;

public class FileManager {

    private final Path filePath;
    private static final String VERSION = "DAYLINE-1";

    public FileManager(String filePath) {
        this.filePath = Path.of(filePath);
    }

    // 일정 파일 저장
    public void save(ScheduleManager manager) throws IOException {
        Path target = filePath.toAbsolutePath();
        Path parent = target.getParent();

        Files.createDirectories(parent);

        // 저장 중 오류로 기존 파일이 손상되는 것을 방지
        Path tempFile = Files.createTempFile(parent, "dayline-", ".tmp");

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    tempFile, StandardCharsets.UTF_8)) {

                writer.write(VERSION);
                writer.newLine();

                for (Schedule schedule : manager.getAllSchedules()) {
                    writer.write(serialize(schedule));
                    writer.newLine();
                }
            }

            // 임시 파일 저장이 완료되면 기존 파일 교체
            try {
                Files.move(tempFile, target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);

            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, target,
                        StandardCopyOption.REPLACE_EXISTING);
            }

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    // 저장된 일정 불러오기
    public ScheduleManager load() throws IOException {
        ScheduleManager manager = new ScheduleManager();

        try (BufferedReader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            String version = reader.readLine();

            if (!VERSION.equals(version)) {
                throw new IOException("지원하지 않는 파일 형식입니다.");
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    Schedule schedule = deserialize(line);
                    manager.addSchedule(schedule);

                } catch (RuntimeException e) {
                    throw new IOException(
                            lineNumber + "번째 줄의 일정 데이터가 올바르지 않습니다.", e);
                }
            }

        } catch (NoSuchFileException e) {
            // 처음 실행하여 저장 파일이 없는 경우
            return manager;
        }

        return manager;
    }

    // 일정 객체를 탭으로 구분된 문자열로 변환
    private String serialize(Schedule schedule) {
        return String.join("\t",
                String.valueOf(schedule.getId()),
                encode(schedule.getTitle()),
                schedule.getDate().toString(),
                schedule.getCategory().name(),
                schedule.getTimeType().name(),
                formatTime(schedule.getStartTime()),
                formatTime(schedule.getEndTime()),
                encode(schedule.getMemo()),
                String.valueOf(schedule.isCompleted()));
    }

    // 저장된 문자열을 일정 객체로 복원
    private Schedule deserialize(String line) {
        String[] fields = line.split("\t", -1);

        if (fields.length != 9) {
            throw new IllegalArgumentException(
                    "일정 데이터 항목이 올바르지 않습니다.");
        }

        int id = Integer.parseInt(fields[0]);
        String title = decode(fields[1]);
        LocalDate date = LocalDate.parse(fields[2]);
        Category category = Category.valueOf(fields[3]);
        TimeType timeType = TimeType.valueOf(fields[4]);
        LocalTime startTime = parseTime(fields[5]);
        LocalTime endTime = parseTime(fields[6]);
        String memo = decode(fields[7]);
        boolean completed = parseBoolean(fields[8]);

        return new Schedule(
                id, title, date, category, timeType,
                startTime, endTime, memo, completed);
    }

    private String formatTime(LocalTime time) {
        return time == null ? "" : time.toString();
    }

    private LocalTime parseTime(String value) {
        if (value.isEmpty()) {
            return null;
        }

        return LocalTime.parse(value);
    }

    // 잘못된 완료 상태가 불러와지는 것을 방지
    private boolean parseBoolean(String value) {
        if ("true".equals(value)) {
            return true;
        }

        if ("false".equals(value)) {
            return false;
        }

        throw new IllegalArgumentException(
                "완료 상태가 올바르지 않습니다.");
    }

    // 탭이나 줄바꿈이 파일의 데이터 구분에 영향을 주지 않도록 변환
    private String encode(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("%", "%25")
                .replace("\t", "%09")
                .replace("\n", "%0A")
                .replace("\r", "%0D");
    }

    // 다른 변환 문자와 충돌하지 않도록 %는 마지막에 복원
    private String decode(String value) {
        return value
                .replace("%09", "\t")
                .replace("%0A", "\n")
                .replace("%0D", "\r")
                .replace("%25", "%");
    }
}
