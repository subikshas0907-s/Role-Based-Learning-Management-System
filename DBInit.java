import java.sql.*;

public class DBInit {
        public static void main(String[] args) {
                try {
                        Connection con = DBConnection.getConnection();
                        if (con == null) {
                                System.out.println("Failed to connect to MySQL.");
                                return;
                        }
                        Statement stmt = con.createStatement();

                        // Disable foreign key checks for a clean reset
                        stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 0");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Result");
                        stmt.executeUpdate("DROP TABLE IF EXISTS student_answers");
                        stmt.executeUpdate("DROP TABLE IF EXISTS student_test_attempt");
                        stmt.executeUpdate("DROP TABLE IF EXISTS MCQ_Option");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Question");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Test");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Submission");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Enrollment");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Assignment");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Class");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Student");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Teacher");
                        stmt.executeUpdate("DROP TABLE IF EXISTS Users");
                        stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 1");

                        // Create Users table with user_id
                        String createUsersSQL = "CREATE TABLE Users (" +
                                        "user_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "name VARCHAR(100), " +
                                        "email VARCHAR(100) UNIQUE, " +
                                        "password VARCHAR(100), " +
                                        "role VARCHAR(20)" +
                                        ")";
                        stmt.executeUpdate(createUsersSQL);
                        System.out.println("Users table created with user_id.");

                        // Create Student table
                        String createStudentSQL = "CREATE TABLE Student (" +
                                        "student_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "name VARCHAR(100), " +
                                        "email VARCHAR(100) UNIQUE, " +
                                        "password VARCHAR(100), " +
                                        "department VARCHAR(100)" +
                                        ")";
                        stmt.executeUpdate(createStudentSQL);
                        System.out.println("Student table created.");

                        // Create Teacher table
                        String createTeacherSQL = "CREATE TABLE Teacher (" +
                                        "teacher_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "name VARCHAR(100), " +
                                        "email VARCHAR(100) UNIQUE, " +
                                        "password VARCHAR(100), " +
                                        "subject VARCHAR(100)" +
                                        ")";
                        stmt.executeUpdate(createTeacherSQL);
                        System.out.println("Teacher table created.");

                        // Create Class table
                        String createClassSQL = "CREATE TABLE Class (" +
                                        "class_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "class_name VARCHAR(100), " +
                                        "teacher_id INT, " +
                                        "class_code VARCHAR(20) UNIQUE, " +
                                        "FOREIGN KEY (teacher_id) REFERENCES Teacher(teacher_id)" +
                                        ")";
                        stmt.executeUpdate(createClassSQL);
                        System.out.println("Class table created.");

                        // Create Enrollment table
                        String createEnrollmentSQL = "CREATE TABLE Enrollment (" +
                                        "enrollment_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "student_id INT, " +
                                        "class_id INT, " +
                                        "FOREIGN KEY (student_id) REFERENCES Student(student_id), " +
                                        "FOREIGN KEY (class_id) REFERENCES Class(class_id)" +
                                        ")";
                        stmt.executeUpdate(createEnrollmentSQL);
                        System.out.println("Enrollment table created.");

                        // Create Assignment table
                        String createAssignmentSQL = "CREATE TABLE Assignment (" +
                                        "assignment_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "class_id INT, " +
                                        "title VARCHAR(100), " +
                                        "description TEXT, " +
                                        "FOREIGN KEY (class_id) REFERENCES Class(class_id)" +
                                        ")";
                        stmt.executeUpdate(createAssignmentSQL);
                        System.out.println("Assignment table created.");

                        // Create Submission table
                        String createSubmissionSQL = "CREATE TABLE Submission (" +
                                        "submission_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "assignment_id INT, " +
                                        "student_id INT, " +
                                        "content TEXT, " +
                                        "marks INT, " +
                                        "FOREIGN KEY (assignment_id) REFERENCES Assignment(assignment_id), " +
                                        "FOREIGN KEY (student_id) REFERENCES Student(student_id)" +
                                        ")";
                        stmt.executeUpdate(createSubmissionSQL);
                        System.out.println("Submission table created with marks column.");

                        // Create Test table
                        String createTestSQL = "CREATE TABLE Test (" +
                                        "test_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "class_id INT, " +
                                        "test_name VARCHAR(100), " +
                                        "start_time DATETIME, " +
                                        "end_time DATETIME, " +
                                        "FOREIGN KEY (class_id) REFERENCES Class(class_id)" +
                                        ")";
                        stmt.executeUpdate(createTestSQL);
                        System.out.println("Test table created with times and test_name.");

                        // Create Question table
                        String createQuestionSQL = "CREATE TABLE Question (" +
                                        "question_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "test_id INT, " +
                                        "question_text TEXT, " +
                                        "FOREIGN KEY (test_id) REFERENCES Test(test_id)" +
                                        ")";
                        stmt.executeUpdate(createQuestionSQL);
                        System.out.println("Question table created.");

                        // Create MCQ_Option table
                        String createMCQOptionSQL = "CREATE TABLE MCQ_Option (" +
                                        "option_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "question_id INT, " +
                                        "option_text TEXT, " +
                                        "is_correct BOOLEAN, " +
                                        "FOREIGN KEY (question_id) REFERENCES Question(question_id)" +
                                        ")";
                        stmt.executeUpdate(createMCQOptionSQL);
                        System.out.println("MCQ_Option table created.");

                        // Create StudentAnswer table
                        String createStudentAnswerSQL = "CREATE TABLE StudentAnswer (" +
                                        "answer_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "student_id INT, " +
                                        "question_id INT, " +
                                        "chosen_option_id INT, " +
                                        "FOREIGN KEY (student_id) REFERENCES Student(student_id), " +
                                        "FOREIGN KEY (question_id) REFERENCES Question(question_id), " +
                                        "FOREIGN KEY (chosen_option_id) REFERENCES MCQ_Option(option_id)" +
                                        ")";
                        stmt.executeUpdate(createStudentAnswerSQL);
                        System.out.println("StudentAnswer table created.");

                        // Create student_test_attempt table
                        String createAttemptSQL = "CREATE TABLE student_test_attempt (" +
                                        "attempt_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "test_id INT, " +
                                        "student_id INT, " +
                                        "student_name VARCHAR(100), " +
                                        "roll_no VARCHAR(50), " +
                                        "status VARCHAR(20), " +
                                        "marks INT, " +
                                        "start_time DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                                        "end_time DATETIME, " +
                                        "FOREIGN KEY (test_id) REFERENCES Test(test_id), " +
                                        "FOREIGN KEY (student_id) REFERENCES Student(student_id)" +
                                        ")";
                        stmt.executeUpdate(createAttemptSQL);
                        System.out.println("student_test_attempt table created.");

                        // Create student_answers table
                        String createAnswersSQL = "CREATE TABLE student_answers (" +
                                        "answer_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "attempt_id INT, " +
                                        "question_id INT, " +
                                        "selected_option_id INT, " +
                                        "FOREIGN KEY (attempt_id) REFERENCES student_test_attempt(attempt_id), " +
                                        "FOREIGN KEY (question_id) REFERENCES Question(question_id), " +
                                        "FOREIGN KEY (selected_option_id) REFERENCES MCQ_Option(option_id)" +
                                        ")";
                        stmt.executeUpdate(createAnswersSQL);
                        System.out.println("student_answers table created.");

                        // Create Result table
                        String createResultSQL = "CREATE TABLE Result (" +
                                        "result_id INT AUTO_INCREMENT PRIMARY KEY, " +
                                        "test_id INT, " +
                                        "student_id INT, " +
                                        "score INT, " +
                                        "total INT, " +
                                        "FOREIGN KEY (test_id) REFERENCES Test(test_id), " +
                                        "FOREIGN KEY (student_id) REFERENCES Student(student_id)" +
                                        ")";
                        stmt.executeUpdate(createResultSQL);
                        System.out.println("Result table created.");

                        // Insert test data
                        String insertUsersSQL = "INSERT INTO Users(name,email,password,role) VALUES " +
                                        "('Admin','admin@gmail.com','admin','admin')";
                        stmt.executeUpdate(insertUsersSQL);

                        String insertStudentSQL = "INSERT INTO Student(name,email,password,department) VALUES " +
                                        "('Ron','ron@gmail.com','123','Computer Science')";
                        stmt.executeUpdate(insertStudentSQL);

                        String insertTeacherSQL = "INSERT INTO Teacher(name,email,password,subject) VALUES " +
                                        "('Hermione','hermione@gmail.com','123','Mathematics')";
                        stmt.executeUpdate(insertTeacherSQL);

                        System.out.println("Test data inserted into Users, Student, and Teacher tables.");

                        con.close();
                } catch (Exception e) {
                        System.out.println(e);
                }
        }
}
