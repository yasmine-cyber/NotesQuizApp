package notes.quiz.app;

public class QuizQuestion {
    private int id;
    private String question;
    private String[] options;
    private int correctOption;

    // Constructeur pour ManageQuestionsController (avec id)
    public QuizQuestion(int id, String question, String[] options, int correctOption) {
        this.id = id;
        this.question = question;
        this.options = options;
        this.correctOption = correctOption;
    }

    // Constructeur existant pour QuizScreenController (sans id, par défaut id = 0)
    public QuizQuestion(String question, String[] options, int correctOption) {
        this(0, question, options, correctOption);
    }

    public int getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String[] getOptions() {
        return options;
    }

    public int getCorrectOption() {
        return correctOption;
    }
}