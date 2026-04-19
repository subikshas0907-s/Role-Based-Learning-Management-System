import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class GetQuestionsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String testIdStr = req.getParameter("test_id");
        res.setContentType("application/json");
        PrintWriter out = res.getWriter();

        if (testIdStr == null || testIdStr.isEmpty()) {
            out.print("[]");
            return;
        }

        try {
            int testId = Integer.parseInt(testIdStr);
            Connection con = DBConnection.getConnection();
            // Security check: Verify if the test is currently active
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
                        out.print("[]"); // Return empty if not allowed
                        con.close();
                        return;
                    }
                }
            }

            // Get questions for the test
            PreparedStatement ps = con.prepareStatement(
                    "SELECT q.question_id, q.question_text FROM Question q WHERE q.test_id = ?");
            ps.setInt(1, testId);
            ResultSet rsQuestions = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean firstQuestion = true;

            while (rsQuestions.next()) {
                if (!firstQuestion)
                    json.append(",");
                int questionId = rsQuestions.getInt("question_id");
                String questionText = rsQuestions.getString("question_text");

                json.append("{")
                        .append("\"question_id\":").append(questionId).append(",")
                        .append("\"question_text\":\"").append(escapeJson(questionText)).append("\",")
                        .append("\"options\":[");

                // Get options for each question
                PreparedStatement psOptions = con.prepareStatement(
                        "SELECT option_id, option_text FROM MCQ_Option WHERE question_id = ?");
                psOptions.setInt(1, questionId);
                ResultSet rsOptions = psOptions.executeQuery();

                boolean firstOption = true;
                while (rsOptions.next()) {
                    if (!firstOption)
                        json.append(",");
                    json.append("{")
                            .append("\"option_id\":").append(rsOptions.getInt("option_id")).append(",")
                            .append("\"option_text\":\"").append(escapeJson(rsOptions.getString("option_text")))
                            .append("\"")
                            .append("}");
                    firstOption = false;
                }
                json.append("]}");
                firstQuestion = false;
            }
            json.append("]");
            out.print(json.toString());
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
            out.print("[]");
        }
    }

    private String escapeJson(String s) {
        if (s == null)
            return "";
        return s.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
