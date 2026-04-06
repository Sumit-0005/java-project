package ui;

import java.util.*;
import manager.StudentManager;
import model.Student;

public class CLI {
    private final StudentManager manager = new StudentManager();
    private final Scanner sc = new Scanner(System.in);

    // ─── ANSI Colors ──────────────────────────────────────────────────────────
    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String CYAN   = "\u001B[36m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED    = "\u001B[31m";
    private static final String BLUE   = "\u001B[34m";
    private static final String PURPLE = "\u001B[35m";

    // ─── Entry ────────────────────────────────────────────────────────────────
    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice");
            System.out.println();
            switch (choice) {
                case 1  -> addStudent();
                case 2  -> viewAllStudents();
                case 3  -> searchStudent();
                case 4  -> updateStudent();
                case 5  -> deleteStudent();
                case 6  -> filterByCourse();
                case 7  -> viewStatistics();
                case 8  -> viewRankings();
                case 0  -> { running = false; printGoodbye(); }
                default -> printError("Invalid option! Please choose from the menu.");
            }
        }
    }

    // ─── Banner & Menu ────────────────────────────────────────────────────────
    private void printBanner() {
        System.out.println();
        System.out.println(CYAN + BOLD + "╔══════════════════════════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + BOLD + "║       STUDENT MANAGEMENT SYSTEM  —  Java CLI App         ║" + RESET);
        System.out.println(CYAN + BOLD + "║              Government Engineering College              ║" + RESET);
        System.out.println(CYAN + BOLD + "╚══════════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    private void printMenu() {
        System.out.println(BOLD + BLUE + "┌─────────────────────────────────────┐" + RESET);
        System.out.println(BOLD + BLUE + "│            MAIN MENU                │" + RESET);
        System.out.println(BOLD + BLUE + "├─────────────────────────────────────┤" + RESET);
        System.out.println(BLUE + "│  " + GREEN  + "1." + RESET + " Add New Student               " + BLUE + "│" + RESET);
        System.out.println(BLUE + "│  " + GREEN  + "2." + RESET + " View All Students             " + BLUE + "│" + RESET);
        System.out.println(BLUE + "│  " + GREEN  + "3." + RESET + " Search Student by Name        " + BLUE + "│" + RESET);
        System.out.println(BLUE + "│  " + GREEN  + "4." + RESET + " Update Student Details        " + BLUE + "│" + RESET);
        System.out.println(BLUE + "│  " + GREEN  + "5." + RESET + " Delete Student                " + BLUE + "│" + RESET);
        System.out.println(BLUE + "│  " + GREEN  + "6." + RESET + " Filter by Course              " + BLUE + "│" + RESET);
        System.out.println(BLUE + "│  " + GREEN  + "7." + RESET + " View Statistics               " + BLUE + "│" + RESET);
        System.out.println(BLUE + "│  " + GREEN  + "8." + RESET + " View Rankings (by CGPA)       " + BLUE + "│" + RESET);
        System.out.println(BLUE + "│  " + RED    + "0." + RESET + " Exit                          " + BLUE + "│" + RESET);
        System.out.println(BOLD + BLUE + "└─────────────────────────────────────┘" + RESET);
    }

    // ─── Operations ──────────────────────────────────────────────────────────

    private void addStudent() {
        printHeader("ADD NEW STUDENT");
        String name   = readString("Full Name");
        int    age    = readInt("Age");
        String course = readString("Course (e.g., B.Tech CSE)");
        double cgpa   = readDouble("CGPA (0.0 - 10.0)");
        String email  = readString("Email");
        String phone  = readString("Phone Number");

        if (cgpa < 0 || cgpa > 10) { printError("CGPA must be between 0.0 and 10.0"); return; }

        Student s = manager.addStudent(name, age, course, cgpa, email, phone);
        printSuccess("Student added successfully with ID: " + s.getId());
    }

    private void viewAllStudents() {
        printHeader("ALL STUDENTS");
        List<Student> list = manager.getAllStudents();
        if (list.isEmpty()) { printWarning("No students found."); return; }
        printTable(list);
        printInfo("Total students: " + list.size());
    }

    private void searchStudent() {
        printHeader("SEARCH STUDENT");
        String keyword = readString("Enter name to search");
        List<Student> results = manager.searchByName(keyword);
        if (results.isEmpty()) {
            printWarning("No students found matching \"" + keyword + "\"");
        } else {
            printSuccess("Found " + results.size() + " result(s):");
            printTable(results);
        }
    }

    private void updateStudent() {
        printHeader("UPDATE STUDENT");
        int id = readInt("Enter Student ID to update");
        Optional<Student> opt = manager.findById(id);
        if (opt.isEmpty()) { printError("Student with ID " + id + " not found."); return; }

        Student s = opt.get();
        System.out.println(YELLOW + "Current Details:" + RESET);
        printTable(List.of(s));
        System.out.println();
        printInfo("Press ENTER to keep the current value.");

        String name   = readStringOptional("Name [" + s.getName() + "]");
        String ageStr = readStringOptional("Age [" + s.getAge() + "]");
        String course = readStringOptional("Course [" + s.getCourse() + "]");
        String cgpaStr= readStringOptional("CGPA [" + s.getCgpa() + "]");
        String email  = readStringOptional("Email [" + s.getEmail() + "]");
        String phone  = readStringOptional("Phone [" + s.getPhone() + "]");

        if (!name.isBlank())   s.setName(name);
        if (!ageStr.isBlank()) s.setAge(Integer.parseInt(ageStr));
        if (!course.isBlank()) s.setCourse(course);
        if (!cgpaStr.isBlank()) {
            double cgpa = Double.parseDouble(cgpaStr);
            if (cgpa < 0 || cgpa > 10) { printError("CGPA must be between 0.0 and 10.0"); return; }
            s.setCgpa(cgpa);
        }
        if (!email.isBlank()) s.setEmail(email);
        if (!phone.isBlank()) s.setPhone(phone);

        printSuccess("Student ID " + id + " updated successfully!");
        printTable(List.of(s));
    }

    private void deleteStudent() {
        printHeader("DELETE STUDENT");
        int id = readInt("Enter Student ID to delete");
        Optional<Student> opt = manager.findById(id);
        if (opt.isEmpty()) { printError("Student with ID " + id + " not found."); return; }

        System.out.println(YELLOW + "Student to be deleted:" + RESET);
        printTable(List.of(opt.get()));
        String confirm = readString("Are you sure? (yes/no)");
        if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
            manager.deleteStudent(id);
            printSuccess("Student ID " + id + " deleted successfully.");
        } else {
            printWarning("Deletion cancelled.");
        }
    }

    private void filterByCourse() {
        printHeader("FILTER BY COURSE");
        String course = readString("Enter course name");
        List<Student> list = manager.filterByCourse(course);
        if (list.isEmpty()) {
            printWarning("No students found in course: " + course);
        } else {
            printSuccess("Students in " + BOLD + course + RESET + GREEN + " (" + list.size() + " found):");
            printTable(list);
        }
    }

    private void viewStatistics() {
        printHeader("STATISTICS");
        System.out.println(BOLD + CYAN + "  Total Students  : " + RESET + manager.getTotalCount());
        System.out.printf (BOLD + CYAN + "  Average CGPA    : " + RESET + "%.2f%n", manager.getAverageCGPA());

        Student topper = manager.getTopperStudent();
        if (topper != null) {
            System.out.println(BOLD + CYAN + "  Topper          : " + RESET + topper.getName()
                + " (" + BOLD + topper.getCgpa() + RESET + ") — " + topper.getCourse());
        }

        System.out.println();
        System.out.println(BOLD + BLUE + "  Course-wise Distribution:" + RESET);
        manager.getCourseWiseCount().forEach((course, count) ->
            System.out.println("    " + YELLOW + "▸ " + RESET + course + " : " + count + " student(s)")
        );
        System.out.println();
    }

    private void viewRankings() {
        printHeader("RANKINGS — SORTED BY CGPA");
        List<Student> sorted = manager.getSortedByCGPA();
        if (sorted.isEmpty()) { printWarning("No students to rank."); return; }

        System.out.println(BOLD + "  Rank  │ Name                 │ Course               │ CGPA" + RESET);
        System.out.println("  ──────┼──────────────────────┼──────────────────────┼──────");
        for (int i = 0; i < sorted.size(); i++) {
            Student s = sorted.get(i);
            String medal = i == 0 ? "🥇" : i == 1 ? "🥈" : i == 2 ? "🥉" : "  #" + (i + 1);
            System.out.printf("  %-5s │ %-20s │ %-20s │ %.2f%n",
                medal, s.getName(), s.getCourse(), s.getCgpa());
        }
        System.out.println();
    }

    // ─── Table Printer ────────────────────────────────────────────────────────
    private void printTable(List<Student> list) {
        String border = "+" + "-".repeat(7) + "+" + "-".repeat(22) + "+" + "-".repeat(6) + "+"
                      + "-".repeat(22) + "+" + "-".repeat(7) + "+" + "-".repeat(27) + "+" + "-".repeat(15) + "+";
        System.out.println(CYAN + border + RESET);
        System.out.println(BOLD + CYAN
            + "| ID    | Name                 | Age  | Course               | CGPA  | Email                     | Phone         |"
            + RESET);
        System.out.println(CYAN + border + RESET);
        for (Student s : list) {
            System.out.println(s);
        }
        System.out.println(CYAN + border + RESET);
        System.out.println();
    }

    // ─── Input Helpers ────────────────────────────────────────────────────────
    private String readString(String prompt) {
        System.out.print(YELLOW + "  " + prompt + ": " + RESET);
        return sc.nextLine().trim();
    }

    private String readStringOptional(String prompt) {
        System.out.print(YELLOW + "  " + prompt + ": " + RESET);
        return sc.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(YELLOW + "  " + prompt + ": " + RESET);
            try {
                int val = Integer.parseInt(sc.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                printError("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(YELLOW + "  " + prompt + ": " + RESET);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                printError("Please enter a valid decimal number.");
            }
        }
    }

    // ─── Print Helpers ────────────────────────────────────────────────────────
    private void printHeader(String title) {
        System.out.println();
        System.out.println(BOLD + PURPLE + "── " + title + " " + "─".repeat(Math.max(0, 44 - title.length())) + RESET);
        System.out.println();
    }

    private void printSuccess(String msg) { System.out.println(GREEN  + "  ✔ " + msg + RESET + "\n"); }
    private void printError(String msg)   { System.out.println(RED    + "  ✘ " + msg + RESET + "\n"); }
    private void printWarning(String msg) { System.out.println(YELLOW + "  ⚠ " + msg + RESET + "\n"); }
    private void printInfo(String msg)    { System.out.println(CYAN   + "  ℹ " + msg + RESET + "\n"); }

    private void printGoodbye() {
        System.out.println();
        System.out.println(CYAN + BOLD + "  Goodbye! Exiting Student Management System." + RESET);
        System.out.println();
    }
}
