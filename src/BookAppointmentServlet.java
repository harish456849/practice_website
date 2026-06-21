import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class BookAppointmentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("patientId") == null) {
            response.sendRedirect("PatientLogin.html");
            return;
        }

        int patientId = (Integer) session.getAttribute("patientId");
        int doctorId = Integer.parseInt(request.getParameter("doctor_id"));
        String appointment = normalizeDateTime(request.getParameter("appointment"));
        String sql = "UPDATE patients SET doctor_id = ?, appointment = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {
            DatabaseUtil.ensureDoctorIdColumn(con);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, doctorId);
                ps.setString(2, appointment);
                ps.setInt(3, patientId);
                ps.executeUpdate();
            }

            response.sendRedirect("patient-dashboard");
        } catch (ClassNotFoundException | SQLException e) {
            response.setContentType("text/html");
            PrintWriter out = response.getWriter();
            out.println("<h2>Error while booking appointment: " + HtmlUtil.escape(e.getMessage()) + "</h2>");
            out.println("<a href='patient-dashboard'>Back to dashboard</a>");
        }
    }

    private String normalizeDateTime(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return value.replace("T", " ") + ":00";
    }
}
