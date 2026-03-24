import java.sql.*;
import java.util.Scanner;

public class Bai3 {
    private static final String CONNECTION_STRING = "jdbc:mysql://localhost:3306/bt_javaAdvanced_ss12";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456789";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Nhập mã phẫu thuật: ");
        int surgeryId;
        try {
            surgeryId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Mã phẫu thuật phải không hợp lệ");
            scanner.close();
            return;
        }

        Double totalCost = totalSurgeryFee(surgeryId);

        if (totalCost != null) {
            System.out.printf("Tổng chi phí phẫu thuật: %,.2f VNĐ%n", surgeryId, totalCost);
        } else {
            System.out.println("Không lấy được chi phí");
        }

        scanner.close();
    }

    private static Double totalSurgeryFee(int surgeryId) {
        String callSql = "{call GET_SURGERY_FEE(?, ?)}";

        try (Connection conn = DriverManager.getConnection(CONNECTION_STRING, USERNAME, PASSWORD);
             CallableStatement cstmt = conn.prepareCall(callSql)) {

            cstmt.setInt(1, surgeryId);
            // Đăng ký tham số OUT: total_cost (vị trí 2)
            cstmt.registerOutParameter(2, Types.DECIMAL);
            cstmt.execute();
            double cost = cstmt.getDouble(2);  // Lấy giá trị OUT

            return cost;

        } catch (SQLException e) {
            return null;
        }
    }
}

//* JDBC bắt buộc phải gọi registerOutParameter() trước khi thực thi :
//CallableStatement cần biết trước index và kiểu dữ liệu của tham số OUT để driver có thể chuẩn bị bộ đệm nhận giá trị từ database server sau khi procedure chạy xong.
//Nếu không đăng ký, khi gọi getDouble(2) JDBC không biết tham số thứ 2 là kiểu gì → ném ngoại lệ
//Việc đăng ký giúp driver tránh lỗi chuyển đổi dữ liệu.

//* Nếu tham số OUT trong Stored Procedure là kiểu DECIMAL (hoặc NUMERIC) trong SQL:
//DECIMAL(p,s) trong SQL → Types.DECIMAL / Types.DOUBLE trong Java
