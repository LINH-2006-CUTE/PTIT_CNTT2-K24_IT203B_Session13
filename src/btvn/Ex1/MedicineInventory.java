package btvn.Ex1;
/*
* tắt conn.setAutoCommit(false) sẽ không tự động lưu bất kì giao dichj nào  nên sẽ phải rollback()
* nếu commit() sẽ  lưu tất cả các thay đổi đã thực hiện từ lúc setAutoCommit(false) thành thay đổi vĩnh viễn trên CSDL
* */
import btvn.MyDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MedicineInventory {
    public void Medicine(int medicineId, int patientId) {
        String sqlUpdateInventory = "UPDATE Medicine_Inventory SET quantity = quantity - 1 WHERE medicine_id = ?";
        String sqlInsertHistory = "INSERT INTO Prescription_History (patient_id, medicine_id, date_issued) VALUES (?, ?, NOW())";

        try (Connection conn = MyDB.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateInventory);
                 PreparedStatement psInsert = conn.prepareStatement(sqlInsertHistory)) {
                psUpdate.setInt(1, medicineId);
                psUpdate.executeUpdate();
                psInsert.setInt(1, patientId);
                psInsert.setInt(2, medicineId);
                psInsert.executeUpdate();

                conn.commit();
                System.out.println("Thành công");

            } catch (SQLException e) {
                conn.rollback();
                System.err.println("Lỗi " + e.getMessage());
            }

        } catch (SQLException e) {
            System.err.println("Lỗi:" + e.getMessage());
        }
    }

    public static void main(String[] args) {
        MedicineInventory module = new MedicineInventory();
        module.Medicine(5, 6);
    }
}