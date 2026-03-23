import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

class TestResult {
    String data;

    public TestResult(String data) {
        this.data = data;
    }
    public String getData() {
        return data;
    }
}

public class Bai4 {
    private static final String CONNECTION_STRING = "jdbc:mysql://localhost:3306/bt_javaAdvanced_ss12";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456789";

    private static void napKetQua(Connection conn, List<TestResult> list) throws SQLException {
        String sql = "INSERT INTO Results(data) VALUES (?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (TestResult result : list) {
                pstmt.setString(1, result.getData());      // nạp tham số
                pstmt.executeUpdate();
            }
        }
    }
}

//Khi sử dụng Statement trong vòng lặp 1.000 lần với cùng cấu trúc câu lệnh INSERT,
//database server phải thực hiện các bước sau mỗi lần:
// phân tích cú pháp): Kiểm tra cú pháp SQL có đúng không.
// Compile (biên dịch)
// Optimize: Tối ưu hóa plan dựa trên statistics hiện tại.
//        Execute: Thực thi và trả kết quả.
// → lãng phí tài nguyên
//=>  gây ra:
// Thời gian chạy chậm (có thể chậm gấp nhiều lần).
// Tăng tải server → ảnh hưởng các truy vấn khác.
