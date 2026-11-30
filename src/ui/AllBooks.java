package ui;

import dao.BookDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Book;

// Shows all books in a table with a search box. The admin also gets a "Delete selected book" button.
public class AllBooks extends VBox {

    private BookDAO bookDAO = new BookDAO();
    private TableView<Book> table = new TableView<>();
    private TextField searchField = new TextField();
    private Label resultLabel = new Label();

    public AllBooks(boolean isAdmin) {
        setSpacing(10);
        setPadding(new Insets(15));

        Label heading = new Label("All Books");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // table columns (the text in quotes is the getter name: "id" -> getId())
        TableColumn<Book, Integer> idColumn = new TableColumn<>("Book ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Book, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(300);

        TableColumn<Book, Double> priceColumn = new TableColumn<>("Price");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<Book, Integer> countColumn = new TableColumn<>("Copies");
        countColumn.setCellValueFactory(new PropertyValueFactory<>("count"));

        table.getColumns().add(idColumn);
        table.getColumns().add(nameColumn);
        table.getColumns().add(priceColumn);
        table.getColumns().add(countColumn);
        VBox.setVgrow(table, Priority.ALWAYS);

        // search row
        searchField.setPromptText("Search by book name");
        searchField.setPrefWidth(300);
        searchField.setOnAction(e -> refresh());   // pressing Enter also searches
        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> refresh());
        Button showAllButton = new Button("Show all");
        showAllButton.setOnAction(e -> {
            searchField.clear();
            refresh();
        });
        HBox searchRow = new HBox(10, searchField, searchButton, showAllButton);
        resultLabel.setStyle("-fx-font-weight: bold;");

        // buttons
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh());
        HBox buttons = new HBox(10, refreshButton);

        if (isAdmin) {
            Button deleteButton = new Button("Delete selected book");
            deleteButton.setOnAction(e -> deleteSelectedBook());
            buttons.getChildren().add(deleteButton);
        }

        getChildren().addAll(heading, searchRow, resultLabel, buttons, table);
        refresh();
    }

    // Reads the books from the database (only matching books if something is typed in the search box)
    public void refresh() {
        try {
            String text = searchField.getText().trim();
            List<Book> books = bookDAO.search(text);
            table.setItems(FXCollections.observableArrayList(books));

            // message under the search box (only when searching)
            boolean copyLeft = false;
            for (Book book : books) {
                if (book.getCount() > 0) {
                    copyLeft = true;
                }
            }

            if (text.isEmpty()) {
                resultLabel.setText("");
            } else if (books.isEmpty()) {
                resultLabel.setText("Book is Not Available.");
            } else if (copyLeft) {
                resultLabel.setText("Book is Available.");
            } else {
                resultLabel.setText("Book exists, but all copies are issued.");
            }

        } catch (SQLException e) {
            Alerts.error("Could not read the books.\n" + e.getMessage());
        }
    }

    private void deleteSelectedBook() {
        Book book = table.getSelectionModel().getSelectedItem();
        if (book == null) {
            Alerts.error("Click a book in the table first.");
            return;
        }
        if (!Alerts.confirm("Delete \"" + book.getName() + "\" (ID " + book.getId() + ")?")) {
            return;
        }

        try {
            if (bookDAO.delete(book.getId())) {
                Alerts.info("Book deleted successfully.");
                refresh();
            } else {
                Alerts.error("Book not found.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            Alerts.error("Cannot delete: this book has issue records.");
        } catch (SQLException e) {
            Alerts.error("Database error.\n" + e.getMessage());
        }
    }
}
