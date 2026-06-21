import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class PatientDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("patientId") == null) {
            response.sendRedirect("PatientLogin.html");
            return;
        }

        int patientId = (Integer) session.getAttribute("patientId");
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try (Connection con = DBConnection.getConnection()) {
            DatabaseUtil.ensureDoctorIdColumn(con);
            printPageStart(out, "Patient Portal");
            printPatientInfo(out, con, patientId);
            printDoctors(out, con);
            printPageEnd(out);
        } catch (ClassNotFoundException | SQLException e) {
            out.println("<h2>Error: " + HtmlUtil.escape(e.getMessage()) + "</h2>");
        }
    }

    private void printPatientInfo(PrintWriter out, Connection con, int patientId) throws SQLException {
        String sql = "SELECT p.name, p.email, p.phone, p.dob, p.appointment, p.gender, p.disease, p.blood_group, "
                + "p.address, d.name AS doctor_name, d.specialization "
                + "FROM patients p LEFT JOIN doctors d ON p.doctor_id = d.id WHERE p.id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    out.println("<section class='panel dashboard-section'>");
                    out.println("<h2>My Patient Details</h2>");
                    out.println("<div class='info-grid'>");
                    printInfo(out, "Name", rs.getString("name"));
                    printInfo(out, "Email", rs.getString("email"));
                    printInfo(out, "Phone", rs.getString("phone"));
                    printInfo(out, "Date of Birth", rs.getString("dob"));
                    printInfo(out, "Gender", rs.getString("gender"));
                    printInfo(out, "Disease", rs.getString("disease"));
                    printInfo(out, "Blood Group", rs.getString("blood_group"));
                    printInfo(out, "Address", rs.getString("address"));
                    printInfo(out, "Appointment", rs.getString("appointment"));
                    printInfo(out, "Selected Doctor", doctorLabel(rs));
                    out.println("</div>");
                    out.println("</section>");
                }
            }
        }
    }

    private void printDoctors(PrintWriter out, Connection con) throws SQLException {
        String sql = "SELECT id, name, email, phone, specialization, experience, gender, available_days, "
                + "available_time, address FROM doctors ORDER BY specialization, name";

        out.println("<section class='panel dashboard-section'>");
        out.println("<h2>Available Doctors</h2>");
        out.println("<p class='lead'>These doctors come directly from the doctor registration table.</p>");
        out.println("<div class='portal-card-grid'>");

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            boolean found = false;
            while (rs.next()) {
                found = true;
                out.println("<article class='portal-card'>");
                out.println("<h3>Dr. " + HtmlUtil.escape(rs.getString("name")) + "</h3>");
                out.println("<p><strong>Specialization:</strong> " + HtmlUtil.escape(rs.getString("specialization")) + "</p>");
                out.println("<p><strong>Experience:</strong> " + rs.getInt("experience") + " years</p>");
                out.println("<p><strong>Available Days:</strong> " + HtmlUtil.escape(rs.getString("available_days")) + "</p>");
                out.println("<p><strong>Available Time:</strong> " + HtmlUtil.escape(rs.getString("available_time")) + "</p>");
                out.println("<p><strong>Phone:</strong> " + HtmlUtil.escape(rs.getString("phone")) + "</p>");
                out.println("<p><strong>Email:</strong> " + HtmlUtil.escape(rs.getString("email")) + "</p>");
                out.println("<p><strong>Address:</strong> " + HtmlUtil.escape(rs.getString("address")) + "</p>");
                out.println("<form action='book-appointment' method='post' class='appointment-form'>");
                out.println("<input type='hidden' name='doctor_id' value='" + rs.getInt("id") + "'>");
                out.println("<label>Appointment Date and Time</label>");
                out.println("<input type='datetime-local' name='appointment' required>");
                out.println("<button type='submit' class='btn btn-success'>Book This Doctor</button>");
                out.println("</form>");
                out.println("</article>");
            }

            if (!found) {
                out.println("<p>No doctors registered yet.</p>");
            }
        }

        out.println("</div>");
        out.println("</section>");
    }

    private void printPageStart(PrintWriter out, String title) {
        out.println("<!DOCTYPE html><html lang='en'><head>");
        out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>" + title + "</title>");
        out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css' rel='stylesheet'>");
        out.println("<link rel='stylesheet' href='index.Css'>");
        out.println("</head><body>");
        out.println("<header class='site-header'><h1 class='site-title'>" + title + "</h1>");
        out.println("<nav class='main-nav'><a href='index.html'>Home</a><a href='patient-dashboard'>Patient Dashboard</a><a href='logout'>Logout</a></nav>");
        out.println("</header><main class='page'>");
    }

    private void printPageEnd(PrintWriter out) {
        out.println("</main><footer class='site-footer'><h2>Thank you for visiting!</h2></footer></body></html>");
    }

    private void printInfo(PrintWriter out, String label, String value) {
        out.println("<div class='info-item'><span>" + label + "</span><strong>" + HtmlUtil.escape(value) + "</strong></div>");
    }

    private String doctorLabel(ResultSet rs) throws SQLException {
        String doctorName = rs.getString("doctor_name");
        if (doctorName == null || doctorName.isEmpty()) {
            return "Not booked yet";
        }
        return "Dr. " + doctorName + " (" + rs.getString("specialization") + ")";
    }
}
