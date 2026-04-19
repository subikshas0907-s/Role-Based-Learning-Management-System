import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class CreateClassServlet extends HttpServlet {

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String name = req.getParameter("classname");
        String code = "CLS" + (int) (Math.random() * 1000);

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        HttpSession session = req.getSession();
        Integer teacherId = (Integer) session.getAttribute("userId");

        if (teacherId == null) {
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
                    "INSERT INTO Class(class_name, teacher_id, class_code) VALUES(?,?,?)");

            ps.setString(1, name);
            ps.setInt(2, teacherId);
            ps.setString(3, code);

            ps.executeUpdate();

            out.println("<html><head><title>Class Created</title>");
            out.println(
                    "<style>body { font-family: Arial, sans-serif; text-align: center; padding-top: 50px; background-color: #f4f4f4; }");
            out.println(
                    ".message { background: white; padding: 2rem; border-radius: 8px; display: inline-block; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }</style></head><body>");
            out.println("<div class='message'>");
            out.println("<h2 style='color: #28a745;'>Class Created Successfully!</h2>");
            out.println("<h3>Class Code: <span style='color: #007bff;'>" + code + "</span></h3>");
            out.println("<p><a href='teacher.html'>Back to Dashboard</a></p>");
            out.println("</div></body></html>");

            con.close();

        } catch (Exception e) {
            out.println("<h2>Error: " + e.getMessage() + "</h2>");
            e.printStackTrace(out);
        }
    }
}
