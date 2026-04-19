import java.sql.*;
import java.util.*;

public class EvaluationModule {
    public static void evaluate(Scanner sc) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null)
                return;

            // Show submissions
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM Submission");

            System.out.println("Submissions:");
            while (rs.next()) {
                System.out.println(
                        "Submission ID: " + rs.getInt("submission_id") +
                                ", Assignment ID: " + rs.getInt("assignment_id") +
                                ", Student ID: " + rs.getInt("student_id") +
                                ", Content: " + rs.getString("content"));
            }

            // Give marks
            System.out.print("Enter Submission ID: ");
            int sid = sc.nextInt();

            System.out.print("Enter Marks: ");
            int marks = sc.nextInt();

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE Submission SET marks=? WHERE submission_id=?");

            ps.setInt(1, marks);
            ps.setInt(2, sid);

            ps.executeUpdate();

            System.out.println("Marks updated!");
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
