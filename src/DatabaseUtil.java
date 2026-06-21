import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseUtil {
    private DatabaseUtil() {
    }

    public static boolean hasColumn(Connection con, String tableName, String columnName) throws SQLException {
        DatabaseMetaData metaData = con.getMetaData();
        try (ResultSet rs = metaData.getColumns(null, null, tableName, columnName)) {
            if (rs.next()) {
                return true;
            }
        }

        try (ResultSet rs = metaData.getColumns(null, null, tableName.toUpperCase(), columnName.toUpperCase())) {
            return rs.next();
        }
    }

    public static void ensureDoctorIdColumn(Connection con) throws SQLException {
        if (hasColumn(con, "patients", "doctor_id")) {
            return;
        }

        try (Statement st = con.createStatement()) {
            st.executeUpdate("ALTER TABLE patients ADD COLUMN doctor_id INT NULL");
        }
    }
}
