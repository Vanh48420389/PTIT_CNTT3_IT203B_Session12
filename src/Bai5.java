import utils.DataConnect;
import java.sql.*;
import java.util.Scanner;

public class Bai5 {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===== HỆ THỐNG QUẢN LÝ NỘI TRÚ RIKKEI-HOSPITAL =====");
            System.out.println("1. Danh sách bệnh nhân");
            System.out.println("2. Tiếp nhận bệnh nhân mới");
            System.out.println("3. Cập nhật bệnh án");
            System.out.println("4. Xuất viện & Tính phí (Stored Procedure)");
            System.out.println("5. Thoát chương trình");
            System.out.print("Chọn chức năng (1-5): ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1: showPatients(); break;
                case 2: addPatient(); break;
                case 3: updateMedicalRecord(); break;
                case 4: calculateFee(); break;
                case 5:
                    System.out.println("Đã thoát hệ thống RHMS. Chào tạm biệt!");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ. Vui lòng thử lại.");
            }
        }
    }

    private static void showPatients() {
        String sql = "SELECT patient_id, patient_name, age, department FROM Patients_RHMS";
        try (Connection conn = DataConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n--- DANH SÁCH BỆNH NHÂN NỘI TRÚ ---");
            System.out.printf("%-10s | %-25s | %-5s | %-20s\n", "MÃ BN", "HỌ TÊN", "TUỔI", "KHOA ĐIỀU TRỊ");
            System.out.println("----------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-10s | %-25s | %-5d | %-20s\n",
                        rs.getString("patient_id"),
                        rs.getString("patient_name"),
                        rs.getInt("age"),
                        rs.getString("department"));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi truy xuất dữ liệu: " + e.getMessage());
        }
    }

    private static void addPatient() {
        System.out.println("\n--- TIẾP NHẬN BỆNH NHÂN MỚI ---");
        System.out.print("Nhập Mã BN: "); String id = scanner.nextLine();
        System.out.print("Nhập Tên BN (Thử nhập L'Oréal): "); String name = scanner.nextLine();
        System.out.print("Nhập Tuổi: "); int age = scanner.nextInt(); scanner.nextLine();
        System.out.print("Nhập Khoa điều trị: "); String dept = scanner.nextLine();
        System.out.print("Nhập Bệnh án ban đầu: "); String record = scanner.nextLine();
        System.out.print("Nhập Số ngày tạm ứng: "); int days = scanner.nextInt(); scanner.nextLine();

        String sql = "INSERT INTO Patients_RHMS (patient_id, patient_name, age, department, medical_record, admission_days) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DataConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.setString(2, name);
            pstmt.setInt(3, age);
            pstmt.setString(4, dept);
            pstmt.setString(5, record);
            pstmt.setInt(6, days);

            pstmt.executeUpdate();
            System.out.println(" Đã tiếp nhận bệnh nhân thành công!");
        } catch (SQLException e) {
            System.out.println(" Lỗi thêm bệnh nhân: " + e.getMessage());
        }
    }

    private static void updateMedicalRecord() {
        System.out.println("\n--- CẬP NHẬT BỆNH ÁN ---");
        System.out.print("Nhập Mã BN cần cập nhật: "); String id = scanner.nextLine();
        System.out.print("Nhập thông tin bệnh án mới: "); String newRecord = scanner.nextLine();

        String sql = "UPDATE Patients_RHMS SET medical_record = ? WHERE patient_id = ?";
        try (Connection conn = DataConnect.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newRecord);
            pstmt.setString(2, id);

            int rows = pstmt.executeUpdate();
            if (rows > 0) System.out.println(" Cập nhật bệnh án thành công!");
            else System.out.println(" Không tìm thấy Mã BN này trong hệ thống.");
        } catch (SQLException e) {
            System.out.println("Lỗi cập nhật: " + e.getMessage());
        }
    }

    private static void calculateFee() {
        System.out.println("\n--- TÍNH PHÍ XUẤT VIỆN ---");
        System.out.print("Nhập Mã BN cần xuất viện: "); String id = scanner.nextLine();

        String sql = "{call CALCULATE_DISCHARGE_FEE(?, ?)}";
        try (Connection conn = DataConnect.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {

            cstmt.setString(1, id);
            cstmt.registerOutParameter(2, Types.DECIMAL);

            cstmt.execute();

            double totalFee = cstmt.getDouble(2);
            if (totalFee == -1) {
                System.out.println("Lỗi: Không tìm thấy bệnh nhân có mã " + id);
            } else {
                System.out.printf(" Tổng viện phí của bệnh nhân %s là: %f VNĐ\n", id, totalFee);
            }
        } catch (SQLException e) {
            System.out.println(" Lỗi khi gọi thủ tục tính phí: " + e.getMessage());
        }
    }
}