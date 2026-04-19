import java.sql.*;
import java.util.*;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("1. Login");
        try {
            int choice = sc.nextInt();
            if (choice == 1)
                login();
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
    }

    static void login() {
        System.out.print("Enter Email: ");
        String email = sc.next();

        System.out.print("Enter Password: ");
        String password = sc.next();

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                System.out.println("Database connection failed.");
                return;
            }

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM Users WHERE email=? AND password=?");

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");

                System.out.println("Login successful as " + role);

                if (role.equals("teacher")) {
                    Teacher.menu(rs.getInt("user_id"), sc);
                } else if (role.equals("student")) {
                    Student.menu(rs.getInt("user_id"), sc);
                } else {
                    System.out.println("Admin Dashboard");
                }

            } else {
                System.out.println("Invalid login");
            }
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
