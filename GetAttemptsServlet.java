import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;

@WebServlet("/getAttempts")
public class GetAttemptsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String testId = req.getParameter("test_id");
        res.setContentType("application/json");
        PrintWriter out = res.getWriter();

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT attempt_id, student_name, roll_no, status, marks FROM student_test_attempt WHERE test_id = ?");
            ps.setInt(1, Integer.parseInt(testId));
            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            while (rs.next()) {
                if (!first)
                    json.append(",");
                json.append("{")
                        .append("\"id\":").append(rs.getInt("attempt_id")).append(",")
                        .append("\"name\":\"").append(rs.getString("student_name")).append("\",")
                        .append("\"roll\":\"").append(rs.getString("roll_no")).append("\",")
                        .append("\"status\":\"").append(rs.getString("status")).append("\",")
                        .append("\"marks\":").append(rs.getObject("marks") == null ? "null" : rs.getInt("marks"))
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
