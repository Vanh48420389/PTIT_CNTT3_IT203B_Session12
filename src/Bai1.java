import utils.DataConnect; // Import class tiện ích kết nối Database của bạn
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Bai1 {

    public boolean login(String doctorCode, String password) {
        boolean isSuccess = false;

        String sql = "SELECT * FROM Doctors WHERE code = ? AND pass = ?";

        try (Connection conn = DataConnect.getConnection()) {

            if (conn != null) {
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                    pstmt.setString(1, doctorCode);
                    pstmt.setString(2, password);

                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            System.out.println("Đăng nhập thành công Hệ thống đã xác thực bác sĩ");
                            isSuccess = true;
                        } else {
                            System.out.println("Đăng nhập thất bại Sai mã bác sĩ hoặc mật khẩu");
                        }
                    }
                }
            } else {
                System.out.println("Không thể kết nối đến hệ thống cơ sở dữ liệu.");
            }

        } catch (SQLException e) {
            System.out.println("Lỗi trong quá trình truy vấn: " + e.getMessage());
            e.printStackTrace();
        }

        return isSuccess;
    }

        public static void main(String[] args) {
            Bai1 bai1 = new Bai1();


            boolean result1 = bai1.login("BS001", "123456");
            System.out.println(" Kết quả trả về : " + result1);

            boolean result2 = bai1.login("BS001", "111111");
            System.out.println(" Kết quả trả về : " + result2);

            boolean result3 = bai1.login("BS001", "' OR '1'='1");
            System.out.println(" Kết quả trả về : " + result3);

        }

}


//Tại sao PreparedStatement được coi là "tấm khiên" chống lại SQL Injection?
//PreparedStatement hoạt động bằng cách tách biệt hoàn toàn cấu trúc của câu lệnh SQL ra khỏi dữ liệu đầu vào của người dùng. Kẻ tấn công không thể dùng dữ liệu đầu vào để bẻ cong hay thay đổi logic nguyên bản của câu truy vấn.
//
//Cơ chế "Pre-compiled" (biên dịch trước) giúp ích gì?
//Khi bạn sử dụng PreparedStatement, hệ quản trị cơ sở dữ liệu (DBMS) sẽ nhận câu lệnh SQL chứa các dấu chấm hỏi (?) và tiến hành biên dịch trước (pre-compile) cấu trúc của nó. Quá trình này khóa chặt logic của câu lệnh.
//Khi các tham số được truyền vào (thông qua setString()), cơ sở dữ liệu sẽ xử lý chúng một cách nghiêm ngặt như những giá trị dữ liệu thuần túy (literal values), chứ không phải là một phần của mã SQL có thể thực thi.
//Ví dụ: Nếu kẻ tấn công nhập mật khẩu là ' OR '1'='1, DBMS sẽ tìm kiếm một bác sĩ có mật khẩu chính xác là chuỗi ký tự "' OR '1'='1", thay vì hiểu nó là một biểu thức điều kiện logic, từ đó đánh bật cuộc tấn công.