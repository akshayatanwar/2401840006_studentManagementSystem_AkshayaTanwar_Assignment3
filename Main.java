// Main.java

import java.util.*;
import java.io.*;

// -------------------- CUSTOM EXCEPTION --------------------
class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String msg) {
        super(msg);
    }
}

// -------------------- STUDENT CLASS --------------------
class Student {
    private String name;
    private Integer rollNumber; // wrapper class
    private Double marks;       // wrapper class

    public Student(String name, Integer rollNumber, Double marks) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.marks = marks;
    }

    public String getName() { return name; }
    public Integer getRollNumber() { return rollNumber; }
    public Double getMarks() { return marks; }

    public void setMarks(Double marks) { this.marks = marks; }

    @Override
    public String toString() {
        return "Roll: " + rollNumber + " | Name: " + name + " | Marks: " + marks;
    }
}

// -------------------- STUDENT MANAGER --------------------
class StudentManager {

    private final List<Student> students = Collections.synchronizedList(new ArrayList<>());

    // async save with loading animation
    public Thread addStudentAsync(final Student s) {

        Thread saver = new Thread(() -> {
            try {
                Thread.sleep(1500); // simulate saving
                synchronized (students) {
                    students.add(s);
                }
                System.out.println("\n[✔] Student saved: " + s);
            } catch (Exception e) {
                System.out.println("\nError while saving student.");
            }
        });

        Thread loader = new Thread(() -> {
            String[] spin = {"|", "/", "-", "\\"};
            int i = 0;
            System.out.print("Saving ");
            while (saver.isAlive()) {
                System.out.print("\rSaving " + spin[i++ % 4]);
                try {
                    Thread.sleep(200);
                } catch (Exception e) {}
            }
            System.out.print("\r"); // clear line
        });

        saver.start();
        loader.start();
        return saver;
    }

    public Student getStudent(int roll) throws StudentNotFoundException {
        synchronized (students) {
            return students.stream()
                    .filter(s -> s.getRollNumber() == roll)
                    .findFirst()
                    .orElseThrow(() -> new StudentNotFoundException("Student with roll " + roll + " not found."));
        }
    }

    public void updateMarks(int roll, double newMarks) throws StudentNotFoundException {
        Student s = getStudent(roll);
        s.setMarks(newMarks); // autoboxing
    }

    public boolean deleteStudent(int roll) {
        synchronized (students) {
            return students.removeIf(s -> s.getRollNumber() == roll);
        }
    }

    public void listStudents() {
        synchronized (students) {
            if (students.isEmpty()) {
                System.out.println("No students found.");
                return;
            }
            System.out.println("\n--- Student Records ---");
            students.forEach(System.out::println);
        }
    }

    // saving all sync (with try-catch-finally)
    public void saveAll(String fileName) {
        BufferedWriter bw = null;
        try {
            bw = new BufferedWriter(new FileWriter(fileName));
            synchronized (students) {
                for (Student s : students) {
                    bw.write(s.getRollNumber() + "," + s.getName() + "," + s.getMarks());
                    bw.newLine();
                }
            }
            System.out.println("Data saved to " + fileName);
        } catch (Exception e) {
            System.out.println("Error saving file.");
        } finally {
            try {
                if (bw != null) bw.close();
            } catch (Exception e) {}
        }
    }
}

// -------------------- MAIN CLASS (UI) --------------------
1public class Main {
    static Scanner sc = new Scanner(System.in);
    static StudentManager manager = new StudentManager();

    public static void main(String[] args) {
        System.out.println("=== Student Management System ===\n");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine();

            switch (choice) {
                case "1": addStudent(); break;
                case "2": manager.listStudents(); break;
                case "3": searchStudent(); break;
                case "4": updateMarks(); break;
                case "5": deleteStudent(); break;
                case "6": manager.saveAll("students.csv"); break;
                case "0": running = false; System.out.println("Exiting system."); break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void printMenu() {
        System.out.println("\n1. Add Student (Async Save)");
        System.out.println("2. List Students");
        System.out.println("3. Search Student");
        System.out.println("4. Update Marks");
        System.out.println("5. Delete Student");
        System.out.println("6. Save All to File");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    static void addStudent() {
        try {
            System.out.print("Enter name: ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");

            System.out.print("Enter roll number: ");
            Integer roll = Integer.valueOf(sc.nextLine().trim()); // wrapper class

            System.out.print("Enter marks (0-100): ");
            Double marks = Double.valueOf(sc.nextLine().trim());

            if (marks < 0 || marks > 100)
                throw new IllegalArgumentException("Marks must be between 0 and 100.");

            Student s = new Student(name, roll, marks);

            manager.addStudentAsync(s); // save in background
            System.out.println("Saving student in background...");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            // Example finally block
        }
    }

    static void searchStudent() {
        try {
            System.out.print("Enter roll: ");
            int roll = Integer.parseInt(sc.nextLine());
            Student s = manager.getStudent(roll);
            System.out.println("Found: " + s);
        } catch (StudentNotFoundException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    static void updateMarks() {
        try {
            System.out.print("Enter roll: ");
            int roll = Integer.parseInt(sc.nextLine());
            System.out.print("Enter new marks: ");
            double newMarks = Double.parseDouble(sc.nextLine());

            if (newMarks < 0 || newMarks > 100)
                throw new IllegalArgumentException("Marks must be 0-100.");

            manager.updateMarks(roll, newMarks);
            System.out.println("Marks updated.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void deleteStudent() {
        try {
            System.out.print("Enter roll: ");
            int roll = Integer.parseInt(sc.nextLine());
            if (manager.deleteStudent(roll))
                System.out.println("Deleted.");
            else
                System.out.println("Student not found.");
        } catch (Exception e) {
            System.out.println("Invalid roll.");
        }
    }
}