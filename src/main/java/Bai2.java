import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class Bai2 {
    private static final String CONNECTION_STRING = "jdbc:mysql://localhost:3306/bt_javaAdvanced_ss12";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456789";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Nhập mã bệnh nhân (patient_id): ");
        int patientId = scanner.nextInt();
        System.out.print("Nhập nhiệt độ: ");
        double nhietDo = scanner.nextDouble();
        System.out.print("Nhập nhịp tim (lần/phút): ");
        int nhipTim = scanner.nextInt();

        boolean result = capNhatChiSo(patientId, nhietDo, nhipTim);
        if (result) {
            System.out.println("Cập nhật thành công!");
        } else {
            System.out.println("Cập nhật thất bại");
        }
        scanner.close();
    }

    private static boolean capNhatChiSo(int patientId, double nhietDo, int nhipTim) {
        String sql = "UPDATE Vitals SET temperature = ?, heart_rate = ? WHERE patient_id = ?";

        try (Connection conn = DriverManager.getConnection(CONNECTION_STRING, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, nhietDo);
            pstmt.setInt(2, nhipTim);
            pstmt.setInt(3, patientId);

            int rows = pstmt.executeUpdate(); //số hàng thay đổi (update)
            return rows > 0;  //true

        } catch (SQLException e) {
            return false;
        }
    }
}

//Các phương thức setDouble(), setInt() (và các set... tương ứng) của PreparedStatement
// giúp lập trình viên không cần lo lắng về định dạng dấu chấm (.) hay dấu phẩy (,) vì:
//Giá trị được truyền dưới dạng dữ liệu nhị phân gốc (binary)
//Database server nhận và lưu giá trị không cần parse chuỗi
//Tránh được lỗi cú pháp SQL khi nối chuỗi