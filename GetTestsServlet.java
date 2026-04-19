import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class GetTestsServlet extends HttpServlet {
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
                    "SELECT t.test_id, t.test_name, t.start_time, t.end_time, NOW() as current_server_time FROM Test t "
                            +
                            "JOIN Enrollment e ON t.class_id = e.class_id " +
                            "WHERE e.student_id = ?");
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            while (rs.next()) {
                if (!first)
                    json.append(",");
                json.append("{")
                        .append("\"id\":").append(rs.getInt("test_id")).append(",")
                        .append("\"title\":\"").append(rs.getString("test_name")).append("\",")
                        .append("\"start_time\":\"").append(rs.getString("start_time")).append("\",")
                        .append("\"end_time\":\"").append(rs.getString("end_time")).append("\",")
                        .append("\"server_time\":\"").append(rs.getString("current_server_time")).append("\"")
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
