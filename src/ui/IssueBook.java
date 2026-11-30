package ui;

import dao.IssueDAO;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.IssuedBook;
import model.Student;

// Student: issue a book (it is issued to the student who is logged in)
public class IssueBook extends VBox {

    private IssueDAO issueDAO = new IssueDAO();
    private Student student;
    private TextField bookIdField = new TextField();

    public IssueBook(Student student) {
        this.student = student;
        setSpacing(10);
        setPadding(new Insets(15));
        setMaxWidth(400);

        Label heading = new Label("Issue Book");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label info = new Label("Issuing as " + student.getName() + " (Roll No " + student.getId() + ")");

        Button issueButton = new Button("Issue book");
        issueButton.setOnAction(e -> issueBook());

        getChildren().addAll(heading, info, new Label("Book ID"), bookIdField, issueButton);
    }

    private void issueBook() {
        try {
            int bookId = Integer.parseInt(bookIdField.getText().trim());

            if (issueDAO.issue(student, bookId)) {
                Alerts.info("Book issued successfully.\nPlease return it within " + IssuedBook.ALLOWED_DAYS
                        + " days. Fine after that: Rs " + IssuedBook.FINE_PER_DAY + " per day.");
                bookIdField.clear();
            } else {
                Alerts.error("Book not available.");
            }

        } catch (NumberFormatException e) {
            Alerts.error("Book ID must be a number.");
        } catch (SQLException e) {
            Alerts.error("Could not issue the book.\n" + e.getMessage());
        }
    }
}
