import java.sql.*;
import java.util.*;

public class AssignmentModule {
    // Teacher adds assignment
    public static void addAssignment(int teacherId, Scanner sc) {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("Enter Class ID: ");
            int classId = sc.nextInt();

            System.out.print("Enter Title: ");
            String title = sc.next();

            System.out.print("Enter Description: ");
            String desc = sc.next();

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Assignment(class_id, title, description) VALUES(?,?,?)");

            ps.setInt(1, classId);
            ps.setString(2, title);
            ps.setString(3, desc);

            ps.executeUpdate();

            System.out.println("Assignment added!");
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
