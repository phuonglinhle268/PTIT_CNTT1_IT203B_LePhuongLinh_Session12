import java.sql.*;

public class Bai1 {
    private static final String CONNECTION_STRING = "jdbc:mysql://localhost:3306/bt_javaAdvanced_ss12";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456789";

    public boolean loginDoctor(String doctorCode, String password) {
        String sql = "SELECT * FROM Doctors WHERE code = ? AND pass = ?";

        try (Connection conn = DriverManager.getConnection(CONNECTION_STRING, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, doctorCode);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                // Nếu có ít nhất 1 bản ghi → đăng nhập thành công
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
// SQL Injection xảy ra khi ứng dụng nối chuỗi trực tiếp dữ liệu người dùng vào câu lệnh SQL,
// => PreparedStatement
// biên dịch trước (pre-compiled)
// cung cấp các phương thức setter riêng biệt

//Lợi ích của pre-compiled:
//An toàn tuyệt đối với SQL Injection
//Hiệu năng tốt hơn khi thực thi nhiều lần
//Tự động ép về đúng theo kiểu dữ liệu (setString, setInt, setDate…)