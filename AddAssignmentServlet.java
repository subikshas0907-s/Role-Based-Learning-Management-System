import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class AddAssignmentServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String classCode = req.getParameter("class_code");
        String title = req.getParameter("title");
        String desc = req.getParameter("desc");

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                out.println("<h2>Database Connection Error</h2>");
                return;
            }

            PreparedStatement psLookup = con.prepareStatement(
                    "SELECT class_id FROM Class WHERE class_code = ?");
            psLookup.setString(1, classCode);
            ResultSet rs = psLookup.executeQuery();

            int classId = 0;
            if (rs.next()) {
                classId = rs.getInt("class_id");
            } else {
                out.println("<h2 style='color: #dc3545;'>Error: Invalid Class Code!</h2>");
                out.println("<p><a href='teacher.html'>Back to Dashboard</a></p>");
                return;
            }

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Assignment(class_id, title, description) VALUES(?,?,?)");

            ps.setInt(1, classId);
            ps.setString(2, title);
            ps.setString(3, desc);

            ps.executeUpdate();

            out.println("<html><head><title>Assignment Added</title>");
            out.println(
                    "<style>body { font-family: Arial, sans-serif; text-align: center; padding-top: 50px; background-color: #f4f4f4; }");
            out.println(
                    ".message { background: white; padding: 2rem; border-radius: 8px; display: inline-block; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }</style></head><body>");
            out.println("<div class='message'>");
            out.println("<h2 style='color: #28a745;'>Assignment Added!</h2>");
            out.println("<p>The assignment has been posted to the class.</p>");
            out.println("<p><a href='teacher.html'>Back to Dashboard</a></p>");
            out.println("</div></body></html>");

            con.close();

        } catch (Exception e) {
            out.println("<h2>Error: " + e.getMessage() + "</h2>");
            e.printStackTrace(out);
        }
    }
}
