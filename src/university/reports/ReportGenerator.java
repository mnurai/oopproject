package university.reports;

import java.io.*;
import java.util.*;

/**
 * 
 */
public class ReportGenerator {

    /**
     * Default constructor
     */
    public ReportGenerator() {
    }

    /**
     * @return
     */
    public Report generateReport() {
        return new MarksReport();
    }

}
