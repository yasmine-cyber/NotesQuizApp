package notes.quiz.app;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.sql.*;

public class ManageUsersController {
    @FXML private Label titleLabel;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> roleColumn;
    @FXML private TableColumn<User, Void> actionColumn;

    @FXML
    private void initialize() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        actionColumn.setCellFactory(col -> new TableCell<>() {
            private final Button editButton = new Button("Modifier");
            private final Button deleteButton = new Button("Supprimer");

            {
                editButton.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    usernameField.setText(user.getUsername());
                    passwordField.setText(user.getPassword());
                    roleCombo.setValue(user.getRole());
                });
                deleteButton.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    deleteUser(user.getId());
                    loadUsers();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(5, editButton, deleteButton);
                    setGraphic(hbox);
                }
            }
        });
        loadUsers();
    }

    private void loadUsers() {
        usersTable.getItems().clear();
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM Users");
            while (rs.next()) {
                usersTable.getItems().add(new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("role")
                ));
            }
            conn.close();
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void addUser() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String role = roleCombo.getValue();
        if (username.isEmpty() || password.isEmpty() || role == null) {
            titleLabel.setText("Remplissez tous les champs !");
            return;
        }
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO Users (username, password, role) VALUES (?, ?, ?)");
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role);
            stmt.executeUpdate();
            conn.close();
            loadUsers();
            usernameField.clear();
            passwordField.clear();
            roleCombo.setValue(null);
            titleLabel.setText("Utilisateur ajouté avec succès.");
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }

    private void deleteUser(int userId) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM Users WHERE id = ?");
            stmt.setInt(1, userId);
            stmt.executeUpdate();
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