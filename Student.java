/**
 * Student.java
 * Represents a student record with encapsulation (OOP principle).
 */
public class Student {
    private String studentId;
    private String name;
    private String subject;
    private double grade;

    // Constructor
    public Student(String studentId, String name, String subject, double grade) {
        this.studentId = studentId;
        this.name = name;
        this.subject = subject;
        this.grade = grade;
    }

    // Getters
    public String getStudentId() { return studentId; }
    public String getName()      { return name; }
    public String getSubject()   { return subject; }
    public double getGrade()     { return grade; }

    // Setters
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setName(String name)           { this.name = name; }
    public void setSubject(String subject)     { this.subject = subject; }
    public void setGrade(double grade)         { this.grade = grade; }

    /**
     * Returns the letter grade equivalent.
     * Demonstrates method overriding potential (polymorphism).
     */
    public String getLetterGrade() {
        if (grade >= 90) return "A";
        else if (grade >= 80) return "B";
        else if (grade >= 70) return "C";
        else if (grade >= 60) return "D";
        else return "F";
    }

    /**
     * Converts the student record to CSV format for file storage.
     */
    public String toCsv() {
        return studentId + "," + name + "," + subject + "," + grade;
    }

    /**
     * Parses a CSV line into a Student object.
     */
    public static Student fromCsv(String csvLine) {
        String[] parts = csvLine.split(",", 4);
        if (parts.length != 4) return null;
        try {
            return new Student(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                Double.parseDouble(parts[3].trim())
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Subject: %s | Grade: %.2f (%s)",
                studentId, name, subject, grade, getLetterGrade());
    }
}
