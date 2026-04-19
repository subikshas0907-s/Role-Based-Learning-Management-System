import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;

@WebServlet("/getResults")
public class GetResultsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String roll = req.getParameter("roll");
        res.setContentType("application/json");
        PrintWriter out = res.getWriter();

        if (roll == null) {
            out.print("[]");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT t.test_name, a.status, a.marks " +
                            "FROM student_test_attempt a " +
                            "JOIN Test t ON a.test_id = t.test_id " +
                            "WHERE a.roll_no = ?");
            ps.setString(1, roll);
            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            while (rs.next()) {
                if (!first)
                    json.append(",");
                json.append("{")
                        .append("\"test_name\":\"").append(rs.getString("test_name")).append("\",")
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
