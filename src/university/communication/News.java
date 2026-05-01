package university.communication;

import university.users.Manager;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class News implements Serializable {
    private static final long serialVersionUID = 1L;

    private String newsId;
    protected String title;
    protected String content;
    protected LocalDateTime publishedAt;
    protected Manager author;
    private boolean published;

    public News() {
        this("", "", null);
    }

    public News(String title, String content, Manager author) {
        this.newsId = UUID.randomUUID().toString();
        this.title = title;
        this.content = content;
        this.author = author;
        this.published = false;
    }

    public boolean publish() {
        this.publishedAt = LocalDateTime.now();
        this.published = true;
        return true;
    }

    public boolean edit(String content) {
        if (content == null || content.trim().isEmpty()) return false;
        this.content = content;
        return true;
    }

    @Override
    public String toString() {
        return title + " - " + content + (published ? " (" + publishedAt + ")" : " (draft)");
    }
}
