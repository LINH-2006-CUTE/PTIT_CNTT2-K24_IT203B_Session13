package btvn.Ex5;

import java.util.Scanner;

public class Bed {
    private String bedCode;
    private String status;

    // Constructor: Dung de khoi tao doi tuong nhanh
    public BedDBedTO(String bedCode, String status) {
        this.bedCode = bedCode;
        this.status = status;
    }

    // Getter: Giup lop AdmissionApp co the lay duoc du lieu ra de in
    public String getBedCode() {
        return bedCode;
    }

    public String getStatus() {
        return status;
    }
}