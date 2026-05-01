package university.academic;

import java.io.Serializable;
import java.util.Objects;

public class Major implements Serializable {
    private static final long serialVersionUID = 1L;

    private String majorCode;
    private String name;
    private School school;

    public Major() {
        this("", "", null);
    }

    public Major(String majorCode, String name, School school) {
        this.majorCode = majorCode;
        this.name = name;
        this.school = school;
    }

    public String getMajorCode() { return majorCode; }
    public String getName() { return name; }
    public School getSchool() { return school; }

    @Override
    public String toString() {
        return majorCode + " - " + name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Major)) return false;
        Major major = (Major) o;
        return Objects.equals(majorCode, major.majorCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(majorCode);
    }
}
