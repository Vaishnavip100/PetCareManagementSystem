package petcare;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseConnection {
    public static Connection connect() {
        Connection conn = null;
        try {
            String url = "jdbc:sqlite:petcare.db"; // SQLite database file
            conn = java.sql.DriverManager.getConnection(url);
            System.out.println("✅ Connected to SQLite database!");
        } catch (SQLException e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
        }
        return conn;
    }

    public static void insertPet(String name, int age, String type) {
    String sql = "INSERT INTO pets(name, age, type) VALUES(?, ?, ?)";
    try (Connection conn = connect();
         java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, name);
        pstmt.setInt(2, age);
        pstmt.setString(3, type);
        pstmt.executeUpdate();
        System.out.println("✅ Pet added successfully!");
    } catch (SQLException e) {
        System.out.println("❌ Failed to add pet: " + e.getMessage());
    }
}
    public static void main(String[] args) {
        connect();   // Connect to the database
        insertPet("Buddy", 3, "Dog");
    }
}
