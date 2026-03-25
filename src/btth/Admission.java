package btth;
import btvn.Ex5.AdmissionRepository;

import java.util.Scanner;

public class Admission {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        btvn.Ex5.AdmissionRepository repo = new AdmissionRepository();

        while (true) {
            System.out.println("1. Xem giường trống");
            System.out.println("2. Tiếp nhận bệnh nhân");
            System.out.println("3. Thoát");
            System.out.print("Chọn chức năng: ");
            String choice = sc.nextLine();

            if (choice.equals("1")) {
                repo.getEmptyBeds().forEach(b ->
                        System.out.println("Mã giường: " + b.getBedCode() + " | Trạng thái: " + b.getStatus()));

            } else if (choice.equals("2")) {
                try {
                    System.out.print("Tên bệnh nhân: ");
                    String name = sc.nextLine();
                    System.out.print("Tuổi: ");
                    int age = Integer.parseInt(sc.nextLine());
                    System.out.print("Mã giường: ");
                    String bedCode = sc.nextLine();
                    System.out.print("Tiền tạm ứng: ");
                    double payment = Double.parseDouble(sc.nextLine());

                    repo.admitPatient(name, age, bedCode, payment);

                } catch (NumberFormatException e) {
                    System.out.println("Lỗi: Vui lòng nhập đúng định dạng số cho Tuổi và Tiền!");
                } catch (Exception e) {
                    System.out.println("Giao dịch thất bại: " + e.getMessage());
                }

            } else if (choice.equals("3")) {
                break;

            } else {
                System.out.println("Lựa chọn không hợp lệ, vui lòng chọn lại");
            }
        }
    }
}