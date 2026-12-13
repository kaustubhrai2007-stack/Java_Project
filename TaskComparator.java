import java.util.Comparator;

public class TaskComparator implements Comparator<Task> {
    @Override
    public int compare(Task first, Task second) {
        int priorityCompare = Integer.compare(priorityValue(first.getPriority()),
                priorityValue(second.getPriority()));
        if (priorityCompare != 0) return priorityCompare;
        return first.getDeadline().compareTo(second.getDeadline());
    }

    private int priorityValue(String priority) {
        switch (priority) {
            case "HIGH": return 1;
            case "MEDIUM": return 2;
            default: return 3;
        }
    }
}
