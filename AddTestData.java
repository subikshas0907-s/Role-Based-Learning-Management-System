import java.sql.*;

public class AddTestData {
    public static void main(String[] args) {
        try {
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();

            // Insert Class
            stmt.executeUpdate(
                    "INSERT INTO Class(class_name, teacher_id, class_code) VALUES ('Computer Science 101', 1, 'CS101')");

            // Insert Enrollment for Ron (student_id 1)
            stmt.executeUpdate("INSERT INTO Enrollment(student_id, class_id) VALUES (1, 1)");

            // Insert Test
            stmt.executeUpdate("INSERT INTO Test(class_id, title) VALUES (1, 'Unit 1 Quiz')");

            // Insert Question 1
            PreparedStatement psQ1 = con.prepareStatement(
                    "INSERT INTO Question(test_id, question_text) VALUES (1, 'What is the complexity of binary search?')",
                    Statement.RETURN_GENERATED_KEYS);
            psQ1.executeUpdate();
            ResultSet rs1 = psQ1.getGeneratedKeys();
            if (rs1.next()) {
                int qId = rs1.getInt(1);
                stmt.executeUpdate("INSERT INTO MCQ_Option(question_id, option_text, is_correct) VALUES (" + qId
                        + ", 'O(n)', false)");
                stmt.executeUpdate("INSERT INTO MCQ_Option(question_id, option_text, is_correct) VALUES (" + qId
                        + ", 'O(log n)', true)");
                stmt.executeUpdate("INSERT INTO MCQ_Option(question_id, option_text, is_correct) VALUES (" + qId
                        + ", 'O(n^2)', false)");
                stmt.executeUpdate("INSERT INTO MCQ_Option(question_id, option_text, is_correct) VALUES (" + qId
                        + ", 'O(1)', false)");
            }

            // Insert Assignment
            stmt.executeUpdate(
                    "INSERT INTO Assignment(class_id, title, description) VALUES (1, 'Assignment 1', 'Write a short note on Java.')");

            con.close();
            System.out.println("Test data added!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
