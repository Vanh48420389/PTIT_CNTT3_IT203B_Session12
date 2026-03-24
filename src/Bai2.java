import utils.DataConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Bai2 {

    public boolean updateVitals(String patientId, double temperature, int heartRate) {
        boolean isSuccess = false;

        String sql = "UPDATE Vitals SET temperature = ?, heart_rate = ? WHERE p_id = ?";

        try (Connection conn = DataConnect.getConnection()) {

            if (conn != null) {
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                    pstmt.setDouble(1, temperature); // Đảm bảo số thực truyền xuống chuẩn xác
                    pstmt.setInt(2, heartRate);      // Truyền số nguyên
                    pstmt.setString(3, patientId);   // ID bệnh nhân

                    int rowsAffected = pstmt.executeUpdate();

                    if (rowsAffected > 0) {
                        System.out.println("Cập nhật thành công! Chỉ số sinh tồn của bệnh nhân " + patientId + " đã được lưu.");
                        isSuccess = true;
                    } else {
                        System.out.println("Cập nhật thất bại: Không tìm thấy bệnh nhân có ID là " + patientId);
                    }
                }
            } else {
                System.out.println("Không thể kết nối đến hệ thống cơ sở dữ liệu.");
            }

        } catch (SQLException e) {
            System.out.println("Lỗi cập nhật dữ liệu: " + e.getMessage());
            e.printStackTrace();
        }

        return isSuccess;
    }
    public static void main(String[] args) {

            Bai2 bai2 = new Bai2();


            boolean result1 = bai2.updateVitals("BN001", 37.5, 82);
            System.out.println(" Trạng thái trả về: " + result1);

            boolean result2 = bai2.updateVitals("BN003", 36.8, 70);
            System.out.println(" Trạng thái trả về: " + result2);

    }

}


//Tại sao setDouble(), setInt() giúp lập trình viên không cần lo lắng về định dạng (Locale)?
//Khi sử dụng Statement với phép nối chuỗi (+ temp +), bạn đang ép kiểu số thực thành văn bản (String) để ghép vào câu lệnh SQL. Nếu máy tính cài đặt vùng miền (Locale) là Việt Nam hay Pháp, số 37.5 có thể bị biến thành chuỗi "37,5". Câu lệnh SQL lúc này sẽ thành SET temperature = 37,5 — hệ quản trị cơ sở dữ liệu sẽ hiểu nhầm dấu phẩy , là dấu ngăn cách giữa các cột hoặc báo lỗi cú pháp.
//
//        Ngược lại, PreparedStatement không nối chuỗi. Khi bạn gọi setDouble() hay setInt(), JDBC Driver sẽ không chuyển đổi con số đó thành một đoạn văn bản (text) mang tính địa phương. Thay vào đó, nó đóng gói và truyền trực tiếp giá trị theo định dạng chuẩn (hoặc dạng nhị phân) xuống thẳng cơ sở dữ liệu. Nhờ vậy, dữ liệu giữ nguyên được tính toàn vẹn, hoàn toàn miễn nhiễm với các thiết lập định dạng dấu chấm hay phẩy của hệ điều hành.