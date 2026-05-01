package university.research;

import java.util.Comparator;

public class PaperCitationsComparator implements Comparator<ResearchPaper> {
    @Override
    public int compare(ResearchPaper p1, ResearchPaper p2) {
        return Integer.compare(p1.getCitations(), p2.getCitations());
    }
}
