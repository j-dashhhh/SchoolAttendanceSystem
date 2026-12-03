
package schoolattendance;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static final String DATABASE_DIR = "database";

    private static final String USER_FILE =
            DATABASE_DIR + "/users.txt";

    private static final String STUDENT_FILE =
            DATABASE_DIR + "/students.txt";

    private static final String ATTENDANCE_FILE =
            DATABASE_DIR + "/attendance.txt";

    // ==========================================
    // INITIALIZE DATABASE
    // ==========================================

    public static void initialize() {

        try {
            Files.createDirectories(Paths.get(DATABASE_DIR));

            createFile(USER_FILE);
            createFile(STUDENT_FILE);
            createFile(ATTENDANCE_FILE);

            // Default Admin account
            if (getUsers().isEmpty()) {
                addUser(new User(
                        "admin",
                        "admin123",
                        "ADMIN",
                        "System Administrator"
                ));

                addUser(new User(
                        "teacher",
                        "teacher123",
                        "TEACHER",
                        "Default Teacher"
                ));
            }

            System.out.println("Database initialized successfully.");

        } catch (IOException e) {
            e.printStackTrace();
            throw new IllegalStateException(
                    "Unable to initialize database.", e
            );
        }
    }

    private static void createFile(String filename)
            throws IOException {

        Path path = Paths.get(filename);

        if (Files.notExists(path)) {
            Files.createFile(path);
        }
    }

    // ==========================================
    // VALIDATION AND FILE HELPERS
    // ==========================================

    private static String safe(String value) {

        if (value == null) {
            throw new IllegalArgumentException(
                    "Fields cannot be null."
            );
        }

        if (value.contains("|") ||
                value.contains("\n") ||
                value.contains("\r")) {

            throw new IllegalArgumentException(
                    "The characters | and new lines are not allowed."
            );
        }

        return value.trim();
    }

    private static ArrayList<String[]> loadRecords(
            String filename, int expectedFields) {

        ArrayList<String[]> records = new ArrayList<>();

        try {
            List<String> lines = Files.readAllLines(
                    Paths.get(filename),
                    StandardCharsets.UTF_8
            );

            for (String line : lines) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length == expectedFields) {
                    records.add(data);
                } else {
                    System.err.println(
                            "Invalid record skipped in " + filename
                    );
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return records;
    }

    private static void saveRecord(
            String filename, String[] data) {

        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(filename),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writer.write(String.join("|", data));
            writer.newLine();

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save record.", e
            );
        }
    }

    private static void rewriteFile(
            String filename,
            ArrayList<String[]> records) {

        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(filename),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            for (String[] record : records) {
                writer.write(String.join("|", record));
                writer.newLine();
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to update database file.", e
            );
        }
    }

    // ==========================================
    // USER MANAGEMENT
    // ==========================================

    public static ArrayList<User> getUsers() {

        ArrayList<User> users = new ArrayList<>();

        for (String[] data : loadRecords(USER_FILE, 4)) {

            users.add(new User(
                    data[0],
                    data[1],
                    data[2],
                    data[3]
            ));
        }

        return users;
    }

    public static boolean addUser(User user) {

        if (user == null) {
            return false;
        }

        String username = safe(user.getUsername());
        String password = safe(user.getPassword());
        String role = safe(user.getRole()).toUpperCase();
        String fullName = safe(user.getFullName());

        if (username.isEmpty() || password.isEmpty()
                || fullName.isEmpty()) {
            return false;
        }

        if (!role.equals("ADMIN") &&
                !role.equals("TEACHER")) {
            return false;
        }

        for (User existing : getUsers()) {
            if (existing.getUsername()
                    .equalsIgnoreCase(username)) {
                return false;
            }
        }

        saveRecord(USER_FILE, new String[]{
                username, password, role, fullName
        });

        return true;
    }

    public static User authenticate(
            String username, String password) {

        if (username == null || password == null) {
            return null;
        }

        for (User user : getUsers()) {

            if (user.getUsername().equalsIgnoreCase(username.trim())
                    && user.getPassword().equals(password)) {

                return user;
            }
        }

        return null;
    }

    public static boolean deleteUser(String username) {

        if (username == null) {
            return false;
        }

        ArrayList<String[]> records =
                loadRecords(USER_FILE, 4);

        boolean removed = records.removeIf(
                data -> data[0].equalsIgnoreCase(username.trim())
        );

        if (removed) {
            rewriteFile(USER_FILE, records);
        }

        return removed;
    }

    // ==========================================
    // STUDENT MANAGEMENT
    // ==========================================

    public static ArrayList<Student> getStudents() {

        ArrayList<Student> students = new ArrayList<>();

        for (String[] data :
                loadRecords(STUDENT_FILE, 6)) {

            students.add(new Student(
                    data[0],
                    data[1],
                    data[2],
                    data[3],
                    data[4],
                    data[5]
            ));
        }

        return students;
    }

    public static boolean addStudent(Student student) {

        if (student == null) {
            return false;
        }

        String id = safe(student.getId());
        String name = safe(student.getName());

        if (id.isEmpty() || name.isEmpty()) {
            return false;
        }

        for (Student existing : getStudents()) {
            if (existing.getId().equalsIgnoreCase(id)) {
                return false;
            }
        }

        saveRecord(STUDENT_FILE, new String[]{
                id,
                name,
                safe(student.getGrade()),
                safe(student.getSection()),
                safe(student.getGender()),
                safe(student.getContact())
        });

        return true;
    }

    public static Student findStudent(String studentId) {

        if (studentId == null) {
            return null;
        }

        for (Student student : getStudents()) {

            if (student.getId().equalsIgnoreCase(studentId.trim())) {
                return student;
            }
        }

        return null;
    }

    public static boolean updateStudent(Student updatedStudent) {

        if (updatedStudent == null) {
            return false;
        }

        String id = safe(updatedStudent.getId());

        ArrayList<String[]> records =
                loadRecords(STUDENT_FILE, 6);

        boolean found = false;

        for (String[] data : records) {

            if (data[0].equalsIgnoreCase(id)) {

                data[1] = safe(updatedStudent.getName());
                data[2] = safe(updatedStudent.getGrade());
                data[3] = safe(updatedStudent.getSection());
                data[4] = safe(updatedStudent.getGender());
                data[5] = safe(updatedStudent.getContact());

                found = true;
                break;
            }
        }

        if (found) {
            rewriteFile(STUDENT_FILE, records);
        }

        return found;
    }

    public static boolean deleteStudent(String studentId) {

        if (studentId == null) {
            return false;
        }

        String id = studentId.trim();

        ArrayList<String[]> records =
                loadRecords(STUDENT_FILE, 6);

        boolean removed = records.removeIf(
                data -> data[0].equalsIgnoreCase(id)
        );

        if (removed) {
            rewriteFile(STUDENT_FILE, records);

            // Also remove the student's attendance history.
            ArrayList<String[]> attendance =
                    loadRecords(ATTENDANCE_FILE, 6);

            attendance.removeIf(
                    data -> data[0].equalsIgnoreCase(id)
            );

            rewriteFile(ATTENDANCE_FILE, attendance);
        }

        return removed;
    }

    // ==========================================
    // ATTENDANCE MANAGEMENT
    // ==========================================

    public static ArrayList<AttendanceRecord> getAttendance() {

        ArrayList<AttendanceRecord> attendance =
                new ArrayList<>();

        for (String[] data :
                loadRecords(ATTENDANCE_FILE, 6)) {

            attendance.add(new AttendanceRecord(
                    data[0],
                    data[1],
                    data[2],
                    data[3],
                    data[4],
                    data[5]
            ));
        }

        return attendance;
    }

    public static boolean addAttendance(
            AttendanceRecord record) {

        if (record == null) {
            return false;
        }

        String studentId = safe(record.getStudentId());
        String date = safe(record.getDate());
        String status = safe(record.getStatus()).toUpperCase();

        if (findStudent(studentId) == null) {
            return false;
        }

        if (!status.equals("PRESENT")
                && !status.equals("ABSENT")
                && !status.equals("LATE")
                && !status.equals("EXCUSED")) {
            return false;
        }

        // Prevent duplicate attendance for the same student/date.
        if (findAttendance(studentId, date) != null) {
            return false;
        }

        saveRecord(ATTENDANCE_FILE, new String[]{
                studentId,
                date,
                status,
                safe(record.getTimeIn()),
                safe(record.getRemarks()),
                safe(record.getMarkedBy())
        });

        return true;
    }

    public static AttendanceRecord findAttendance(
            String studentId, String date) {

        if (studentId == null || date == null) {
            return null;
        }

        for (AttendanceRecord record : getAttendance()) {

            if (record.getStudentId()
                    .equalsIgnoreCase(studentId.trim())
                    && record.getDate().equals(date.trim())) {

                return record;
            }
        }

        return null;
    }

    public static boolean updateAttendance(
            AttendanceRecord updatedRecord) {

        if (updatedRecord == null) {
            return false;
        }

        String studentId = safe(updatedRecord.getStudentId());
        String date = safe(updatedRecord.getDate());
        String status = safe(updatedRecord.getStatus()).toUpperCase();

        if (!status.equals("PRESENT")
                && !status.equals("ABSENT")
                && !status.equals("LATE")
                && !status.equals("EXCUSED")) {
            return false;
        }

        ArrayList<String[]> records =
                loadRecords(ATTENDANCE_FILE, 6);

        boolean found = false;

        for (String[] data : records) {

            if (data[0].equalsIgnoreCase(studentId)
                    && data[1].equals(date)) {

                data[2] = status;
                data[3] = safe(updatedRecord.getTimeIn());
                data[4] = safe(updatedRecord.getRemarks());
                data[5] = safe(updatedRecord.getMarkedBy());

                found = true;
                break;
            }
        }

        if (found) {
            rewriteFile(ATTENDANCE_FILE, records);
        }

        return found;
    }

    public static boolean deleteAttendance(
            String studentId, String date) {

        if (studentId == null || date == null) {
            return false;
        }

        ArrayList<String[]> records =
                loadRecords(ATTENDANCE_FILE, 6);

        boolean removed = records.removeIf(
                data -> data[0].equalsIgnoreCase(studentId.trim())
                        && data[1].equals(date.trim())
        );

        if (removed) {
            rewriteFile(ATTENDANCE_FILE, records);
        }

        return removed;
    }

    // ==========================================
    // ATTENDANCE STATISTICS
    // ==========================================

    public static int getTotalStudents() {
        return getStudents().size();
    }

    public static int countAttendance(
            String date, String status) {

        int count = 0;

        for (AttendanceRecord record : getAttendance()) {

            if (record.getDate().equals(date)
                    && record.getStatus().equalsIgnoreCase(status)) {
                count++;
            }
        }

        return count;
    }

    public static int getPresentCount(String date) {
        return countAttendance(date, "PRESENT");
    }

    public static int getAbsentCount(String date) {
        return countAttendance(date, "ABSENT");
    }

    public static int getLateCount(String date) {
        return countAttendance(date, "LATE");
    }

    public static int getExcusedCount(String date) {
        return countAttendance(date, "EXCUSED");
    }
}
