package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// One issue record (one row of the issuebook table) and the fine rule
public class IssuedBook {

    // Fine rule: a book can be kept 14 days, after that Rs 5 for every extra day
    public static final int ALLOWED_DAYS = 14;
    public static final int FINE_PER_DAY = 5;

    private int bookId;
    private String bookName;
    private String studentName;
    private int rollNo;
    private String issueDate;
    private String returnDate;
    private int fine;
    private double price;

    public static int calculateFine(LocalDate issued, LocalDate lastDay) {
        long days = ChronoUnit.DAYS.between(issued, lastDay);
        if (days > ALLOWED_DAYS) {
            return (int) (days - ALLOWED_DAYS) * FINE_PER_DAY;
        }
        return 0;
    }

    // returned  = null when the book has not been returned yet
    // savedFine = value of the fine column (null if empty)
    public IssuedBook(int bookId, String bookName, String studentName, int rollNo,
                      LocalDate issued, LocalDate returned, Integer savedFine, double price) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.issueDate = issued.toString();
        this.price = price;

        if (returned == null) {
            this.returnDate = "Not returned";
            this.fine = calculateFine(issued, LocalDate.now());   // still with the student
        } else {
            this.returnDate = returned.toString();
            if (savedFine != null) {
                this.fine = savedFine;                            // saved when the book was returned
            } else {
                this.fine = calculateFine(issued, returned);      // old record with empty fine
            }
        }
    }

    public int getBookId() { return bookId; }
    public String getBookName() { return bookName; }
    public String getStudentName() { return studentName; }
    public int getRollNo() { return rollNo; }
    public String getIssueDate() { return issueDate; }
    public String getReturnDate() { return returnDate; }
    public int getFine() { return fine; }
    public double getPrice() { return price; }
}
