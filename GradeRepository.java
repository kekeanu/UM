import java.util.List;

/**
 * GradeRepository.java
 * Abstract interface defining core operations for grade data management.
 * Demonstrates ABSTRACTION (OOP principle).
 */
public interface GradeRepository {
    void addStudent(Student student) throws Exception;
    void updateStudent(String studentId, Student updated) throws Exception;
    void deleteStudent(String studentId) throws Exception;
    List<Student> getAllStudents() throws Exception;
    Student findById(String studentId) throws Exception;
}
