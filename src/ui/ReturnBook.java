package ui;

import dao.IssueDAO;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Student;

// Student: return a book that the logged-in student has issued
public class ReturnBook extends VBox {

    private IssueDAO issueDAO = new IssueDAO();
    private Student student;
    private TextField bookIdField = new TextField();

    public ReturnBook(Student student) {
        this.student = student;
        setSpacing(10);
        setPadding(new Insets(15));
        setMaxWidth(400);

        Label heading = new Label("Return Book");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label info = new Label("Returning as " + student.getName() + " (Roll No " + student.getId() + ")");

        Button returnButton = new Button("Return book");
        returnButton.setOnAction(e -> returnBook());

        getChildren().addAll(heading, info, new Label("Book ID"), bookIdField, returnButton);
    }

    private void returnBook() {
        try {
            int bookId = Integer.parseInt(bookIdField.getText().trim());

            int fine = issueDAO.returnBook(student.getId(), bookId);   // -1 = not issued by this student

            if (fine == -1) {
                Alerts.error("You have not issued this book, or it is already returned.");
            } else if (fine > 0) {
                Alerts.info("Book returned successfully.\nIt was late. Fine to pay: Rs " + fine);
                bookIdField.clear();
            } else {
                Alerts.info("Book returned successfully. No fine.");
                bookIdField.clear();
            }

        } catch (NumberFormatException e) {
            Alerts.error("Book ID must be a number.");
        } catch (SQLException e) {
            Alerts.error("Could not return the book.\n" + e.getMessage());
        }
    }
}
