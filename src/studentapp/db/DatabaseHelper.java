package studentapp.db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import studentapp.model.Student;
import studentapp.exceptions.InvalidMarksException;

public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:students.db";

    public void initialize() {
        String sql = """
            CREATE TABLE IF NOT EXISTS students (
                roll_number INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                mark1 REAL NOT NULL,
                mark2 REAL NOT NULL,
                mark3 REAL NOT NULL,
                mark4 REAL NOT NULL,
                mark5 REAL NOT NULL,
                average REAL NOT NULL,
                grade TEXT NOT NULL 
            )
        """;
        try (Connection conn = DriverManager.getConnection(URL);
            Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Database initialized - table ready.");
        } catch (SQLException e) {
            System.out.println("Initialization failed: " + e.getMessage());
        }
    }

    public boolean insertStudent(Student s) {
        String sql = """
            INSERT INTO students (roll_number, name, mark1, mark2, mark3, mark4, mark5, average, grade)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement ps = conn.prepareStatement(sql)){
            
            ps.setInt   (1, s.getRollNumber());
            ps.setString(2, s.getName());
            ps.setDouble(3, s.getMarks()[0]); 
            ps.setDouble(4, s.getMarks()[1]); 
            ps.setDouble(5, s.getMarks()[2]); 
            ps.setDouble(6, s.getMarks()[3]); 
            ps.setDouble(7, s.getMarks()[4]); 
            ps.setDouble(8, s.getAverage());
            ps.setString(9, s.getGrade());

            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Insert failed: "+ e.getMessage());
            return false;
        }
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY roll_number";

        try (Connection conn = DriverManager.getConnection(URL);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()){
                int    roll = rs.getInt   ("roll_number");
                String name = rs.getString("name");
                double[] marks = {
                    rs.getDouble("mark1"),
                    rs.getDouble("mark2"),
                    rs.getDouble("mark3"),
                    rs.getDouble("mark4"),
                    rs.getDouble("mark5")
                };
                try {
                    list.add(new Student(name, roll, marks));
                } catch (InvalidMarksException e) {
                    System.out.println("Corrupt data for roll " + roll + " - skipped.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Failed to load students: "+ e.getMessage());
        }
        return list;
    }

    public List<Student> searchByName (String name) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE name LIKE ?";

        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, "%" + name + "%");

            try (ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    double[] marks = {
                        rs.getDouble("mark1"),
                        rs.getDouble("mark2"),
                        rs.getDouble("mark3"),
                        rs.getDouble("mark4"),
                        rs.getDouble("mark5")
                    };

                    try {
                        list.add(new Student(
                            rs.getString("name"),
                            rs.getInt   ("roll_number"),
                            marks
                        ));
                    } catch (InvalidMarksException e) {
                        System.out.println("✗ Corrupt data — skipped.");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Search failed: "+e.getMessage());
        } 
        return list;
    }

    public boolean deleteStudent(int rollNumber) {
        String sql = "DELETE FROM students WHERE roll_number = ?";
        try (Connection conn = DriverManager.getConnection(URL);
            PreparedStatement ps = conn.prepareStatement(sql)){
            
            ps.setInt(1, rollNumber);
            int rowsAffcted = ps.executeUpdate();

            return rowsAffcted > 0;
        } catch (SQLException e) {
            System.out.println("Delete failed: "+e.getMessage());
            return false;
        }
    }

    public boolean rollNumberExists(int rollNumber) {
        String sql = "SELECT COUNT (*) FROM students WHERE roll_number = ?";

        try(Connection conn =DriverManager.getConnection(URL);
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, rollNumber);
            try (ResultSet rs = ps.executeQuery()){
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            } 
        } catch (SQLException e) {
            System.out.println("Check failed: "+ e.getMessage());
        }
        return false;
    }
}