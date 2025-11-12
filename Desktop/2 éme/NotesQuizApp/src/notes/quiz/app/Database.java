package notes.quiz.app;
import java.sql.*;
public class Database {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db", "root", "");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM Categories");
            while (rs.next()) System.out.println(rs.getString("name"));
            conn.close();
        } catch (Exception e) { e.printStackTrace(); }
    }
}