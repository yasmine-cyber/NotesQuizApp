package notes.quiz.app;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizScreenController {
    @FXML private Label titleLabel;
    @FXML private Label questionLabel;
    @FXML private RadioButton option1;
    @FXML private RadioButton option2;
    @FXML private RadioButton option3;
    @FXML private RadioButton option4;
    @FXML private Label scoreLabel;
    @FXML private Button nextButton;

    private ToggleGroup toggleGroup;
    private List<QuizQuestion> questions;
    private int currentQuestionIndex = 0;
    private int correctAnswers = 0;
    private int userId;

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @FXML
    private void initialize() {
        toggleGroup = new ToggleGroup();
        option1.setToggleGroup(toggleGroup);
        option2.setToggleGroup(toggleGroup);
        option3.setToggleGroup(toggleGroup);
        option4.setToggleGroup(toggleGroup);

        loadQuestions();
        if (questions == null || questions.isEmpty()) {
            titleLabel.setText("Aucune question disponible.");
            nextButton.setDisable(true);
        } else {
            showQuestion();
        }
    }

    private void loadQuestions() {
        questions = new ArrayList<>();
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
                questions.add(new QuizQuestion(
                    rs.getInt("id"),
                    rs.getString("question"),
                    options,
                    rs.getInt("correct_option")
                ));
            }
            conn.close();
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }

    private void showQuestion() {
        if (currentQuestionIndex < questions.size()) {
            QuizQuestion q = questions.get(currentQuestionIndex);
            questionLabel.setText(q.getQuestion());
            option1.setText(q.getOptions()[0]);
            option2.setText(q.getOptions()[1]);
            option3.setText(q.getOptions()[2]);
            option4.setText(q.getOptions()[3]);
            toggleGroup.selectToggle(null);
            nextButton.setText(currentQuestionIndex == questions.size() - 1 ? "Terminer" : "Suivant");
        } else {
            finishQuiz();
        }
    }

    @FXML
    private void nextQuestion() {
        if (toggleGroup.getSelectedToggle() != null) {
            int selectedOption = toggleGroup.getToggles().indexOf(toggleGroup.getSelectedToggle());
            if (selectedOption == questions.get(currentQuestionIndex).getCorrectOption()) {
                correctAnswers++;
            }
            currentQuestionIndex++;
            showQuestion();
        } else {
            titleLabel.setText("Sélectionnez une réponse !");
        }
    }

    @FXML
    private void finishQuiz() {
        scoreLabel.setText("Score final : " + correctAnswers + "/" + questions.size());
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/notes_db?useSSL=false", "root", "");
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO QuizResults (user_id, score) VALUES (?, ?)");
            stmt.setInt(1, userId);
            stmt.setInt(2, correctAnswers * 10);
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MainScreen.fxml"));
            Scene scene = new Scene(loader.load(), 400, 300);
            MainScreenController controller = loader.getController();
            controller.setUserId(userId);
            stage.setScene(scene);
            stage.setTitle("Notes & Quiz App - Tableau de bord");
        } catch (Exception e) {
            titleLabel.setText("Erreur : " + e.getMessage());
        }
    }
}