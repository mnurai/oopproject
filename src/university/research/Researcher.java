package university.research;

import java.util.Comparator;
import java.util.List;

public interface Researcher {
    String getResearcherName();
    List<ResearchPaper> getPapers();
    List<ResearchProject> getProjects();
    void addPaper(ResearchPaper paper);
    boolean joinProject(ResearchProject project);
    void printPapers(Comparator<ResearchPaper> comparator);
    int calculateHIndex();
}
