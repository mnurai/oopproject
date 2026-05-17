package university.comparators;

import java.util.Comparator;

import university.research.ResearchPaper;

public class PaperCitationsComparator implements Comparator<ResearchPaper> {
    @Override
    public int compare(ResearchPaper p1, ResearchPaper p2) {
        return Integer.compare(p1.getCitations(), p2.getCitations());
    }
}
