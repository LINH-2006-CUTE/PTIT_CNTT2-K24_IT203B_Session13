package btvn.Ex2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ThanhToanVienPhi {
    private static final String truTien = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ?";
    private static final String hoaDon = "UPDATE Invoices SET status = 'PAID' WHERE invoice_id = ?";

    public static void thanhToanVienPhiAnToan(Connection conn, int patientId, int invoiceId, double amount) {
        try {
            if (conn == null) return;
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(truTien);
                 PreparedStatement ps2 = conn.prepareStatement(hoaDon)) {

                ps1.setDouble(1, amount);
                ps1.setInt(2, patientId);
                if (ps1.executeUpdate() == 0) {
                    throw new SQLException("Loi: Khong the tru tien");
                }

                ps2.setInt(1, invoiceId);
                if (ps2.executeUpdate() == 0) {
                    throw new SQLException("Loi: Khong tim thay hoa don");
                }

                conn.commit();
                System.out.println("Giao dich thanh cong");
            }
        } catch (SQLException e) {
            System.err.println("Loi nghiep vu: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("Da thuc hien Rollback");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        Connection connection = btvn.MyDB.getConnection();
        thanhToanVienPhiAnToan(connection, 1, 500, 1000000);
    }
}