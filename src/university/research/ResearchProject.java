package university.research;

import java.io.Serializable;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import university.exceptions.NonResearcherException;
import university.users.User;

public class ResearchProject implements Serializable {
    private static final long serialVersionUID = 1L;

    private String topic;
    private String description;
    private ProjectStatus status;
    private Set<Researcher> participants;
    private List<ResearchPaper> publishedPapers;

    public ResearchProject(String topic, String description) {
        this.topic = topic;
        this.description = description;
        this.status = ProjectStatus.PLANNED;
        this.participants = new HashSet<>();
        this.publishedPapers = new ArrayList<>();
    }

    public String getTopic() { return topic; }
    public String getDescription() { return description; }
    public ProjectStatus getStatus() { return status; }
    public Set<Researcher> getParticipants() { return participants; }
    public List<ResearchPaper> getPublishedPapers() { return publishedPapers; }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public boolean addParticipant(User user) throws NonResearcherException {
        if (!(user instanceof Researcher)) {
            throw new NonResearcherException("User " + user.getName() + " is not a researcher!");
        }
        return participants.add((Researcher) user);
    }

    public boolean addParticipant(Researcher researcher) throws NonResearcherException {
        if (researcher == null) {
            throw new NonResearcherException("Null participant is not a researcher!");
        }
        return participants.add(researcher);
    }

    public boolean addPublishedPaper(ResearchPaper paper) {
        return publishedPapers.add(paper);
    }

    @Override
    public String toString() {
        return "ResearchProject{" +
                "topic='" + topic + '\'' +
                ", status=" + status +
                ", participants=" + participants.size() +
                ", papers=" + publishedPapers.size() +
                '}';
    }
}
