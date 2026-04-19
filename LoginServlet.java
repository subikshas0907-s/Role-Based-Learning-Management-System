import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String requestedRole = req.getParameter("role");

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        try {
            Connection con = DBConnection.getConnection();
            String sql = "";

            if ("admin".equals(requestedRole)) {
                sql = "SELECT * FROM Users WHERE email=? AND password=? AND role='admin'";
            } else if ("teacher".equals(requestedRole)) {
                sql = "SELECT * FROM Teacher WHERE email=? AND password=?";
            } else if ("student".equals(requestedRole)) {
                sql = "SELECT * FROM Student WHERE email=? AND password=?";
            }

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                HttpSession session = req.getSession();
                int userId = -1;
                if ("teacher".equals(requestedRole)) {
                    userId = rs.getInt("teacher_id");
                } else if ("student".equals(requestedRole)) {
                    userId = rs.getInt("student_id");
                } else {
                    userId = rs.getInt("user_id");
                }

                session.setAttribute("userId", userId);
                session.setAttribute("role", requestedRole);

                if ("admin".equals(requestedRole)) {
                    res.sendRedirect("adminDashboard.html");
                } else if ("teacher".equals(requestedRole)) {
                    res.sendRedirect("teacher.html");
                } else if ("student".equals(requestedRole)) {
                    res.sendRedirect("student.html");
                }
            } else {
                out.println(
                        "<html><head><title>Login Result</title><link rel='stylesheet' href='style.css'></head><body>");
                out.println("<div class='container'><div class='card'>");
                out.println("<h2 style='color: #dc3545;'>Invalid Login</h2>");
                out.println("<p><a href='login.html'>Try Again</a></p>");
                out.println("</div></div></body></html>");
            }
            con.close();
        } catch (Exception e) {
            out.println("<h2>Error: " + e.getMessage() + "</h2>");
            e.printStackTrace(out);
        }

    }
}
