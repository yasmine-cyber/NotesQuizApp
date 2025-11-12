package notes.quiz.app;

public class Note {
    private String title;
    private String category;
    private String content;
    private String createdAt;

    public Note(String title, String category, String content, String createdAt) {
        this.title = title;
        this.category = category;
        this.content = content;
        this.createdAt = createdAt;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getContent() {
        return content;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}