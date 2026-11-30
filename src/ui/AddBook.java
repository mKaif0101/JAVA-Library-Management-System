package ui;

import dao.BookDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Book;

// Admin: add a new book
public class AddBook extends VBox {

    private BookDAO bookDAO = new BookDAO();
    private TextField idField = new TextField();
    private TextField nameField = new TextField();
    private TextField priceField = new TextField();
    private TextField countField = new TextField();

    public AddBook() {
        setSpacing(10);
        setPadding(new Insets(15));
        setMaxWidth(400);

        Label heading = new Label("Add Book");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button addButton = new Button("Add book");
        addButton.setOnAction(e -> saveBook());

        getChildren().addAll(heading,
                new Label("Book ID"), idField,
                new Label("Book name"), nameField,
                new Label("Price"), priceField,
                new Label("Number of copies"), countField,
                addButton);
    }

    private void saveBook() {
        try {
            // read what the admin typed (these lines throw NumberFormatException if it is not a number)
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int count = Integer.parseInt(countField.getText().trim());

            if (name.isEmpty()) {
                Alerts.error("Book name is required.");
                return;
            }
            if (price < 0 || count < 0) {
                Alerts.error("Price and copies cannot be negative.");
                return;
            }

            bookDAO.add(new Book(id, name, price, count));

            Alerts.info("Book added successfully.");
            idField.clear();
            nameField.clear();
            priceField.clear();
            countField.clear();

        } catch (NumberFormatException e) {
            Alerts.error("Book ID and copies must be whole numbers, and price must be a number.");
        } catch (SQLIntegrityConstraintViolationException e) {
            Alerts.error("A book with this ID already exists.");
        } catch (SQLException e) {
            Alerts.error("Database error.\n" + e.getMessage());
        }
    }
}
