package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.IssuedBook;
import model.Student;

// All SQL for the issuebook table (issue a book, return a book, list issued books).
public class IssueDAO {

    // Issues one copy. Returns false when the book does not exist or no copy is available.
    public boolean issue(Student student, int bookId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement take = con.prepareStatement(
                        "UPDATE addbook SET book_count = book_count - 1 "
                      + "WHERE book_id = ? AND book_count > 0")) {
                    take.setInt(1, bookId);
                    updated = take.executeUpdate();
                }

                if (updated == 0) {
                    con.rollback();
                    return false;
                }

                try (PreparedStatement save = con.prepareStatement(
                        "INSERT INTO issuebook (st_id, st_name, book_id, issueDate) "
                      + "VALUES (?,?,?,CURDATE())")) {
                    save.setInt(1, student.getId());
                    save.setString(2, student.getName());
                    save.setInt(3, bookId);
                    save.executeUpdate();
                }

                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(con, e);
                throw e;
            }
        }
    }

    // Returns the fine (0 means no fine), or -1 if no active issue matches.
    public int returnBook(int rollNo, int bookId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                LocalDate issueDate;
                try (PreparedStatement find = con.prepareStatement(
                        "SELECT issueDate FROM issuebook "
                      + "WHERE st_id = ? AND book_id = ? AND returnDate IS NULL "
                      + "ORDER BY issueDate LIMIT 1")) {
                    find.setInt(1, rollNo);
                    find.setInt(2, bookId);
                    try (ResultSet rs = find.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return -1;
                        }
                        Date date = rs.getDate("issueDate");
                        if (date == null) {
                            throw new SQLException("Issue record has no issue date.");
                        }
                        issueDate = date.toLocalDate();
                    }
                }

                LocalDate today = LocalDate.now();
                int fine = IssuedBook.calculateFine(issueDate, today);

                int marked;
                try (PreparedStatement mark = con.prepareStatement(
                        "UPDATE issuebook SET returnDate = ?, fine = ? "
                      + "WHERE st_id = ? AND book_id = ? AND returnDate IS NULL "
                      + "ORDER BY issueDate LIMIT 1")) {
                    mark.setDate(1, Date.valueOf(today));
                    mark.setInt(2, fine);
                    mark.setInt(3, rollNo);
                    mark.setInt(4, bookId);
                    marked = mark.executeUpdate();
                }

                if (marked == 0) {
                    con.rollback();
                    return -1;
                }

                try (PreparedStatement give = con.prepareStatement(
                        "UPDATE addbook SET book_count = book_count + 1 WHERE book_id = ?")) {
                    give.setInt(1, bookId);
                    if (give.executeUpdate() == 0) {
                        throw new SQLException("The book record was not found while completing the return.");
                    }
                }

                con.commit();
                return fine;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(con, e);
                throw e;
            }
        }
    }

    // student == null gives all records (admin), otherwise only that student's records.
    public List<IssuedBook> getIssuedBooks(Student student) throws SQLException {
        String sql = "SELECT i.book_id, b.book_name, i.st_name, i.st_id, i.issueDate, "
                   + "i.returnDate, i.fine, b.book_price "
                   + "FROM issuebook i LEFT JOIN addbook b ON i.book_id = b.book_id ";
        if (student != null) {
            sql += "WHERE i.st_id = ? ";
        }
        sql += "ORDER BY i.issueDate DESC";

        List<IssuedBook> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (student != null) {
                ps.setInt(1, student.getId());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date returned = rs.getDate("returnDate");
                    LocalDate returnedDate = returned == null ? null : returned.toLocalDate();

                    Integer savedFine = rs.getInt("fine");
                    if (rs.wasNull()) {
                        savedFine = null;
                    }

                    String bookName = rs.getString("book_name");
                    if (bookName == null) {
                        bookName = "(book deleted)";
                    }

                    Date issued = rs.getDate("issueDate");
                    if (issued == null) {
                        throw new SQLException("An issue record has no issue date.");
                    }

                    list.add(new IssuedBook(rs.getInt("book_id"), bookName, rs.getString("st_name"),
                            rs.getInt("st_id"), issued.toLocalDate(), returnedDate,
                            savedFine, rs.getDouble("book_price")));
                }
            }
        }
        return list;
    }

    // Keep the original database exception and attach any rollback failure to it.
    private void rollbackQuietly(Connection con, Exception original) {
        try {
            con.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }
}
