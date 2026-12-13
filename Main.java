import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        try {
            DBConnection.getConnection().close();
            System.out.println("MySQL connected successfully.");
        } catch (SQLException e) {
            System.out.println("Database connection failed. Check MySQL, Connector/J and DB settings.");
            System.out.println("Details: " + e.getMessage());
            return;
        }

        int choice = 0;
        while (choice != 10) {
            showMenu();
            try {
                choice = readInt("Enter choice: ");
                switch (choice) {
                    case 1: addTask(manager); break;
                    case 2: manager.displayTasks(); break;
                    case 3: manager.generateSchedule(readDateTime("Schedule start (yyyy-MM-dd HH:mm): ")); break;
                    case 4: manager.delayTask(readInt("Task ID: "), readInt("Delay in minutes: ")); break;
                    case 5: manager.detectConflicts(); break;
                    case 6: deleteTask(manager); break;
                    case 7: manager.markCompleted(readInt("Task ID to mark completed: ")); break;
                    case 8: manager.showReport(); break;
                    case 9: exportTasks(manager); break;
                    case 10: System.out.println("Thank you for using the Schedule Optimizer."); break;
                    default: System.out.println("Choose a number from 1 to 10.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use yyyy-MM-dd HH:mm.");
            } catch (InvalidTaskException e) {
                System.out.println("Validation error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (java.io.IOException e) {
                System.out.println("File error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Input error: " + e.getMessage());
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n============================================");
        System.out.println("       INTELLIGENT DAILY SCHEDULE OPTIMIZER");
        System.out.println("============================================");
        System.out.println("1. Add New Task");
        System.out.println("2. View All Tasks");
        System.out.println("3. Generate Optimized Schedule");
        System.out.println("4. Delay a Task and Recalculate");
        System.out.println("5. Detect Scheduling Conflicts");
        System.out.println("6. Delete Task");
        System.out.println("7. Mark Task as Completed");
        System.out.println("8. View Productivity Report");
        System.out.println("9. Export Tasks to CSV");
        System.out.println("10. Exit");
        System.out.println("============================================");
    }

    private static void addTask(TaskManager manager) throws SQLException, InvalidTaskException {
        System.out.print("Task title: ");
        String title = sc.nextLine().trim();
        int duration = readInt("Duration in minutes: ");
        LocalDateTime deadline = readDateTime("Deadline (yyyy-MM-dd HH:mm): ");
        String priority = readPriority();
        manager.addTask(new Task(title, duration, deadline, priority));
    }

    private static void deleteTask(TaskManager manager) throws SQLException {
        if (manager.deleteTask(readInt("Task ID to delete: "))) System.out.println("Task deleted.");
        else System.out.println("Task ID not found.");
    }

    private static void exportTasks(TaskManager manager) throws SQLException, java.io.IOException {
        new CSVService().exportTasks(manager.getTasks(), "tasks_export.csv");
        System.out.println("Tasks exported to tasks_export.csv in the project folder.");
    }

    private static String readPriority() {
        System.out.print("Priority (HIGH/MEDIUM/LOW): ");
        return sc.nextLine().trim().toUpperCase();
    }

    private static int readInt(String message) {
        System.out.print(message);
        return Integer.parseInt(sc.nextLine().trim());
    }

    private static LocalDateTime readDateTime(String message) {
        System.out.print(message);
        return LocalDateTime.parse(sc.nextLine().trim(), FORMAT);
    }
}
