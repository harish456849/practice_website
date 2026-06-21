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

public class DoctorDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("doctorId") == null) {
            response.sendRedirect("DoctorLogin.html");
            return;
        }

        int doctorId = (Integer) session.getAttribute("doctorId");
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        try (Connection con = DBConnection.getConnection()) {
            DatabaseUtil.ensureDoctorIdColumn(con);
            printPageStart(out, "Doctor Portal");
            printDoctorInfo(out, con, doctorId);
            printPatients(out, con, doctorId);
            printPageEnd(out);
        } catch (ClassNotFoundException | SQLException e) {
            out.println("<h2>Error: " + HtmlUtil.escape(e.getMessage()) + "</h2>");
        }
    }

    private void printDoctorInfo(PrintWriter out, Connection con, int doctorId) throws SQLException {
        String sql = "SELECT name, email, phone, specialization, experience, gender, available_days, "
                + "available_time, address FROM doctors WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    out.println("<section class='panel dashboard-section'>");
                    out.println("<h2>My Doctor Details</h2>");
                    out.println("<div class='info-grid'>");
                    printInfo(out, "Name", "Dr. " + rs.getString("name"));
                    printInfo(out, "Email", rs.getString("email"));
                    printInfo(out, "Phone", rs.getString("phone"));
                    printInfo(out, "Specialization", rs.getString("specialization"));
                    printInfo(out, "Experience", rs.getInt("experience") + " years");
                    printInfo(out, "Gender", rs.getString("gender"));
                    printInfo(out, "Available Days", rs.getString("available_days"));
                    printInfo(out, "Available Time", rs.getString("available_time"));
                    printInfo(out, "Address", rs.getString("address"));
                    out.println("</div>");
                    out.println("</section>");
                }
            }
        }
    }

    private void printPatients(PrintWriter out, Connection con, int doctorId) throws SQLException {
        String sql = "SELECT name, email, phone, dob, appointment, gender, disease, blood_group, address "
                + "FROM patients WHERE doctor_id = ? ORDER BY appointment DESC";

        out.println("<section class='panel dashboard-section'>");
        out.println("<h2>Appointed Patient Details</h2>");
        out.println("<p class='lead'>Only patients who booked this logged-in doctor are shown here.</p>");
        out.println("<div class='table-wrap'><table class='table portal-table'>");
        out.println("<thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>DOB</th><th>Appointment</th><th>Gender</th><th>Disease</th><th>Blood Group</th><th>Address</th></tr></thead><tbody>");

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, doctorId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    out.println("<tr>");
                    printCell(out, rs.getString("name"));
                    printCell(out, rs.getString("email"));
                    printCell(out, rs.getString("phone"));
                    printCell(out, rs.getString("dob"));
                    printCell(out, rs.getString("appointment"));
                    printCell(out, rs.getString("gender"));
                    printCell(out, rs.getString("disease"));
                    printCell(out, rs.getString("blood_group"));
                    printCell(out, rs.getString("address"));
                    out.println("</tr>");
                }

                if (!found) {
                    out.println("<tr><td colspan='9'>No patients have booked appointments with you yet.</td></tr>");
                }
            }
        }

        out.println("</tbody></table></div>");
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
        out.println("<nav class='main-nav'><a href='index.html'>Home</a><a href='doctor-dashboard'>Doctor Dashboard</a><a href='logout'>Logout</a></nav>");
        out.println("</header><main class='page'>");
    }

    private void printPageEnd(PrintWriter out) {
        out.println("</main><footer class='site-footer'><h2>Thank you for visiting!</h2></footer></body></html>");
    }

    private void printInfo(PrintWriter out, String label, String value) {
        out.println("<div class='info-item'><span>" + label + "</span><strong>" + HtmlUtil.escape(value) + "</strong></div>");
    }

    private void printCell(PrintWriter out, String value) {
        out.println("<td>" + HtmlUtil.escape(value) + "</td>");
    }
}
