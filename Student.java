import java.sql.*;
import java.util.*;

public class Student {
    public static void menu(int studentId, Scanner sc) {
        System.out.println("1. Join Class");
        System.out.println("2. Submit Assignment");
        System.out.println("3. View Result");
        int choice = sc.nextInt();

        if (choice == 1) {
            joinClass(studentId, sc);
        } else if (choice == 2) {
            SubmissionModule.submitAssignment(studentId, sc);
        } else if (choice == 3) {
            viewResult(studentId);
        }
    }

    static void viewResult(int studentId) {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null)
                return;

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM Submission WHERE student_id=?");

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            System.out.println("Your Results:");
            while (rs.next()) {
                System.out.println(
                        "Assignment ID: " + rs.getInt("assignment_id") +
                                ", Marks: " + rs.getInt("marks"));
            }
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    static void joinClass(int studentId, Scanner sc) {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("Enter Class Code: ");
            String code = sc.next();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT class_id FROM Class WHERE class_code=?");
            ps.setString(1, code);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int classId = rs.getInt("class_id");

                PreparedStatement insert = con.prepareStatement(
                        "INSERT INTO Enrollment(student_id, class_id) VALUES(?,?)");

                insert.setInt(1, studentId);
                insert.setInt(2, classId);

                insert.executeUpdate();

                System.out.println("Joined class successfully!");

            } else {
                System.out.println("Invalid class code");
            }
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
