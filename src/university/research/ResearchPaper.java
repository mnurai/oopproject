package university.research;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

public class ResearchPaper implements Serializable {
    private static final long serialVersionUID = 1L;

    private String title;
    private List<Researcher> authors;
    private String journal;
    private int pages;
    private LocalDate publicationDate;
    private String doi;
    private int citations;

    public ResearchPaper(String title, List<Researcher> authors, String journal, int pages, LocalDate pubDate, String doi, int citations) {
        this.title = title;
        this.authors = authors;
        this.journal = journal;
        this.pages = pages;
        this.publicationDate = pubDate;
        this.doi = doi;
        this.citations = citations;
    }

    public String getTitle() { return title; }
    public List<Researcher> getAuthors() { return authors; }
    public String getJournal() { return journal; }
    public LocalDate getPublicationDate() { return publicationDate; }
    public String getDoi() { return doi; }
    public int getCitations() { return citations; }
    public int getPages() { return pages; }

    @Override
    public String toString() {
        return "ResearchPaper{" +
                "title='" + title + '\'' +
                ", journal='" + journal + '\'' +
                ", pages=" + pages +
                ", publicationDate=" + publicationDate +
                ", citations=" + citations +
                '}';
    }
}
