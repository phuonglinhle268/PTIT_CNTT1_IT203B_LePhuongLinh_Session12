import java.sql.*;
import java.util.Scanner;

public class Bai5 {
    private static final String CONNECTION_STRING = "jdbc:mysql://localhost:3306/bt_javaAdvanced_ss12";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456789";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("1. Danh sách bệnh nhân");
            System.out.println("2. Tiếp nhận bệnh nhân mới");
            System.out.println("3. Cập nhật bệnh án");
            System.out.println("4. Xuất viện & Tính phí");
            System.out.println("5. Thoát");
            System.out.print("Chọn chức năng: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    patientList();
                    break;
                case 2:
                    addPatient(scanner);
                    break;
                case 3:
                    updateIllness(scanner);
                    break;
                case 4:
                    discharge(scanner);
                    break;
                case 5:
                    System.out.println("Thoát");
                    scanner.close();
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ");
                    break;
            }
        }
    }

    private static void patientList() {
        String sql = "SELECT patient_id, full_name, age, department FROM Patients";
        try (Connection conn = DriverManager.getConnection(CONNECTION_STRING, USERNAME, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\nMÃ BN\tTÊN\t\tTUỔI\tKHOA");
            while (rs.next()) {
                System.out.printf("%d\t%s\t%d\t%s%n",
                        rs.getInt("patient_id"),
                        rs.getString("full_name"),
                        rs.getInt("age"),
                        rs.getString("department"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void addPatient(Scanner scanner) {
        System.out.print("Tên bệnh nhân: ");
        String ten = scanner.nextLine();
        System.out.print("Tuổi: ");
        int tuoi = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Khoa: ");
        String khoa = scanner.nextLine();

        String sql = "INSERT INTO Patients (full_name, age, department) " + "VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(CONNECTION_STRING, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, ten);
            pstmt.setInt(2, tuoi);
            pstmt.setString(3, khoa);

            int rows = pstmt.executeUpdate();
            System.out.println(rows > 0 ? "Tiếp nhận thành công" : "Thất bại.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void updateIllness(Scanner scanner) {
        System.out.print("Mã bệnh nhân: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Chẩn đoán mới: ");
        String chanDoan = scanner.nextLine();

        String sql = "UPDATE Patients SET diagnosis = ? WHERE patient_id = ?";

        try (Connection conn = DriverManager.getConnection(CONNECTION_STRING, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, chanDoan);
            pstmt.setInt(2, id);

            int rows = pstmt.executeUpdate();
            System.out.println(rows > 0 ? "Cập nhật thành công" : "Không tìm thấy bệnh nhân.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void discharge(Scanner scanner) {
        System.out.print("Mã bệnh nhân: ");
        int id = scanner.nextInt();

        String call = "{call CALCULATE_DISCHARGE_FEE(?, ?)}";

        try (Connection conn = DriverManager.getConnection(CONNECTION_STRING, USERNAME, PASSWORD);
             CallableStatement cstmt = conn.prepareCall(call)) {

            cstmt.setInt(1, id);
            cstmt.registerOutParameter(2, Types.DOUBLE);
            cstmt.execute();

            double phi = cstmt.getDouble(2);
            if (cstmt.wasNull()) {
                System.out.println("Không tìm thấy bệnh nhân.");
            } else {
                System.out.printf("Tổng viện phí: %,.0f VNĐ%n", phi);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
