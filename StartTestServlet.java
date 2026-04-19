import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class StartTestServlet extends HttpServlet {

    // Support POST for starting the exam with details
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String testIdStr = req.getParameter("test_id");
        String name = req.getParameter("name");
        String roll = req.getParameter("roll");

        HttpSession session = req.getSession();
        Integer studentId = (Integer) session.getAttribute("userId");

        try {
            Connection con = DBConnection.getConnection();
            int testId = Integer.parseInt(testIdStr);

            // 1. Time Check Security
            PreparedStatement psSecurity = con.prepareStatement(
                    "SELECT start_time, end_time, NOW() as current_server_time FROM Test WHERE test_id=?");
            psSecurity.setInt(1, testId);
            ResultSet rsSecurity = psSecurity.executeQuery();

            if (rsSecurity.next()) {
                Timestamp start = rsSecurity.getTimestamp("start_time");
                Timestamp end = rsSecurity.getTimestamp("end_time");
                Timestamp now = rsSecurity.getTimestamp("current_server_time");

                if (start != null && end != null) {
                    if (now.before(start) || now.after(end)) {
                        res.getWriter().print("❌ Test not available (outside time window)");
                        return;
                    }
                }
            }

            // 2. Record Attempt
            PreparedStatement psAttempt = con.prepareStatement(
                    "INSERT INTO student_test_attempt (test_id, student_id, student_name, roll_no, status) VALUES (?, ?, ?, ?, 'STARTED')",
                    Statement.RETURN_GENERATED_KEYS);
            psAttempt.setInt(1, testId);
            if (studentId != null)
                psAttempt.setInt(2, studentId);
            else
                psAttempt.setNull(2, java.sql.Types.INTEGER);
            psAttempt.setString(3, name);
            psAttempt.setString(4, roll);

            psAttempt.executeUpdate();

            ResultSet rsKeys = psAttempt.getGeneratedKeys();
            if (rsKeys.next()) {
                int attemptId = rsKeys.getInt(1);
                session.setAttribute("attempt_id", attemptId);
                session.setAttribute("student_name", name);
                session.setAttribute("roll_no", roll);
            }

            con.close();
            res.sendRedirect("test.html?test_id=" + testId);

        } catch (Exception e) {
            e.printStackTrace();
            res.getWriter().print("❌ Error starting test: " + e.getMessage());
        }
    }

    // Keep doGet for simple status checks if needed
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String testIdStr = req.getParameter("test_id");
        res.setContentType("text/plain");
        PrintWriter out = res.getWriter();

        try {
            int testId = Integer.parseInt(testIdStr);
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT start_time, end_time, NOW() as current_server_time FROM Test WHERE test_id=?");
            ps.setInt(1, testId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Timestamp start = rs.getTimestamp("start_time");
                Timestamp end = rs.getTimestamp("end_time");
                Timestamp now = rs.getTimestamp("current_server_time");

                if (start == null || end == null) {
                    out.print("OK");
                } else if (now.before(start)) {
                    out.print("❌ Test not started yet");
                } else if (now.after(end)) {
                    out.print("❌ Test has expired");
                } else {
                    out.print("OK");
                }
            } else {
                out.print("❌ Test not found");
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            out.print("❌ Error: " + e.getMessage());
        }
    }
}
