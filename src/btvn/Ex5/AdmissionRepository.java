package btvn.Ex5;
/*
*Lỗi sai định dạng dữ liệu Java sẽ ném ra lỗi NumberFormatException.
* Nếu không có Try-Catch, ứng dụng Console sẽ dừng hoạt động
*Lỗi tranh chấp giường bệnh (Concurrency/Logic Error):
Kịch bản: Hai nhân viên cùng mở danh sách giường trống và thấy giường "B01" đang trống. Cả hai cùng làm thủ tục cho hai bệnh nhân khác nhau vào giường "B01".
*Nếu không có bẫy logic WHERE status = 'Empty', hệ thống sẽ ghi đè dữ liệu.
*Nếu không có Transaction (Rollback), bệnh nhân vẫn tồn tại trong danh sách nhưng không có thông tin tài chính. Đây là dữ liệu rác, gây thất thoát cho bệnh viện.

2. Thiết kế Kiến trúc
*nhập dữ liệu (Name, Age, BedCode, Payment).
* Kiểm tra tính hợp lệ sơ bộ (Tên không để trống, Tiền phải > 0)
*Mở kết nối Database và tắt chế độ tự động lưu: conn.setAutoCommit(false)
* Thực hiện lệnh INSERT vào bảng bệnh nhân. Lấy lại ID vừa sinh ra bằng getGeneratedKeys()
* Thực hiện lệnh UPDATE bảng Giường. Điều kiện bắt buộc: WHERE bed_code = ? AND status = 'Empty'
*Thực hiện lệnh INSERT vào bảng Tài chính với ID bệnh nhân
** Nếu tất cả ổn: Gọi conn.commit() để lưu vĩnh viễn
*Nếu có bất kỳ lỗi nào: Gọi conn.rollback() để xóa sạch các lệnh đã chạy d
*Đóng kết nối và thông báo kết quả cho nhân viên
*/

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
            if (conn == null) return;
            conn.setAutoCommit(false);

            String sql1 = "INSERT INTO RHMS_Patients (name, age, status) VALUES (?, ?, 'Inpatient')";
            int patientId = -1;
            try (PreparedStatement ps1 = conn.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS)) {
                ps1.setString(1, name);
                ps1.setInt(2, age);
                ps1.executeUpdate();
                ResultSet rs = ps1.getGeneratedKeys();
                if (rs.next()) patientId = rs.getInt(1);
            }
            String sql2 = "UPDATE RHMS_Beds SET status = 'Occupied', current_patient_id = ? WHERE bed_code = ? AND status = 'Empty'";
            try (PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                ps2.setInt(1, patientId);
                ps2.setString(2, bedCode);
                if (ps2.executeUpdate() == 0) {
                    throw new SQLException("Giường đã có người ");
                }
            }

            String sql3 = "INSERT INTO RHMS_Finance (patient_id, advance_payment, transaction_date) VALUES (?, ?, NOW())";
            try (PreparedStatement ps3 = conn.prepareStatement(sql3)) {
                ps3.setInt(1, patientId);
                ps3.setDouble(2, payment);
                ps3.executeUpdate();
            }

            conn.commit();
            System.out.println("nhận bệnh nhân");

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }
}