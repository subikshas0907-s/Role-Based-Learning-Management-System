import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.*;

public class SubmitTestServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Integer attemptId = (Integer) session.getAttribute("attempt_id");
        try {
            Connection con = DBConnection.getConnection();

            Enumeration<String> params = req.getParameterNames();

            while (params.hasMoreElements()) {
                String name = params.nextElement();
                if (name.startsWith("q")) {
                    int questionId = Integer.parseInt(name.substring(1));
                    int chosenOptionId = Integer.parseInt(req.getParameter(name));

                    // Save answer into the new student_answers table
                    PreparedStatement psAnswer = con.prepareStatement(
                            "INSERT INTO student_answers(attempt_id, question_id, selected_option_id) VALUES (?, ?, ?)");
                    psAnswer.setInt(1, attemptId);
                    psAnswer.setInt(2, questionId);
                    psAnswer.setInt(3, chosenOptionId);
                    psAnswer.executeUpdate();
                }
            }

            // Update attempt status and end time
            PreparedStatement psUpdate = con.prepareStatement(
                    "UPDATE student_test_attempt SET status='SUBMITTED', end_time=NOW() WHERE attempt_id=?");
            psUpdate.setInt(1, attemptId);
            psUpdate.executeUpdate();

            // Clear attempt from session to prevent re-submission
            session.removeAttribute("attemptId");

            con.close();
            res.getWriter().print("Success");
        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(500);
            res.getWriter().print("Error: " + e.getMessage());
        }
    }
}
