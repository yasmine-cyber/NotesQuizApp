package notes.quiz.app;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.*;

public class NotesScreenController {
    @FXML private Label titleLabel;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private TextField titleField;
    @FXML private TextArea contentField;
    @FXML private TableView<Note> notesTable;
    @FXML private TableColumn<Note, String> titleColumn;
    @FXML private TableColumn<Note, String> categoryColumn;
    @FXML private TableColumn<Note, String> contentColumn;
    @FXML private TableColumn<Note, String> createdAtColumn;

    private int userId;  

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @FXML
    private void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        contentColumn.setCellValueFactory(new PropertyValueFactory<>("content"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT name FROM Categories");
            while (rs.next()) {
                categoryCombo.getItems().add(rs.getString("name"));
            }
            conn.close();
            loadNotes();
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void addNote() {
        String category = categoryCombo.getValue();
        String title = titleField.getText();
        String content = contentField.getText();
        if (category != null && !title.isEmpty() && !content.isEmpty()) {
            try {
                Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
                PreparedStatement stmt = conn.prepareStatement("INSERT INTO Notes (user_id, category_id, title, content) VALUES (?, ?, ?, ?)");
                stmt.setInt(1, userId);
                stmt.setInt(2, getCategoryId(category));
                stmt.setString(3, title);
                stmt.setString(4, content);
                stmt.executeUpdate();
                conn.close();
                loadNotes();
                titleField.clear();
                contentField.clear();
            } catch (Exception e) {
                titleLabel.setText("Erreur : " + e.getMessage());
            }
        } else {
            titleLabel.setText("Remplissez tous les champs !");
        }
    }

    private int getCategoryId(String categoryName) throws SQLException {
        int id = 0;
        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
        PreparedStatement stmt = conn.prepareStatement("SELECT id FROM Categories WHERE name = ?");
        stmt.setString(1, categoryName);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            id = rs.getInt("id");
        }
        conn.close();
        return id;
    }

    private void loadNotes() {
        notesTable.getItems().clear();
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT Notes.title, Categories.name, Notes.content, Notes.created_at " +
                "FROM Notes JOIN Categories ON Notes.category_id = Categories.id " +
                "WHERE Notes.user_id = ?"
            );
            stmt.setInt(1, userId); 
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                notesTable.getItems().add(new Note(
                    rs.getString("title"),
                    rs.getString("name"),
                    rs.getString("content"),
                    rs.getString("created_at")
                ));
            }
            conn.close();
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void goBack() {
        try {
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MainScreen.fxml"));
            Scene scene = new Scene(loader.load(), 400, 300);
            MainScreenController controller = loader.getController();
            controller.setUserId(userId); // Passer l'userId au MainScreenController
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Tableau de bord");
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }
}