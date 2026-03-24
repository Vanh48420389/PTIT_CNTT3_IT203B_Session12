import utils.DataConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

class TestResult {
    private String data;

    public TestResult(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}

class Bai4 {
    public void insertResultsOptimized(List<TestResult> list) {
        String sql = "INSERT INTO Results(data) VALUES(?)";

        try (Connection conn = DataConnect.getConnection()) {
            if (conn != null) {

                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                    System.out.println("Đang kết nối và chuẩn bị nạp dữ liệu");
                    long startTime = System.currentTimeMillis();

                    for (TestResult tr : list) {
                        pstmt.setString(1, tr.getData());
                        pstmt.executeUpdate();
                    }

                    long endTime = System.currentTimeMillis();

                    System.out.println(" Nạp thành công " + list.size() + " kết quả xét nghiệm");
                    System.out.println(" Thời gian thực thi: " + (endTime - startTime) + " ms");
                }
            } else {
                System.out.println("Không thể kết nối Database.");
            }
        } catch (SQLException e) {
            System.out.println("Lỗi nạp dữ liệu: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {

        Bai4 bai4 = new Bai4();

        List<TestResult> danhSachKetQua = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            danhSachKetQua.add(new TestResult("Chi_so_mau_BN_" + i + ": OK"));
        }


        bai4.insertResultsOptimized(danhSachKetQua);
    }
}

