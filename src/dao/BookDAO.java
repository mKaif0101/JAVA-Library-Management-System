package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Book;

// All SQL for the addbook table.
public class BookDAO {

    // Empty text returns all books; otherwise searches book names.
    public List<Book> search(String text) throws SQLException {
        String sql = "SELECT * FROM addbook WHERE book_name LIKE ?";
        List<Book> books = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + text + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(new Book(rs.getInt("book_id"), rs.getString("book_name"),
                            rs.getDouble("book_price"), rs.getInt("book_count")));
                }
            }
        }
        return books;
    }

    public void add(Book book) throws SQLException {
        String sql = "INSERT INTO addbook (book_id, book_name, book_price, book_count) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, book.getId());
            ps.setString(2, book.getName());
            ps.setDouble(3, book.getPrice());
            ps.setInt(4, book.getCount());
            ps.executeUpdate();
        }
    }

    // Returns true if a book was deleted, false if no book has this id.
    public boolean delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM addbook WHERE book_id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
