package university.communication;

import university.users.Manager;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class News implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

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

    public boolean editTitle(String title) {
        if (title == null || title.trim().isEmpty()) return false;
        this.title = title;
        return true;
    }

    public boolean editContent(String content) {
        return edit(content);
    }

    public boolean edit(String title, String content) {
        if (title == null || title.trim().isEmpty()
                || content == null || content.trim().isEmpty()) {
            return false;
        }
        this.title = title;
        this.content = content;
        return true;
    }

    public String getNewsId() { return newsId; }
    public String getShortId() { return newsId.substring(0, 8); }
    public String getTitle() { return title; }
    public String getContent() { return content; }

    @Override
    public String toString() {
        return getShortId() + " | " + title + " - " + content
                + (published ? " (" + publishedAt.format(DISPLAY_DATE_FORMAT) + ")" : " (draft)");
    }
}
