import java.sql.*;
import java.util.*;

public class Teacher {
    public static void menu(int teacherId, Scanner sc) {
        System.out.println("1. Create Class");
        System.out.println("2. Add Assignment");
        System.out.println("3. Evaluate Submission");
        int choice = sc.nextInt();

        if (choice == 1) {
            createClass(teacherId, sc);
        } else if (choice == 2) {
            AssignmentModule.addAssignment(teacherId, sc);
        } else if (choice == 3) {
            EvaluationModule.evaluate(sc);
        }
    }

    static void createClass(int teacherId, Scanner sc) {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("Enter Class Name: ");
            String name = sc.next();

            String code = "CLS" + (int) (Math.random() * 1000);

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Class(class_name, teacher_id, class_code) VALUES(?,?,?)");

            ps.setString(1, name);
            ps.setInt(2, teacherId);
            ps.setString(3, code);

            ps.executeUpdate();

            System.out.println("Class Created!");
            System.out.println("Class Code: " + code);
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
