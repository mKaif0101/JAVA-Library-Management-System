package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Student;

// All SQL for the students table.
public class StudentDAO {

    // Returns the student if roll no and password are correct, otherwise null.
    public Student login(int rollNo, String password) throws SQLException {
        String sql = "SELECT st_name, password FROM students WHERE st_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && password.equals(rs.getString("password"))) {
                    return new Student(rollNo, rs.getString("st_name"));
                }
                return null;
            }
        }
    }

    public List<Student> getAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT st_id, st_name FROM students ORDER BY st_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(new Student(rs.getInt("st_id"), rs.getString("st_name")));
            }
        }
        return students;
    }

    public void add(int rollNo, String name, String password) throws SQLException {
        String sql = "INSERT INTO students (st_id, st_name, password) VALUES (?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, rollNo);
            ps.setString(2, name);
            ps.setString(3, password);
            ps.executeUpdate();
        }
    }

    // How many books this student has not returned yet.
    public int countNotReturned(int rollNo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM issuebook WHERE st_id = ? AND returnDate IS NULL";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Returns true if a student was deleted, false if no student has this roll no.
    public boolean delete(int rollNo) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE st_id = ?")) {
            ps.setInt(1, rollNo);
            return ps.executeUpdate() > 0;
        }
    }
}
