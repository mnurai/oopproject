package university.research;

import university.academic.School;
import university.exceptions.NonResearcherException;
import university.users.Employee;
import university.users.Student;
import university.users.User;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class ResearcherRole extends User implements Researcher {
    private static final long serialVersionUID = 1L;

    private User baseUser;
    private ResearchProfile researchProfile;

    public ResearcherRole(User baseUser) {
        super(baseUser.getId(), baseUser.getUsername(), baseUser.getPassword(), baseUser.getEmail());
        this.baseUser = baseUser;
        this.researchProfile = new ResearchProfile(baseUser.getId());
    }

    public User getBaseUser() {
        return baseUser;
    }

    public School getSchool() {
        if (baseUser instanceof Employee) {
            return ((Employee) baseUser).getDepartment().getSchool();
        }
        if (baseUser instanceof Student) {
            return ((Student) baseUser).getMajor().getSchool();
        }
        return null;
    }

    @Override
    public String getResearcherName() {
        return baseUser.getName();
    }

    @Override
    public List<ResearchPaper> getPapers() {
        return researchProfile.getPapers();
    }

    @Override
    public List<ResearchProject> getProjects() {
        return researchProfile.getProjects();
    }

    @Override
    public void addPaper(ResearchPaper paper) {
        researchProfile.addPaper(paper);
    }

    @Override
    public boolean joinProject(ResearchProject project) {
        try {
            boolean joined = project.addParticipant((Researcher) this);
            if (joined) {
                researchProfile.addProject(project);
            }
            return joined;
        } catch (NonResearcherException e) {
            return false;
        }
    }

    @Override
    public void printPapers(Comparator<ResearchPaper> comparator) {
        researchProfile.getPapers().stream()
                .sorted(comparator)
                .forEach(System.out::println);
    }

    @Override
    public int calculateHIndex() {
        return researchProfile.calculateHIndex();
    }

    @Override
    public void executeMenu(Scanner scanner) {
        baseUser.executeMenu(scanner);
    }

    @Override
    public String toString() {
        return baseUser + ", researcher h-index=" + calculateHIndex();
    }
}
