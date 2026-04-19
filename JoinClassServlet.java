import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class JoinClassServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String code = req.getParameter("code");

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        HttpSession session = req.getSession();
        Integer studentId = (Integer) session.getAttribute("userId");

        if (studentId == null) {
            out.println("<h2>Error: Session expired. Please login again.</h2>");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                out.println("<h2>Database Connection Error</h2>");
                return;
            }

            PreparedStatement ps = con.prepareStatement(
                    "SELECT class_id FROM Class WHERE class_code=?");
            ps.setString(1, code);

            ResultSet rs = ps.executeQuery();

            out.println("<html><head><title>Join Class Result</title>");
            out.println(
                    "<style>body { font-family: Arial, sans-serif; text-align: center; padding-top: 50px; background-color: #f4f4f4; }");
            out.println(
                    ".message { background: white; padding: 2rem; border-radius: 8px; display: inline-block; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }</style></head><body>");
            out.println("<div class='message'>");

            if (rs.next()) {
                int classId = rs.getInt("class_id");

                PreparedStatement enrollPs = con.prepareStatement(
                        "INSERT INTO Enrollment(student_id, class_id) VALUES(?,?)");
                enrollPs.setInt(1, studentId);
                enrollPs.setInt(2, classId);
                enrollPs.executeUpdate();

                out.println("<h2 style='color: #28a745;'>Joined class successfully!</h2>");
                out.println("<p>You are now enrolled in the class.</p>");
            } else {
                out.println("<h2 style='color: #dc3545;'>Invalid class code</h2>");
                out.println("<p>Please check the code and try again.</p>");
            }

            out.println("<p><a href='student.html'>Back to Dashboard</a></p>");
            out.println("</div></body></html>");
            con.close();

        } catch (Exception e) {
            out.println("<h2>Error: " + e.getMessage() + "</h2>");
            e.printStackTrace(out);
        }
    }
}
