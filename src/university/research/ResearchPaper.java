package university.research;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ResearchPaper implements Serializable, Comparable<ResearchPaper> {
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
    public int compareTo(ResearchPaper other) {
        int byDate = publicationDate.compareTo(other.publicationDate);
        if (byDate != 0) return byDate;
        return title.compareToIgnoreCase(other.title);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResearchPaper)) return false;
        ResearchPaper that = (ResearchPaper) o;
        return Objects.equals(doi, that.doi)
                && Objects.equals(title, that.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(doi, title);
    }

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
