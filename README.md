# Intelligent Daily Schedule Optimizer

A Java console application that helps users record tasks, prioritize pending work, generate a daily schedule, identify deadline conflicts and review productivity. It uses Java OOP, Collections, Stream API, exception handling, JDBC/MySQL and CSV file writing.

## Features

1. Add tasks with title, duration, deadline and priority.
2. View tasks stored in MySQL.
3. Generate an optimized sequential schedule. HIGH priority tasks come first, then MEDIUM and LOW; earlier deadlines break ties.
4. Delay a scheduled task and shift later tasks.
5. Detect overlapping schedules and missed deadlines.
6. Delete tasks and mark tasks completed.
7. Generate a productivity report using Stream API.
8. Export task records to a CSV file.

## Technologies and Java concepts

- OOP: `Task`, `TaskManager`, `TaskDAO`, `DBConnection`, `CSVService` and custom exception classes.
- Collections: `ArrayList`, `List` and `PriorityQueue`.
- Sorting: custom `Comparator` implementation in `TaskComparator`.
- Stream API: filtering pending/completed tasks, counting and calculating workload.
- Exception handling: checked `SQLException`/`IOException`, input validation and `InvalidTaskException`.
- JDBC: `Connection`, `PreparedStatement`, `ResultSet`, CRUD operations and parameter binding.
- File handling: CSV export using `BufferedWriter` and try-with-resources.
- Date/time: `LocalDateTime` for deadlines and schedule intervals.

## Requirements

- JDK 11 or newer (JDK 17 recommended; `Path.of` requires Java 11+).
- MySQL Server and MySQL Workbench.
- MySQL Connector/J.
- IntelliJ IDEA, Eclipse, VS Code or terminal.

## Database setup

1. Open MySQL Workbench.
2. Run `database/schedule_optimizer.sql`.
3. If you are upgrading the earlier version of this project, run the two commented `ALTER TABLE` statements in that file once. Skip them for a fresh database.

## Configure database connection

The application reads these environment variables:

- `SCHEDULE_DB_URL` (default: `jdbc:mysql://localhost:3306/schedule_optimizer`)
- `SCHEDULE_DB_USER` (default: `root`)
- `SCHEDULE_DB_PASSWORD` (default: empty)

Set your own password in your operating system or IDE run configuration. Do not put database passwords in source code or GitHub.

Windows PowerShell example for the current terminal:

```powershell
$env:SCHEDULE_DB_USER="root"
$env:SCHEDULE_DB_PASSWORD="your_mysql_password"
```

## Add MySQL Connector/J

Download MySQL Connector/J from https://dev.mysql.com/downloads/connector/j/ and place the JAR in a `lib` folder in the project root.

### IntelliJ IDEA

1. Open the project folder.
2. Go to File > Project Structure > Modules > Dependencies.
3. Add the Connector/J JAR from `lib`.
4. Run `src/Main.java`.

### Terminal on Windows

Replace the JAR name with the exact downloaded version:

```bat
javac -cp "lib/mysql-connector-j-9.x.x.jar" -d out src\*.java
java -cp "out;lib/mysql-connector-j-9.x.x.jar" Main
```

Use `:` instead of `;` in the classpath on macOS/Linux.

## Suggested test cases

| Test | Input/action | Expected result |
|---|---|---|
| Add valid task | Title, positive duration, valid deadline, HIGH | Task saved with generated ID |
| Empty title | Leave title blank | Validation message; no row inserted |
| Invalid duration | Enter 0 or a negative number | Validation message; no row inserted |
| Invalid date | Use an incorrect date format | Date format message |
| Invalid priority | Enter URGENT | Validation message; no row inserted |
| Schedule tasks | Add different priorities and generate schedule | HIGH, MEDIUM, LOW order; deadline warnings shown |
| Delay task | Delay an already scheduled task | Later tasks are shifted |
| Complete task | Mark a valid task completed | Status becomes COMPLETED |
| Productivity report | View report | Total, completed, pending and pending minutes shown |
| CSV export | Select export | `tasks_export.csv` created in working directory |
| Delete task | Delete an existing ID | Record removed from database |

## Project structure

```text
IntelligentDailyScheduleOptimizer/
├── src/
│   ├── Main.java
│   ├── Task.java
│   ├── TaskManager.java
│   ├── TaskDAO.java
│   ├── DBConnection.java
│   ├── TaskComparator.java
│   ├── InvalidTaskException.java
│   └── CSVService.java
├── database/
│   └── schedule_optimizer.sql
├── README.md
└── .gitignore
```

## Scheduling logic

The application currently uses a priority-based sequential scheduling approach, not machine learning or an AI prediction model. Pending tasks are inserted into a `PriorityQueue`. `TaskComparator` orders HIGH before MEDIUM before LOW and uses the earlier deadline when priorities match. Each task is placed after the previous task based on its duration. If its calculated end time exceeds its deadline, the application displays a warning.

## Limitations and possible future work

- It currently creates a single sequential schedule from a user-selected start time; breaks, working-hour limits and recurring tasks are not modelled.
- It flags missed deadlines but does not automatically shorten tasks or change their priority.
- CSV export is implemented; CSV import can be added as a future extension.
- JDBC/MySQL is the persistent storage layer. A live database connection is required to run the application.

## GitHub submission checklist

- Add your actual team member names and contributions here.
- Include screenshots of the running program and MySQL table.
- Commit source changes regularly with meaningful commit messages.
- Never upload credentials, local IDE workspace files or compiled `.class` files.
- Ensure each team member can explain the schedule comparator, priority queue, DAO, SQL statements, exception handling and Stream API report.

**Academic integrity:** Use this as a development baseline, run it yourself, understand each class, and make meaningful contributions before submission. The CE4 notice states that work submitted directly from AI tools without significant personal contribution can receive zero.
