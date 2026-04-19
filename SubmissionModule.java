import java.sql.*;
import java.util.*;

public class SubmissionModule {
    public static void submitAssignment(int studentId, Scanner sc) {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("Enter Assignment ID: ");
            int aid = sc.nextInt();

            System.out.print("Enter Your Answer: ");
            String content = sc.next();

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Submission(assignment_id, student_id, content) VALUES(?,?,?)");

            ps.setInt(1, aid);
            ps.setInt(2, studentId);
            ps.setString(3, content);

            ps.executeUpdate();

            System.out.println("Assignment submitted!");
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
