import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CSVService {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void exportTasks(List<Task> tasks, String fileName) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(fileName))) {
            writer.write("id,title,duration,deadline,priority,status,scheduled_start,scheduled_end");
            writer.newLine();
            for (Task task : tasks) {
                writer.write(task.getId() + ",\"" + task.getTitle().replace("\"", "\"\"") + "\","
                        + task.getDuration() + "," + FORMAT.format(task.getDeadline()) + ","
                        + task.getPriority() + "," + task.getStatus() + ","
                        + (task.getScheduledStart() == null ? "" : FORMAT.format(task.getScheduledStart())) + ","
                        + (task.getScheduledEnd() == null ? "" : FORMAT.format(task.getScheduledEnd())));
                writer.newLine();
            }
        }
    }
}
