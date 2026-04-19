import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.*;

@WebServlet("/evaluateAttempt")
public class EvaluateAttemptServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String attemptIdStr = req.getParameter("attempt_id");
        res.setContentType("text/plain");
        PrintWriter out = res.getWriter();

        if (attemptIdStr == null) {
            out.print("❌ Missing Attempt ID");
            return;
        }

        try {
            int attemptId = Integer.parseInt(attemptIdStr);
            Connection con = DBConnection.getConnection();

            // 1. Fetch student answers and compare with correct options
            PreparedStatement ps = con.prepareStatement(
                    "SELECT a.selected_option_id, o.is_correct " +
                            "FROM student_answers a " +
                            "JOIN MCQ_Option o ON a.selected_option_id = o.option_id " +
                            "WHERE a.attempt_id = ?");
            ps.setInt(1, attemptId);
            ResultSet rs = ps.executeQuery();

            int score = 0;
            while (rs.next()) {
                if (rs.getBoolean("is_correct")) {
                    score++;
                }
            }

            // 2. Update the attempt with marks and status
            PreparedStatement psUpdate = con.prepareStatement(
                    "UPDATE student_test_attempt SET marks = ?, status = 'EVALUATED' WHERE attempt_id = ?");
            psUpdate.setInt(1, score);
            psUpdate.setInt(2, attemptId);
            psUpdate.executeUpdate();

            out.print("✅ Evaluation complete! Score: " + score);
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            out.print("❌ Error evaluating attempt: " + e.getMessage());
        }
    }
}
