package btvn.Ex4;
/**
 *  Input:
 * Truy vấn kết nối 2 bảng Patients và Services_Used theo mối quan hệ 1-N qua patient_id
 * Dữ liệu trả về gồm: patient_id, patient_name, service_name
 * Output:
 * Trả về danh sách bệnh nhân kèm theo tất cả dịch vụ họ đã sử dụng, hiển thị rõ ràng theo định dạng
 * Đề xuất 2 giải pháp
 * Giải pháp 1: Sử dụng JOIN ghép 2 bảng hoàn chỉnh:Chỉ chạy 1 lần câu lệnh SQL thay vì N+1 lần
 * Không tốn tài nguyên kết nối CSDL dư thừa
 * Giải pháp 2: Sử dụng Subquery
 * Không được khuyến nghị cho trường hợp này, lấy danh sách bệnh nhân, sau đó chạy thêm 1 câu lệnh lấy tất cả dịch vụ của toàn bộ bệnh nhân trong danh sách, thay vì chạy cho từng bệnh nhân
 *Giải pháp:JOIN ghép 2 bảng hoàn chỉnh ,đáp ứng yêu cầu về tốc độ, tài nguyên và dễ bảo trì nhất
 */


import btvn.MyDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EmergencyDashboard {

    public void Dashboard() {
        String sql = "SELECT p.patient_id, p.patient_name, s.service_name " +
                "FROM Patients p " +
                "LEFT JOIN Services_Used s ON p.patient_id = s.patient_id";

        Map<Integer, String> patientNames = new LinkedHashMap<>();
        Map<Integer, List<String>> patientServices = new LinkedHashMap<>();

        try (Connection conn = MyDB.getConnection()) {
            if (conn == null) return;

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("patient_id");
                    String name = rs.getString("patient_name");
                    String service = rs.getString("service_name");

                    patientNames.putIfAbsent(id, name);
                    patientServices.putIfAbsent(id, new ArrayList<>());

                    if (service != null) {
                        patientServices.get(id).add(service);
                    }
                }

                for (Integer id : patientNames.keySet()) {
                    System.out.println("Patient: " + patientNames.get(id));
                    List<String> services = patientServices.get(id);

                    if (services.isEmpty()) {
                        System.out.println("K có dịch vụ");
                    } else {
                        for (String s : services) {
                            System.out.println("  -> Service: " + s);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new EmergencyDashboard().Dashboard();
    }
}