package notes.quiz.app;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AdminScreenController {
    @FXML private Label titleLabel;

    @FXML
    private void manageQuestions() {
        try {
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ManageQuestions.fxml"));
            Scene scene = new Scene(loader.load(), 400, 400);
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Gérer les questions");
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void manageUsers() {
        try {
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ManageUsers.fxml"));
            Scene scene = new Scene(loader.load(), 400, 400);
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Gérer les utilisateurs");
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void viewScores() {
        try {
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ViewScores.fxml"));
            Scene scene = new Scene(loader.load(), 400, 400);
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Voir les scores");
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void logout() {
        try {
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Scene scene = new Scene(loader.load(), 300, 200);
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Connexion");
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }
}