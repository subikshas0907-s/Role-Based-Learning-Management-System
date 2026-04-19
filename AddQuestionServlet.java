import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class AddQuestionServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Integer testId = (Integer) session.getAttribute("testId");

        String questionText = req.getParameter("question");
        String opt1 = req.getParameter("opt1");
        String opt2 = req.getParameter("opt2");
        String opt3 = req.getParameter("opt3");
        String opt4 = req.getParameter("opt4");
        String correctStr = req.getParameter("correct");

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        try {
            if (testId == null) {
                out.println("<h2>Error: No active test session. Please create a test first.</h2>");
                return;
            }

            Connection con = DBConnection.getConnection();

            // 1. Insert question
            PreparedStatement ps1 = con.prepareStatement(
                    "INSERT INTO Question(test_id, question_text) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps1.setInt(1, testId);
            ps1.setString(2, questionText);
            ps1.executeUpdate();

            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                int questionId = rs.getInt(1);

                // 2. Insert options
                String[] options = { opt1, opt2, opt3, opt4 };
                int correct = Integer.parseInt(correctStr);

                for (int i = 0; i < 4; i++) {
                    PreparedStatement ps2 = con.prepareStatement(
                            "INSERT INTO MCQ_Option(question_id, option_text, is_correct) VALUES (?, ?, ?)");
                    ps2.setInt(1, questionId);
                    ps2.setString(2, options[i]);
                    ps2.setBoolean(3, (i + 1) == correct);
                    ps2.executeUpdate();
                }

                out.println("<html><head><title>Success</title><link rel='stylesheet' href='style.css'></head><body>");
                out.println("<div class='container'><div class='card'>");
                out.println("<h2 style='color: #2ecc71;'>Question Added Successfully!</h2>");
                out.println("<br><a href='teacher.html'>Back to Dashboard</a>");
                out.println("</div></div></body></html>");
            } else {
                out.println("<h2>Failed to retrieve Question ID</h2>");
            }

            con.close();
        } catch (Exception e) {
            out.println("<h2>Error: " + e.getMessage() + "</h2>");
            e.printStackTrace(out);
        }
    }
}
