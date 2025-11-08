package org.example;
import java.sql.*;
import java.util.Scanner;


class Student {
    private String name;
    private String secondName;
    private byte score;
    public void setName(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
    public void setSecondName(String secondName) {
        this.secondName = secondName;
    }
    public String getSecondName() {
        return secondName;
    }
    public void setScore(byte score) {
        this.score = score;
    }
    public byte getScore() {
        return score;
    }

}

class StudentsM {
    String url = "jdbc:postgresql://localhost:5432/Students";
    String user = "username";
    String password = "password";


    public boolean addStudent(Student student) {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            insertInto(conn, count(conn), student.getName(), student.getSecondName(), student.getScore());
            return true;
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void removeStudent(String studentName, String studentSecondName) {
        String query = "SELECT id FROM students WHERE name = ? AND secondname = ?";
        String query3 = "UPDATE students SET id = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            if (findForRemove(conn, studentName, studentSecondName)) {
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, studentName);
                stmt.setString(2, studentSecondName);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    int i = rs.getInt("id");
                    String query2 = "SELECT id FROM students WHERE id > ?";
                    PreparedStatement stmt2 = conn.prepareStatement(query2);
                    PreparedStatement stmt3 = conn.prepareStatement(query3);
                    stmt2.setInt(1, i);
                    deleteFrom(conn, studentName, studentSecondName);
                    ResultSet rs2 = stmt2.executeQuery();
                    while (rs2.next()) {
                        int j = rs2.getInt("id") - 1;
                        stmt3.setInt(1, j);
                        stmt3.setInt(2, rs2.getInt("id"));
                        stmt3.executeUpdate();
                    }
                }
                System.out.println("✅You have successfully removed student with name " + studentName + " and second name " + studentSecondName);
            }
            else {
                System.out.println("❌There is no student with name " + studentName + " and second name " + studentSecondName);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateStudent(String name, String secondName, byte score) {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            update(conn, name, secondName, score);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void findStudent(String studentName, String studentSecondName) {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            selectFrom(conn, studentName, studentSecondName);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void findById(int id) {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            searchById(conn, id);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void listOfStudents() {
        String query = "SELECT * FROM students";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                System.out.println("Student ID: " + rs.getInt("id") + ". Name: " + rs.getString("name") + " Second name: " + rs.getString("secondName") + " - Score: " + rs.getInt("score"));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void deleteFrom(Connection conn, String studentName, String secondName) throws SQLException {
        String query = "DELETE FROM students WHERE name = ? AND secondname = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, studentName.toLowerCase());
            stmt.setString(2, secondName.toLowerCase());
            stmt.executeUpdate();
        }
        catch (Exception e) {
            e.getMessage();
        }
    }
    private static void insertInto(Connection conn, int id, String name, String secondName, byte score) throws SQLException {
        String query = "INSERT INTO students (id, name, secondName, score) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            stmt.setString(2, name.toLowerCase());
            stmt.setString(3, secondName.toLowerCase());
            stmt.setByte(4, score);
            stmt.executeUpdate();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    private static void update(Connection conn, String name, String secondName, byte score) throws SQLException {
        String query = "UPDATE students SET score = ? WHERE name = ? AND secondName = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setByte(1, score);
            stmt.setString(2, name.toLowerCase());
            stmt.setString(3, secondName.toLowerCase());
            stmt.executeUpdate();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    private static void selectFrom(Connection conn, String name, String secondName) throws SQLException {
        String query = "SELECT * FROM students WHERE name = ? AND secondname = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, name.toLowerCase());
            stmt.setString(2, secondName.toLowerCase());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                System.out.println("Student ID: " + rs.getInt("id") + ". " + rs.getString("name") + " " + rs.getString("secondName") + " - " + rs.getByte("score"));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int count(Connection conn) throws SQLException {
        String query = "SELECT COUNT(*) FROM students";
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                return rs.getInt(1) + 1;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    private static boolean findForRemove(Connection conn, String name, String secondName) throws SQLException {
        String query = "SELECT * FROM students WHERE name = ? AND secondname = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, name.toLowerCase());
            stmt.setString(2, secondName.toLowerCase());
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private static void searchById(Connection conn, int id) throws SQLException {
        String query = "SELECT * FROM students WHERE id = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                System.out.println("Student ID: " + rs.getInt("id") + ". " + rs.getString("name") + " " + rs.getString("secondName") + " - " + rs.getByte("score"));
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}





class Main {
    public static void main(String[] args) {
        StudentsM students = new StudentsM();
        Scanner scan = new Scanner(System.in);
        while (true) {
            System.out.println("==============================\n" +
                    "\uD83D\uDCCB STUDENT MANAGEMENT SYSTEM\n" +
                    "==============================");
            System.out.println("[1] Add student➕");
            System.out.println("[2] Find student 🔍");
            System.out.println("[3] List all students 📋");
            System.out.println("[4] Remove student ❌");
            System.out.println("[5] Edit score ✏\uFE0F");
            System.out.println("[0] Exit \uD83D\uDED1");
            System.out.println("==============================");
            String mainMenu = scan.nextLine();
            switch (mainMenu) {
                case "2":
                    findStudent(students, scan);
                    break;

                case "1":
                    addStudent(students, scan);
                    break;

                case "3":
                    listOfStudents(students, scan);
                    break;

                case "4":
                    removeStudent(students, scan);
                    break;

                case "5":
                    editStudent(students, scan);
                    break;

                case "0":
                    System.exit(0);
                    break;

                default:
                    System.out.println("\uD83D\uDED1Invalid action!\uD83D\uDED1");
                    break;
            }
        }
    }

    public static void editStudent(StudentsM students, Scanner scan) {
        System.out.println("\nEnter \"back\" to back in the main menu or \"exit\" to leave from the app");
        System.out.print("\n\nWrite a student that you want to edit: ");
        String name = scan.nextLine();
        if (name.equalsIgnoreCase("back"))
            return;
        if (name.equalsIgnoreCase("exit")) {
            System.exit(0);
        }
        System.out.print("\n\nWrite a student that you want to edit: ");
        String secondName = scan.nextLine();
        if (name.equalsIgnoreCase("back"))
            return;
        if (name.equalsIgnoreCase("exit")) {
            System.exit(0);
        }
            System.out.print("\nWrite new score for the student: ");
            String newScore = scan.nextLine();
            if (newScore.equalsIgnoreCase("back"))
                return;
            if (newScore.equalsIgnoreCase("exit")) {
                System.exit(0);
            }
            byte score = Byte.parseByte(newScore);
            students.updateStudent(name, secondName, score);
            System.out.println("✅You have successfully edited a score: ");
            System.out.println("=================================================================================================");
            System.out.println("Name: " + name + "\nSecond name: " + secondName + "\nScore: " + newScore);
            System.out.println("=================================================================================================");
        System.out.println(enterOneOption());
        scan.nextLine();
    }

    public static void addStudent(StudentsM students, Scanner scan) {
        System.out.println("Enter \"back\" to back in the main menu or \"exit\" to leave from the app");
        while (true) {
                System.out.print("Enter student name: ");
                String studentName = scan.nextLine();
                if (studentName.equalsIgnoreCase("back"))
                    return;
                if (studentName.equalsIgnoreCase("exit"))
                    System.exit(0);

                System.out.print("Enter student Second name: ");
                String secondName = scan.nextLine();
                if (secondName.equalsIgnoreCase("back"))
                    break;
                else if (secondName.equalsIgnoreCase("exit"))
                    System.exit(0);

                System.out.print("Enter student's score: ");
                String studentScore1 = scan.nextLine();
                if (studentScore1.equalsIgnoreCase("back"))
                    break;

                byte studentScore = Byte.parseByte(studentScore1);
                if (studentScore > 100 || studentScore < 0) {
                    System.out.println("Student can`t get more than 100 or less than 0");
                    scan.nextLine();
                    break;
                }
                Student student = new Student();
                student.setName(studentName);
                student.setSecondName(secondName);
                student.setScore(studentScore);
                if (students.addStudent(student)) {
                    System.out.println("✅You have successfully added a new student:");
                    System.out.println("=================================================================================================");
                    System.out.println("Name: " + studentName + "\nSecond Name: " + secondName + "\nScore: " + studentScore);
                    System.out.println("=================================================================================================");
                } else
                    System.out.println("❌There are already student with that name and score!!!");
                System.out.println(enterTwoOptions());
                String back = scan.nextLine();
                if (back.equalsIgnoreCase("back"))
                    break;
        }
    }

    public static void removeStudent(StudentsM students, Scanner scan) {
        System.out.println("\nEnter \"back\" to back in the main menu or \"exit\" to leave from the app");
        System.out.print("Write name: ");
        String studentName = scan.nextLine();
        if (studentName.equalsIgnoreCase("back"))
            return;
        else if (studentName.equalsIgnoreCase("exit")) {
            System.exit(0);
        }
        System.out.print("Write second name: ");
        String studentSecondName = scan.nextLine();
        if (studentSecondName.equalsIgnoreCase("back"))
            return;
        else if (studentSecondName.equalsIgnoreCase("exit")) {
            System.exit(0);
        }
        students.removeStudent(studentName, studentSecondName);
        System.out.println("\nDo you want to see new list of contacts?" + "\nEnter \"yes\" if you want to see.");
        String decision = scan.nextLine();
        if (decision.equalsIgnoreCase("yes"))
            listOfStudents(students, scan);
    }

    public static void findStudent(StudentsM students ,Scanner scan) {
        System.out.println("\nEnter \"back\" to back in the main menu or \"exit\" to leave from the app");
        System.out.println("\nPress \"ENTER\" to search by name and second name or enter \"id\" to search by ID");
        String search = scan.nextLine();
        if (search.equalsIgnoreCase("id")) {
            while (true) {
                System.out.print("Enter student's \"ID\": ");
                String id = scan.nextLine();
                students.findById(Integer.parseInt(id));
                System.out.println("You want to continue? Enter \"yes\" or \"no\"");
                String con = scan.nextLine();
                if (con.equalsIgnoreCase("yes")) {
                    continue;
                }
                if (!con.equalsIgnoreCase("no")) {
                    System.out.println("❌There are no commands like that");
                }
                break;
            }
        }
        else {
            while (true) {
                System.out.print("Enter student name: ");
                String studentName = scan.nextLine();
                if (studentName.equalsIgnoreCase("back")) {
                    break;
                }
                System.out.print("Enter student's second name: ");
                String studentSecondName = scan.nextLine();
                if (studentSecondName.equalsIgnoreCase("back")) {
                    break;
                }
                students.findStudent(studentName, studentSecondName);
                System.out.println("You want to continue? Enter \"yes\" or \"no\"");
                String con = scan.nextLine();
                if (con.equalsIgnoreCase("yes")) {
                    continue;
                }
                if (!con.equalsIgnoreCase("no")) {
                    System.out.println("❌There are no commands like that");
                }
                break;
            }
        }
    }

    public static void listOfStudents(StudentsM students, Scanner scan) {
        while (true) {
            students.listOfStudents();
            System.out.println(enterOneOption());
            scan.nextLine();
            break;
        }
    }

    public static String enterTwoOptions() {
        return "Press \"ENTER\" to continue, or enter \"back\" to return in the Main menu";
    }
    public static String enterOneOption() {
        return "Press \"ENTER\" to return in the main menu";
    }


}