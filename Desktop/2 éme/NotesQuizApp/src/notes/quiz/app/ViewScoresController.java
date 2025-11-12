package notes.quiz.app;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.*;

public class ViewScoresController {
    @FXML private Label titleLabel;
    @FXML private TableView<Score> scoresTable;
    @FXML private TableColumn<Score, String> usernameColumn;
    @FXML private TableColumn<Score, Integer> scoreColumn;

    @FXML
    private void initialize() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        scoreColumn.setCellValueFactory(new PropertyValueFactory<>("score"));
        loadScores();
    }

    private void loadScores() {
        scoresTable.getItems().clear();
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT u.username, COALESCE(SUM(q.score), 0) AS total_score " +
                                           "FROM Users u LEFT JOIN QuizResults q ON u.id = q.user_id " +
                                           "GROUP BY u.id, u.username");
            while (rs.next()) {
                scoresTable.getItems().add(new Score(
                    rs.getString("username"),
                    rs.getInt("total_score")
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AdminScreen.fxml"));
            Scene scene = new Scene(loader.load(), 300, 200);
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Admin");
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }
}