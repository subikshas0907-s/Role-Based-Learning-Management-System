import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class SubmitAssignmentServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Integer studentId = (Integer) session.getAttribute("userId");
        String assignmentIdStr = req.getParameter("assignment_id");
        String content = req.getParameter("answer");

        if (studentId == null || assignmentIdStr == null) {
            res.sendRedirect("login.html");
            return;
        }

        try {
            int assignmentId = Integer.parseInt(assignmentIdStr);
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Submission(assignment_id, student_id, content) VALUES (?, ?, ?)");
            ps.setInt(1, assignmentId);
            ps.setInt(2, studentId);
            ps.setString(3, content);
            ps.executeUpdate();

            con.close();
            res.sendRedirect("student.html");
        } catch (Exception e) {
            e.printStackTrace();
            res.setStatus(500);
        }
    }
}
