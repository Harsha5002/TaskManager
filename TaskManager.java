import java.util.*;
import java.io.*;
import java.time.LocalDate;

// Task Manager — a simple productivity app built in Java
// Harsha Paul — this project helped me understand file I/O and CRUD operations
// Features: Add, View, Complete, Delete tasks + save to file so data persists

public class TaskManager {

    // Every task has an id, title, priority, due date, and status
    static class Task {
        int id;
        String title;
        String priority; // HIGH, MEDIUM, LOW
        String dueDate;
        boolean isCompleted;

        Task(int id, String title, String priority, String dueDate) {
            this.id = id;
            this.title = title;
            this.priority = priority.toUpperCase();
            this.dueDate = dueDate;
            this.isCompleted = false;
        }

        // Convert task to a line for saving in file
        String toFileString() {
            return id + "," + title + "," + priority + "," + dueDate + "," + isCompleted;
        }

        // Rebuild task object from a saved file line
        static Task fromFileString(String line) {
            String[] parts = line.split(",", 5);
            Task t = new Task(
                Integer.parseInt(parts[0]),
                parts[1],
                parts[2],
                parts[3]
            );
            t.isCompleted = Boolean.parseBoolean(parts[4]);
            return t;
        }

        @Override
        public String toString() {
            String status = isCompleted ? "✓ Done" : "○ Pending";
            return String.format("[%d] %-30s | %s | Due: %s | %s",
                id, title, priority, dueDate, status);
        }
    }

    static List<Task> tasks = new ArrayList<>();
    static int nextId = 1;
    static final String FILE_NAME = "tasks.txt";

    public static void main(String[] args) {
        loadFromFile(); // load saved tasks when app starts

        Scanner sc = new Scanner(System.in);
        int choice;

        System.out.println("╔══════════════════════════╗");
        System.out.println("║     TASK MANAGER v1.0    ║");
        System.out.println("╚══════════════════════════╝");

        do {
            System.out.println("\n1. Add Task");
            System.out.println("2. View All Tasks");
            System.out.println("3. Mark Task as Complete");
            System.out.println("4. Delete Task");
            System.out.println("5. View by Priority");
            System.out.println("6. Exit");
            System.out.print("\nYour choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> addTask(sc);
                case 2 -> viewAllTasks();
                case 3 -> markComplete(sc);
                case 4 -> deleteTask(sc);
                case 5 -> viewByPriority(sc);
                case 6 -> {
                    saveToFile();
                    System.out.println("Tasks saved. Goodbye!");
                }
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 6);

        sc.close();
    }

    // ── CRUD Operations ──

    static void addTask(Scanner sc) {
        System.out.print("Task title: ");
        String title = sc.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("Title cannot be empty.");
            return;
        }

        System.out.print("Priority (HIGH / MEDIUM / LOW): ");
        String priority = sc.nextLine().trim();

        if (!priority.equalsIgnoreCase("HIGH") &&
            !priority.equalsIgnoreCase("MEDIUM") &&
            !priority.equalsIgnoreCase("LOW")) {
            System.out.println("Invalid priority. Setting to MEDIUM.");
            priority = "MEDIUM";
        }

        System.out.print("Due date (e.g. 2026-05-15): ");
        String dueDate = sc.nextLine().trim();

        Task task = new Task(nextId++, title, priority, dueDate);
        tasks.add(task);
        saveToFile(); // auto-save after every change
        System.out.println("Task added: " + task);
    }

    static void viewAllTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found. Add some!");
            return;
        }

        System.out.println("\n--- All Tasks ---");
        // show pending first, then completed
        tasks.stream()
            .filter(t -> !t.isCompleted)
            .forEach(System.out::println);

        tasks.stream()
            .filter(t -> t.isCompleted)
            .forEach(System.out::println);
    }

    static void markComplete(Scanner sc) {
        viewAllTasks();
        System.out.print("\nEnter task ID to mark complete: ");
        int id = sc.nextInt();
        sc.nextLine();

        Task task = findById(id);
        if (task == null) {
            System.out.println("Task not found.");
            return;
        }
        if (task.isCompleted) {
            System.out.println("Task already completed.");
            return;
        }

        task.isCompleted = true;
        saveToFile();
        System.out.println("Marked as complete: " + task.title);
    }

    static void deleteTask(Scanner sc) {
        viewAllTasks();
        System.out.print("\nEnter task ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine();

        Task task = findById(id);
        if (task == null) {
            System.out.println("Task not found.");
            return;
        }

        tasks.remove(task);
        saveToFile();
        System.out.println("Deleted: " + task.title);
    }

    static void viewByPriority(Scanner sc) {
        System.out.print("Enter priority (HIGH / MEDIUM / LOW): ");
        String priority = sc.nextLine().trim().toUpperCase();

        System.out.println("\n--- " + priority + " Priority Tasks ---");
        tasks.stream()
            .filter(t -> t.priority.equals(priority))
            .forEach(System.out::println);
    }

    // ── File I/O — this is what makes the app useful ──

    static void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            writer.write(String.valueOf(nextId)); // save nextId too
            writer.newLine();
            for (Task t : tasks) {
                writer.write(t.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving tasks: " + e.getMessage());
        }
    }

    static void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return; // first time running, no file yet

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String firstLine = reader.readLine();
            if (firstLine != null) nextId = Integer.parseInt(firstLine.trim());

            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    tasks.add(Task.fromFileString(line.trim()));
                }
            }
            System.out.println("Loaded " + tasks.size() + " tasks from file.");
        } catch (IOException e) {
            System.out.println("Could not load saved tasks.");
        }
    }

    // Helper — find task by ID
    static Task findById(int id) {
        return tasks.stream()
            .filter(t -> t.id == id)
            .findFirst()
            .orElse(null);
    }
}
