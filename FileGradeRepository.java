import java.io.*;
import java.util.*;

/**
 * FileGradeRepository.java
 * Implements GradeRepository using a text file (grades.txt) for persistence.
 * Demonstrates ABSTRACTION (implements interface) and FILE HANDLING.
 */
public class FileGradeRepository implements GradeRepository {

    private static final String FILE_NAME = "grades.txt";

    // -------------------------------------------------------------------------
    // ADD
    // -------------------------------------------------------------------------
    @Override
    public void addStudent(Student student) throws Exception {
        // Check for duplicate ID
        if (findById(student.getStudentId()) != null) {
            throw new Exception("Student ID '" + student.getStudentId() + "' already exists.");
        }
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(FILE_NAME, true))) {
            writer.write(student.toCsv());
            writer.newLine();
        } catch (IOException e) {
            throw new Exception("File write error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // UPDATE
    // -------------------------------------------------------------------------
    @Override
    public void updateStudent(String studentId, Student updated) throws Exception {
        List<Student> students = getAllStudents();
        boolean found = false;
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getStudentId().equalsIgnoreCase(studentId)) {
                students.set(i, updated);
                found = true;
                break;
            }
        }
        if (!found) {
            throw new Exception("Student ID '" + studentId + "' not found.");
        }
        writeAll(students);
    }

    // -------------------------------------------------------------------------
    // DELETE
    // -------------------------------------------------------------------------
    @Override
    public void deleteStudent(String studentId) throws Exception {
        List<Student> students = getAllStudents();
        boolean removed = students.removeIf(
                s -> s.getStudentId().equalsIgnoreCase(studentId));
        if (!removed) {
            throw new Exception("Student ID '" + studentId + "' not found.");
        }
        writeAll(students);
    }

    // -------------------------------------------------------------------------
    // READ ALL
    // -------------------------------------------------------------------------
    @Override
    public List<Student> getAllStudents() throws Exception {
        List<Student> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return list;          // empty list if file missing

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty()) continue;
                Student s = Student.fromCsv(line);
                if (s == null) {
                    throw new Exception("Corrupted data on line " + lineNum
                            + " in grades.txt.");
                }
                list.add(s);
            }
        } catch (IOException e) {
            throw new Exception("File read error: " + e.getMessage());
        }
        return list;
    }

    // -------------------------------------------------------------------------
    // FIND BY ID
    // -------------------------------------------------------------------------
    @Override
    public Student findById(String studentId) throws Exception {
        for (Student s : getAllStudents()) {
            if (s.getStudentId().equalsIgnoreCase(studentId)) return s;
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // PRIVATE HELPER – rewrite the entire file
    // -------------------------------------------------------------------------
    private void writeAll(List<Student> students) throws Exception {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, false))) {
            for (Student s : students) {
                writer.write(s.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new Exception("File write error: " + e.getMessage());
        }
    }
}
