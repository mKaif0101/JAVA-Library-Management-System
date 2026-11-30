package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Gives a connection to the MySQL database. Every DAO class uses this one.
public class DBConnection {

    private static final String URL = "jdbc:mysql://127.0.0.1:3306/librarian";
    private static final String USER = "root";
    private static final String PASSWORD = "MyNewPass";   // change this to your MySQL password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
