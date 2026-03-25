package btvn.Ex3;
/**
 *id (int): Mã bệnh nhân.
 * hospitalPayment (double): Số tiền viện phí
 * kiểm tra số dư trước khi trừ, nếu deposit < payment thì chủ động ném lỗi
 * Lấy Connection từ MyDB và tắt Auto-Commit
 * Truy vấn deposit. Nếu không đủ tiền hoặc sai ID -> Throw Exception
 * Update : Trừ tiền ví (PatientWallet), kiểm tra giường trống, cập nhật trạng thái ->Nếu bất kỳ lệnh nào trả về 0 dòng bị ảnh hưởng -> Throw Exception
 * commit() nếu tất cả thành công; rollback() nếu rơi vào khối catch
 * Giải phóng tài nguyên trong finally
 */


import btvn.MyDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AllorNothing {
    public void Discharge(int id, double hospitalPayment) {
        Connection conn = null;
        try {
            conn = MyDB.getConnection();
            if (conn == null) return;
            conn.setAutoCommit(false);
            String sqlCheckBalance = "SELECT deposit  FROM Patient_Wallet WHERE patient_id = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckBalance)) {
                psCheck.setInt(1, id);
                ResultSet rs = psCheck.executeQuery();

                if (rs.next()) {
                    double currentBalance = rs.getDouble("so_du_tam_ung");
                    if (currentBalance < hospitalPayment) {
                        throw new SQLException("Loi: So du tam ung khong du de thanh toan");
                    }
                } else {
                    throw new SQLException("Loi: Benh nhan khong ton tai");
                }
            }
            String sql1 = "UPDATE Patient_Wallet SET deposit = deposit - ? WHERE patient_id = ?";
            String sql2 = "UPDATE Beds SET status = 'Empty' WHERE patient_id = ?";
            String sql3 = "UPDATE Patients SET status = 'Discharged' WHERE patient_id = ?";

            try (PreparedStatement ps1 = conn.prepareStatement(sql1);
                 PreparedStatement ps2 = conn.prepareStatement(sql2);
                 PreparedStatement ps3 = conn.prepareStatement(sql3)) {
                ps1.setDouble(1, hospitalPayment);
                ps1.setInt(2, id);
                if (ps1.executeUpdate() == 0) throw new SQLException("Loi hong the tru tien");
                ps2.setInt(1, id);
                if (ps2.executeUpdate() == 0) throw new SQLException("khong co du giuong benh");
                conn.commit();
                System.out.println("Xuat vien va thanh toan thanh cong cho benh nhan: " + id);
            }

        } catch (SQLException e) {
            System.err.println("Giao dich that bai: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("Rollback");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        AllorNothing module = new AllorNothing();
        module.Discharge(1, 1500000.0);
    }
}