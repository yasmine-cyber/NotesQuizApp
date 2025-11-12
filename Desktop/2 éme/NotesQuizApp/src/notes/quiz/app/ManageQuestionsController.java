package notes.quiz.app;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.sql.*;

public class ManageQuestionsController {
    @FXML private Label titleLabel;
    @FXML private TextField questionField;
    @FXML private TextField option1Field;
    @FXML private TextField option2Field;
    @FXML private TextField option3Field;
    @FXML private TextField option4Field;
    @FXML private ComboBox<String> correctOptionCombo;
    @FXML private TableView<QuizQuestion> questionsTable;
    @FXML private TableColumn<QuizQuestion, String> questionColumn;
    @FXML private TableColumn<QuizQuestion, Void> actionColumn;

    @FXML
    private void initialize() {
        try {
            // Configuration des colonnes du TableView
            questionColumn.setCellValueFactory(new PropertyValueFactory<>("question"));
            actionColumn.setCellFactory(col -> new TableCell<>() {
                private final Button editButton = new Button("Modifier");
                private final Button deleteButton = new Button("Supprimer");

                {
                    editButton.setOnAction(event -> {
                        QuizQuestion q = getTableView().getItems().get(getIndex());
                        questionField.setText(q.getQuestion());
                        option1Field.setText(q.getOptions()[0]);
                        option2Field.setText(q.getOptions()[1]);
                        option3Field.setText(q.getOptions()[2]);
                        option4Field.setText(q.getOptions()[3]);
                        correctOptionCombo.setValue("Option " + (q.getCorrectOption() + 1));
                    });
                    deleteButton.setOnAction(event -> {
                        QuizQuestion q = getTableView().getItems().get(getIndex());
                        deleteQuestion(q.getId());
                        loadQuestions();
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
            loadQuestions();
        } catch (Exception e) {
            titleLabel.setText("Erreur d'initialisation : " + e.getMessage());
        }
    }

    private void loadQuestions() {
        questionsTable.getItems().clear();
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM QuizQuestions");
            while (rs.next()) {
                String[] options = new String[]{
                    rs.getString("option1"),
                    rs.getString("option2"),
                    rs.getString("option3"),
                    rs.getString("option4")
                };
                questionsTable.getItems().add(new QuizQuestion(
                    rs.getInt("id"),
                    rs.getString("question"),
                    options,
                    rs.getInt("correct_option")
                ));
            }
            conn.close();
        } catch (SQLException e) {
            titleLabel.setText("Erreur de base de données : " + e.getMessage());
        } catch (Exception e) {
            titleLabel.setText("Erreur inattendue : " + e.getMessage());
        }
    }

    @FXML
    private void addQuestion() {
        String question = questionField.getText();
        String option1 = option1Field.getText();
        String option2 = option2Field.getText();
        String option3 = option3Field.getText();
        String option4 = option4Field.getText();
        String correctOptionStr = correctOptionCombo.getValue();

        if (question.isEmpty() || option1.isEmpty() || option2.isEmpty() || option3.isEmpty() || option4.isEmpty() || correctOptionStr == null) {
            titleLabel.setText("Remplissez tous les champs !");
            return;
        }

        int correctOption;
        try {
            correctOption = Integer.parseInt(correctOptionStr.split(" ")[1]) - 1;
        } catch (Exception e) {
            titleLabel.setText("Erreur : Sélection de la bonne réponse invalide.");
            return;
        }

        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO QuizQuestions (question, option1, option2, option3, option4, correct_option) VALUES (?, ?, ?, ?, ?, ?)");
            stmt.setString(1, question);
            stmt.setString(2, option1);
            stmt.setString(3, option2);
            stmt.setString(4, option3);
            stmt.setString(5, option4);
            stmt.setInt(6, correctOption);
            stmt.executeUpdate();
            conn.close();
            loadQuestions();
            questionField.clear();
            option1Field.clear();
            option2Field.clear();
            option3Field.clear();
            option4Field.clear();
            correctOptionCombo.setValue(null);
            titleLabel.setText("Question ajoutée avec succès.");
        } catch (SQLException e) {
            titleLabel.setText("Erreur de base de données : " + e.getMessage());
        } catch (Exception e) {
            titleLabel.setText("Erreur inattendue : " + e.getMessage());
        }
    }

    private void deleteQuestion(int questionId) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM QuizQuestions WHERE id = ?");
            stmt.setInt(1, questionId);
            stmt.executeUpdate();
            conn.close();
        } catch (SQLException e) {
            titleLabel.setText("Erreur de suppression : " + e.getMessage());
        } catch (Exception e) {
            titleLabel.setText("Erreur inattendue : " + e.getMessage());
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
            titleLabel.setText("Erreur lors du retour : " + e.getMessage());
        }
    }
}