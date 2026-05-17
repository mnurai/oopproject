package university.research;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import university.comparators.PaperCitationsComparator;

public class ResearchProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ownerId;
    private int hIndex;
    private List<ResearchPaper> papers;
    private List<ResearchProject> projects;

    public ResearchProfile(String ownerId) {
        this.ownerId = ownerId;
        this.papers = new ArrayList<>();
        this.projects = new ArrayList<>();
        this.hIndex = 0;
    }

    public List<ResearchPaper> getPapers() { return papers; }
    public List<ResearchProject> getProjects() { return projects; }

    public boolean addPaper(ResearchPaper paper) {
        return papers.add(paper);
    }

    public boolean addProject(ResearchProject project) {
        if (project == null || projects.contains(project)) return false;
        return projects.add(project);
    }

    public int calculateHIndex() {
        if (papers.isEmpty()) return 0;
        papers.sort(new PaperCitationsComparator().reversed());
        int h = 0;
        for (int i = 0; i < papers.size(); i++) {
            if (papers.get(i).getCitations() >= i + 1) {
                h = i + 1;
            } else {
                break;
            }
        }
        this.hIndex = h;
        return h;
    }
}
