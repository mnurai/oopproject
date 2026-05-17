package university.comparators;

import java.util.Comparator;

import university.research.ResearchPaper;

public class PaperDateComparator implements Comparator<ResearchPaper> {
    @Override
    public int compare(ResearchPaper p1, ResearchPaper p2) {
        return p1.getPublicationDate().compareTo(p2.getPublicationDate());
    }
}
