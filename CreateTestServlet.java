import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;

@WebServlet("/CreateTestServlet")
public class CreateTestServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                out.println("❌ Database connection error");
                return;
            }

            // 🔐 GET LOGGED-IN TEACHER
            HttpSession session = request.getSession();
            Integer teacherId = (Integer) session.getAttribute("userId");

            if (teacherId == null) {
                out.println("❌ Please log in first");
                return;
            }

            String classCode = request.getParameter("class_code");
            String testName = request.getParameter("test_name");
            String startTime = request.getParameter("start_time");
            String endTime = request.getParameter("end_time");

            // 🛑 VALIDATE TIME
            if (startTime == null || endTime == null || startTime.compareTo(endTime) >= 0) {
                out.println("❌ End time must be after start time");
                return;
            }

            // 🔍 CHECK CLASS BELONGS TO TEACHER
            // Note: DB table names are case-sensitive on some systems. LoginServlet uses
            // Class, Teacher.
            PreparedStatement ps = con.prepareStatement(
                    "SELECT class_id FROM Class WHERE class_code=? AND teacher_id=?");
            ps.setString(1, classCode);
            ps.setInt(2, teacherId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                out.println("❌ Invalid Class Code or Not Your Class");
                return;
            }

            int classId = rs.getInt("class_id");

            // ✅ INSERT TEST
            // Convert datetime-local format (YYYY-MM-DDTHH:MM) to MySQL DATETIME format
            String sqlStart = startTime.replace("T", " ") + ":00";
            String sqlEnd = endTime.replace("T", " ") + ":00";

            PreparedStatement insert = con.prepareStatement(
                    "INSERT INTO Test (class_id, test_name, start_time, end_time) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);

            insert.setInt(1, classId);
            insert.setString(2, testName);
            insert.setString(3, sqlStart);
            insert.setString(4, sqlEnd);

            insert.executeUpdate();

            // 🔥 GET GENERATED test_id
            ResultSet rsGenerated = insert.getGeneratedKeys();
            int testId = 0;
            if (rsGenerated.next()) {
                testId = rsGenerated.getInt(1);
                session.setAttribute("testId", testId); // Using camelCase for consistency with userId
            }

            out.println("<html><head><title>Success</title><link rel='stylesheet' href='style.css'></head><body>");
            out.println("<div class='container'><div class='card'>");
            out.println("<h2 style='color: #2ecc71;'>✅ Test Created Successfully</h2>");
            out.println("<p>Test ID: <strong>" + testId + "</strong></p>");
            out.println("<p>You can now add questions to this test.</p>");
            out.println("<br><a href='teacher.html'>Back to Dashboard</a>");
            out.println("</div></div></body></html>");

            con.close();
        } catch (Exception e) {
            e.printStackTrace(out);
            out.println("❌ Error creating test: " + e.getMessage());
        }
    }
}
