import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.stream.Collectors;

public class TaskManager {
    private final TaskDAO taskDAO = new TaskDAO();

    public void addTask(Task task) throws SQLException, InvalidTaskException {
        validateTask(task);
        int id = taskDAO.addTask(task);
        if (id > 0) System.out.println("Task added successfully. Task ID: " + id);
        else System.out.println("Task could not be added.");
    }

    public List<Task> getTasks() throws SQLException { return taskDAO.getAllTasks(); }

    public void displayTasks() throws SQLException {
        List<Task> tasks = getTasks();
        if (tasks.isEmpty()) { System.out.println("No tasks found."); return; }
        tasks.forEach(task -> System.out.println("\n------------------------------\n" + task));
    }

    public void generateSchedule(LocalDateTime dayStart) throws SQLException {
        List<Task> tasks = getTasks().stream()
                .filter(task -> "PENDING".equals(task.getStatus()))
                .collect(Collectors.toList());
        if (tasks.isEmpty()) { System.out.println("No pending tasks to schedule."); return; }

        PriorityQueue<Task> queue = new PriorityQueue<>(new TaskComparator());
        queue.addAll(tasks);
        taskDAO.clearSchedule();
        LocalDateTime current = dayStart;
        System.out.println("\n============== OPTIMIZED DAILY SCHEDULE ==============");
        while (!queue.isEmpty()) {
            Task task = queue.poll();
            LocalDateTime end = current.plusMinutes(task.getDuration());
            taskDAO.updateSchedule(task.getId(), current, end);
            System.out.println("\n" + task.getTitle() + " [" + task.getPriority() + "]");
            System.out.println("Start: " + current.toString().replace('T', ' '));
            System.out.println("End:   " + end.toString().replace('T', ' '));
            System.out.println(end.isAfter(task.getDeadline())
                    ? "WARNING: Deadline will be missed." : "Deadline: On time");
            current = end;
        }
        System.out.println("\nSchedule generated and saved in MySQL.");
    }

    public void delayTask(int taskId, int delayMinutes) throws SQLException, InvalidTaskException {
        if (delayMinutes <= 0) throw new InvalidTaskException("Delay must be greater than zero.");
        List<Task> tasks = getTasks();
        Task selected = tasks.stream().filter(t -> t.getId() == taskId).findFirst().orElse(null);
        if (selected == null) throw new InvalidTaskException("Task ID not found.");
        if (selected.getScheduledStart() == null || selected.getScheduledEnd() == null)
            throw new InvalidTaskException("Generate a schedule before delaying a task.");

        LocalDateTime oldEnd = selected.getScheduledEnd();
        taskDAO.updateSchedule(taskId, selected.getScheduledStart(), oldEnd.plusMinutes(delayMinutes));
        for (Task task : tasks) {
            if (task.getId() != taskId && task.getScheduledStart() != null
                    && !task.getScheduledStart().isBefore(oldEnd)) {
                taskDAO.updateSchedule(task.getId(), task.getScheduledStart().plusMinutes(delayMinutes),
                        task.getScheduledEnd().plusMinutes(delayMinutes));
            }
        }
        System.out.println("Schedule updated. Later tasks shifted by " + delayMinutes + " minutes.");
        showDeadlineWarnings();
    }

    public void detectConflicts() throws SQLException {
        List<Task> tasks = getTasks().stream()
                .filter(t -> t.getScheduledStart() != null && t.getScheduledEnd() != null)
                .collect(Collectors.toList());
        boolean found = false;
        for (int i = 0; i < tasks.size(); i++) {
            Task first = tasks.get(i);
            for (int j = i + 1; j < tasks.size(); j++) {
                Task second = tasks.get(j);
                if (first.getScheduledStart().isBefore(second.getScheduledEnd())
                        && second.getScheduledStart().isBefore(first.getScheduledEnd())) {
                    System.out.println("Overlap: " + first.getTitle() + " and " + second.getTitle());
                    found = true;
                }
            }
            if (first.getScheduledEnd().isAfter(first.getDeadline())) {
                System.out.println("Deadline conflict: " + first.getTitle());
                found = true;
            }
        }
        if (!found) System.out.println("No scheduling or deadline conflicts found.");
    }

    public void markCompleted(int id) throws SQLException, InvalidTaskException {
        if (!taskDAO.updateStatus(id, "COMPLETED")) throw new InvalidTaskException("Task ID not found.");
        System.out.println("Task marked as completed.");
    }

    public void showReport() throws SQLException {
        List<Task> tasks = getTasks();
        long completed = tasks.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count();
        long pending = tasks.stream().filter(t -> "PENDING".equals(t.getStatus())).count();
        int totalMinutes = tasks.stream().filter(t -> "PENDING".equals(t.getStatus()))
                .mapToInt(Task::getDuration).sum();
        System.out.println("\n========== TASK REPORT ==========");
        System.out.println("Total tasks: " + tasks.size());
        System.out.println("Completed: " + completed);
        System.out.println("Pending: " + pending);
        System.out.println("Pending workload: " + totalMinutes + " minutes");
        System.out.println("High priority pending: " + tasks.stream()
                .filter(t -> "PENDING".equals(t.getStatus()) && "HIGH".equals(t.getPriority())).count());
    }

    public boolean deleteTask(int id) throws SQLException { return taskDAO.deleteTask(id); }

    public void updateTask(int id, String title, int duration, LocalDateTime deadline,
                           String priority) throws SQLException, InvalidTaskException {
        Task task = new Task(id, title, duration, deadline, priority, "PENDING", null, null);
        validateTask(task);
        if (!taskDAO.updateTask(task)) throw new InvalidTaskException("Task ID not found.");
        System.out.println("Task updated successfully. Generate the schedule again to refresh timings.");
    }

    public List<Task> getPendingTasks() throws SQLException {
        return getTasks().stream().filter(t -> "PENDING".equals(t.getStatus()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private void showDeadlineWarnings() throws SQLException {
        getTasks().stream().filter(t -> t.getScheduledEnd() != null
                && t.getScheduledEnd().isAfter(t.getDeadline()))
                .forEach(t -> System.out.println("Deadline warning: " + t.getTitle()));
    }

    private void validateTask(Task task) throws InvalidTaskException {
        if (task.getTitle() == null || task.getTitle().trim().isEmpty())
            throw new InvalidTaskException("Task title cannot be empty.");
        if (task.getTitle().length() > 100)
            throw new InvalidTaskException("Task title cannot exceed 100 characters.");
        if (task.getDuration() <= 0 || task.getDuration() > 1440)
            throw new InvalidTaskException("Duration must be between 1 and 1440 minutes.");
        if (task.getDeadline() == null) throw new InvalidTaskException("Deadline is required.");
        if (task.getPriority() == null || (!task.getPriority().equals("HIGH")
                && !task.getPriority().equals("MEDIUM") && !task.getPriority().equals("LOW")))
            throw new InvalidTaskException("Priority must be HIGH, MEDIUM or LOW.");
    }
}
