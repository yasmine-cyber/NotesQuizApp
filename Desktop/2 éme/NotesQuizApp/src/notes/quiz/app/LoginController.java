package notes.quiz.app;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void login() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Remplissez tous les champs !");
            return;
        }

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Users WHERE username = ? AND password = ?");
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("id");
                String role = rs.getString("role");
                Stage stage = (Stage) usernameField.getScene().getWindow();
                if (role.equals("admin")) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("AdminScreen.fxml"));
                    Scene scene = new Scene(loader.load(), 300, 200);
                    stage.setScene(scene);
                    stage.setTitle("Notes & Quiz App - Admin");
                } else {
                    // Charger l'écran principal de l'étudiant (MainScreen)
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("MainScreen.fxml"));
                    Scene scene = new Scene(loader.load(), 400, 400);
                    MainScreenController controller = loader.getController();
                    controller.setUserId(userId); // Passer l'ID à MainScreenController
                    stage.setScene(scene);
                    stage.setTitle("Notes & Quiz App - Étudiant");
                }
            } else {
                errorLabel.setText("Nom d'utilisateur ou mot de passe incorrect !");
            }
            conn.close();
        } catch (Exception e) {
            errorLabel.setText("Erreur : " + e.getMessage());
        }
    }
}