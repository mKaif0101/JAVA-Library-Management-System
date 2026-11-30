package ui;

import dao.IssueDAO;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.IssuedBook;
import model.Student;

// Issued books with book, student, dates, price and fine.
// student == null: admin sees all records. Otherwise a student sees only his or her own.
public class IssuedBooks extends VBox {

    private IssueDAO issueDAO = new IssueDAO();
    private TableView<IssuedBook> table = new TableView<>();
    private Student student;

    public IssuedBooks(Student student) {
        this.student = student;
        setSpacing(10);
        setPadding(new Insets(15));

        Label heading;
        if (student == null) {
            heading = new Label("Issued Books");
        } else {
            heading = new Label("My Issued Books");
        }
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label rule = new Label("Fine rule: free for " + IssuedBook.ALLOWED_DAYS
                + " days, then Rs " + IssuedBook.FINE_PER_DAY + " per day.");

        // table columns
        TableColumn<IssuedBook, Integer> bookIdColumn = new TableColumn<>("Book ID");
        bookIdColumn.setCellValueFactory(new PropertyValueFactory<>("bookId"));

        TableColumn<IssuedBook, String> bookNameColumn = new TableColumn<>("Book Name");
        bookNameColumn.setCellValueFactory(new PropertyValueFactory<>("bookName"));
        bookNameColumn.setPrefWidth(200);

        TableColumn<IssuedBook, String> studentColumn = new TableColumn<>("Student Name");
        studentColumn.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        studentColumn.setPrefWidth(150);

        TableColumn<IssuedBook, Integer> rollColumn = new TableColumn<>("Roll No");
        rollColumn.setCellValueFactory(new PropertyValueFactory<>("rollNo"));

        TableColumn<IssuedBook, String> issueColumn = new TableColumn<>("Issue Date");
        issueColumn.setCellValueFactory(new PropertyValueFactory<>("issueDate"));
        issueColumn.setPrefWidth(110);

        TableColumn<IssuedBook, String> returnColumn = new TableColumn<>("Return Date");
        returnColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        returnColumn.setPrefWidth(110);

        TableColumn<IssuedBook, Double> priceColumn = new TableColumn<>("Price (Rs)");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<IssuedBook, Integer> fineColumn = new TableColumn<>("Fine (Rs)");
        fineColumn.setCellValueFactory(new PropertyValueFactory<>("fine"));

        table.getColumns().add(bookIdColumn);
        table.getColumns().add(bookNameColumn);
        if (student == null) {   // a student does not need his or her own name and roll no
            table.getColumns().add(studentColumn);
            table.getColumns().add(rollColumn);
        }
        table.getColumns().add(issueColumn);
        table.getColumns().add(returnColumn);
        table.getColumns().add(priceColumn);
        table.getColumns().add(fineColumn);
        VBox.setVgrow(table, Priority.ALWAYS);

        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh());

        getChildren().addAll(heading, rule, refreshButton, table);
        refresh();
    }

    // Reads the issue records from the database and shows them in the table
    public void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(issueDAO.getIssuedBooks(student)));
        } catch (SQLException e) {
            Alerts.error("Could not read the issued books.\n" + e.getMessage());
        }
    }
}
