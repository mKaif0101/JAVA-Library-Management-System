package ui;

import dao.StudentDAO;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Student;

// Admin: list of students, add a student, delete a student.
// Only the students stored in this table can log in.
public class Students extends VBox {

    private StudentDAO studentDAO = new StudentDAO();
    private TableView<Student> table = new TableView<>();
    private TextField rollField = new TextField();
    private TextField nameField = new TextField();
    private PasswordField passwordField = new PasswordField();

    public Students() {
        setSpacing(10);
        setPadding(new Insets(15));

        Label heading = new Label("Students");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // table columns
        TableColumn<Student, Integer> idColumn = new TableColumn<>("Roll No");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Student, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setPrefWidth(300);

        table.getColumns().add(idColumn);
        table.getColumns().add(nameColumn);
        VBox.setVgrow(table, Priority.ALWAYS);

        // add student form
        rollField.setPromptText("Roll No");
        nameField.setPromptText("Name");
        passwordField.setPromptText("Password");
        Button addButton = new Button("Add student");
        addButton.setOnAction(e -> addStudent());
        HBox form = new HBox(10, rollField, nameField, passwordField, addButton);

        // refresh and delete buttons
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh());
        Button deleteButton = new Button("Delete selected student");
        deleteButton.setOnAction(e -> deleteStudent());
        HBox buttons = new HBox(10, refreshButton, deleteButton);

        getChildren().addAll(heading, form, buttons, table);
        refresh();
    }

    // Reads all students from the database and shows them in the table
    public void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(studentDAO.getAll()));
        } catch (SQLException e) {
            Alerts.error("Could not read the students.\n" + e.getMessage());
        }
    }

    private void addStudent() {
        try {
            int roll = Integer.parseInt(rollField.getText().trim());
            String name = nameField.getText().trim();
            String password = passwordField.getText();

            if (name.isEmpty() || password.isEmpty()) {
                Alerts.error("Name and password are required.");
                return;
            }

            studentDAO.add(roll, name, password);

            Alerts.info("Student added successfully.");
            rollField.clear();
            nameField.clear();
            passwordField.clear();
            refresh();

        } catch (NumberFormatException e) {
            Alerts.error("Roll no must be a number.");
        } catch (SQLIntegrityConstraintViolationException e) {
            Alerts.error("A student with this roll no already exists.");
        } catch (SQLException e) {
            Alerts.error("Database error.\n" + e.getMessage());
        }
    }

    private void deleteStudent() {
        Student student = table.getSelectionModel().getSelectedItem();
        if (student == null) {
            Alerts.error("Click a student in the table first.");
            return;
        }
        if (!Alerts.confirm("Delete student " + student.getName() + " (Roll No " + student.getId() + ")?")) {
            return;
        }

        try {
            // a student who still has an unreturned book cannot be deleted
            int notReturned = studentDAO.countNotReturned(student.getId());
            if (notReturned > 0) {
                Alerts.error("Cannot delete: this student has " + notReturned + " book(s) not returned yet.");
                return;
            }

            if (studentDAO.delete(student.getId())) {
                Alerts.info("Student deleted successfully.");
                refresh();
            } else {
                Alerts.error("Student not found.");
            }
        } catch (SQLException e) {
            Alerts.error("Database error.\n" + e.getMessage());
        }
    }
}
