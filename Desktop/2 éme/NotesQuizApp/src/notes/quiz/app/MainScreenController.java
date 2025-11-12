package notes.quiz.app;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MainScreenController {
    @FXML private Label welcomeLabel;

    private int userId;

    
    public void setUserId(int userId) {
        this.userId = userId;
    }

    @FXML
    private void goToNotes() {
        try {
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("NotesScreen.fxml"));
            Scene scene = new Scene(loader.load(), 400, 400);
            NotesScreenController controller = loader.getController();
            if (controller != null) {
                controller.setUserId(userId); // Passer l'userId à NotesScreenController
            }
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Gestion des notes");
        } catch (Exception e) {
            welcomeLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void goToQuiz() {
        try {
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("QuizScreen.fxml"));
            Scene scene = new Scene(loader.load(), 400, 300);
            QuizScreenController controller = loader.getController();
            if (controller != null) {
                controller.setUserId(userId); // Passer l'userId à QuizScreenController
            }
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Quiz");
        } catch (Exception e) {
            welcomeLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void logout() {
        try {
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Scene scene = new Scene(loader.load(), 300, 200);
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Connexion");
        } catch (Exception e) {
            welcomeLabel.setText("Erreur : " + e.getMessage());
        }
    }
}