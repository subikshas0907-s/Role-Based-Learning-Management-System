import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class GetAssignmentsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Integer studentId = (Integer) session.getAttribute("userId");

        res.setContentType("application/json");
        PrintWriter out = res.getWriter();

        if (studentId == null) {
            out.print("[]");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT a.assignment_id, a.title, a.description FROM Assignment a " +
                            "JOIN Enrollment e ON a.class_id = e.class_id " +
                            "WHERE e.student_id = ?");
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            while (rs.next()) {
                if (!first)
                    json.append(",");
                json.append("{")
                        .append("\"id\":").append(rs.getInt("assignment_id")).append(",")
                        .append("\"title\":\"").append(rs.getString("title")).append("\",")
                        .append("\"description\":\"").append(rs.getString("description")).append("\"")
                        .append("}");
                first = false;
            }
            json.append("]");
            out.print(json.toString());
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            out.print("[]");
        }
    }
}
