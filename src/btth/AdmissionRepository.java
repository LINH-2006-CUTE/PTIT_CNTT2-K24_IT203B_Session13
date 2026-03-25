package btth;
import btvn.MyDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdmissionRepository {

    public List<Bed> getEmptyBeds() {
        List<Bed> list = new ArrayList<>();
        String sql = "SELECT bed_code, status FROM RHMS_Beds WHERE status = 'Empty'";
        try (Connection conn = MyDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Bed(rs.getString("bed_code"), rs.getString("status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void admitPatient(String name, int age, String bedCode, double payment) throws SQLException {
        Connection conn = null;
        try {
            conn = MyDB.getConnection();
            conn.setAutoCommit(false);

            String sql1 = "INSERT INTO RHMS_Patients (name, age) VALUES (?, ?)";
            int patientId = -1;
            try (PreparedStatement ps1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS)) {
                ps1.setString(1, name);
                ps1.setInt(2, age);
                ps1.executeUpdate();
                ResultSet rs = ps1.getGeneratedKeys();
                if (rs.next()) patientId = rs.getInt(1);
            }

            String sql2 = "UPDATE RHMS_Beds SET status = 'Occupied' WHERE bed_code = ? AND status = 'Empty'";
            try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                ps2.setString(1, bedCode);
                if (ps2.executeUpdate() == 0) throw new SQLException("Bed dang sd");
            }

            String sql3 = "INSERT INTO RHMS_Finance (patient_id, advance_payment) VALUES (?, ?)";
            try (PreparedStatement ps3 = conn.prepareStatement(sql3)) {
                ps3.setInt(1, patientId);
                ps3.setDouble(2, payment);
                ps3.executeUpdate();
            }

            conn.commit();
            System.out.println("Success");

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }
}