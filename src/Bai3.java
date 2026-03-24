import utils.DataConnect;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

class Bai3 {
    public double getSurgeryFee(int surgeryId) {
        double totalCost = -1.0;
        String sql = "{call GET_SURGERY_FEE(?, ?)}";

        try (Connection conn = DataConnect.getConnection()) {
            if (conn != null) {
                try (CallableStatement cstmt = conn.prepareCall(sql)) {
                    cstmt.setInt(1, surgeryId);

                    cstmt.registerOutParameter(2, Types.DECIMAL);

                    cstmt.execute();

                    totalCost = cstmt.getDouble(2);
                }
            } else {
                System.out.println("Không thể kết nối đến hệ thống cơ sở dữ liệu.");
            }
        } catch (SQLException e) {
            System.out.println("Lỗi khi gọi Stored Procedure: " + e.getMessage());
            e.printStackTrace();
        }

        return totalCost;
    }
    public static void main(String[] args) {

        Bai3 bai3 = new Bai3();


        int id1 = 505;
        double cost1 = bai3.getSurgeryFee(id1);

        if (cost1 > 0) {
            System.out.printf(" Tổng chi phí hệ thống trả về: %f VNĐ\n", cost1);
        } else {
            System.out.println("Không tìm thấy dữ liệu ca phẫu thuật này.");
        }

        int id2 = 999;
        double cost2 = bai3.getSurgeryFee(id2);

        if (cost2 > 0) {
            System.out.printf(" Tổng chi phí hệ thống trả về: %f VNĐ\n", cost2);
        } else if (cost2 == 0) {
            System.out.println(" Chi phí bằng 0 ");
        }
    }
}

//Tại sao JDBC bắt buộc phải gọi registerOutParameter() trước khi thực thi?
//Trong Stored Procedure, tham số OUT là nơi cơ sở dữ liệu sẽ "bơm" kết quả trả về sau khi tính toán xong. Khi Java gọi thủ tục này, JDBC không thể tự đoán được kiểu dữ liệu của kết quả trả về (là chuỗi, số nguyên, hay số thập phân...).
//Việc gọi registerOutParameter() đóng vai trò như việc đặt chỗ và báo trước kiểu dữ liệu cho JDBC. Nó báo cho Driver biết rằng: "Ở dấu chấm hỏi thứ 2, tôi mong đợi nhận về một giá trị kiểu X. Hãy chuẩn bị sẵn bộ nhớ phù hợp để hứng dữ liệu đó khi Stored Procedure chạy xong". Nếu quên bước này, JDBC không biết cách map (ánh xạ) dữ liệu trả về, dẫn đến lỗi.
//
//Tham số đầu ra kiểu DECIMAL trong SQL thì Java đăng ký bằng hằng số nào?
//        Trong Java, bạn sử dụng hằng số java.sql.Types.DECIMAL (hoặc Types.NUMERIC) để đăng ký tương đương cho kiểu DECIMAL của SQL.