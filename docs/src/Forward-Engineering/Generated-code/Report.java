import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Report {
    private int reportId;
    private String reportType;
    private Date generatedDate;
    private List<Task> tasks = new ArrayList<>();

    public void generateReport() {}
    public void exportPDF() {}
}
