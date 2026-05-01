package university.research;

import java.util.Comparator;

public class PaperPagesComparator implements Comparator<ResearchPaper> {
    @Override
    public int compare(ResearchPaper p1, ResearchPaper p2) {
        return Integer.compare(p1.getPages(), p2.getPages());
    }
}
