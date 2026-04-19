import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class AddStudentServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String department = req.getParameter("department");

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con
                    .prepareStatement("INSERT INTO Student(name, email, password, department) VALUES(?,?,?,?)");
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, department);

            int result = ps.executeUpdate();

            out.println("<html><head><title>Success</title><link rel='stylesheet' href='style.css'></head><body>");
            out.println("<div class='container'><div class='card'>");
            if (result > 0) {
                out.println("<h2 style='color: #2ecc71;'>Student Added Successfully!</h2>");
            } else {
                out.println("<h2 style='color: #e74c3c;'>Failed to Add Student</h2>");
            }
            out.println("<br><a href='adminDashboard.html'>Back to Dashboard</a>");
            out.println("</div></div></body></html>");

            con.close();
        } catch (Exception e) {
            out.println("<h2>Error: " + e.getMessage() + "</h2>");
            e.printStackTrace(out);
        }
    }
}
