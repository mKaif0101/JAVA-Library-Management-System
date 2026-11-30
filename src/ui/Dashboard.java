package ui;

import app.Main;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import model.Student;

// Title bar + tabs. student == null means the admin is logged in.
public class Dashboard extends BorderPane {

    public Dashboard(Main main, Student student) {

        // ---- top bar ----
        Label title = new Label("Library Management System");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill:#1E40AF;");

        Label who;
        if (student == null) {
            who = new Label("Logged in as Admin");
        } else {
            who = new Label("Logged in as " + student.getName());
        }

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-color:red;");
        logoutButton.setOnAction(e -> main.showLoginPage());

        Region space = new Region();   // empty space that pushes the user name and Logout to the right
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox topBar = new HBox(15, title, space, who, logoutButton);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);

        setTop(topBar);
        if (student == null) {
            setCenter(makeAdminTabs());
        } else {
            setCenter(makeStudentTabs(student));
        }
    }

    // ---- admin tabs ----
    private TabPane makeAdminTabs() {
        AllBooks allBooks = new AllBooks(true);
        Students students = new Students();
        IssuedBooks issuedBooks = new IssuedBooks(null);

        TabPane tabs = new TabPane();
        tabs.setStyle("-fx-color:#87CEEB");
        tabs.getTabs().add(makeTab("All Books", allBooks));
        tabs.getTabs().add(makeTab("Add Book", new AddBook()));
        tabs.getTabs().add(makeTab("Students", students));
        tabs.getTabs().add(makeTab("Issued Books", issuedBooks));

        // when a tab is opened, reload its table so the data is fresh
        tabs.getSelectionModel().selectedItemProperty().addListener((observable, oldTab, newTab) -> {
            String name = newTab.getText();
            if (name.equals("All Books")) {
                allBooks.refresh();
            } else if (name.equals("Students")) {
                students.refresh();
            } else if (name.equals("Issued Books")) {
                issuedBooks.refresh();
            }
        });
        return tabs;
    }

    // ---- student tabs ----
    private TabPane makeStudentTabs(Student student) {
        AllBooks allBooks = new AllBooks(false);
        IssuedBooks myBooks = new IssuedBooks(student);

        TabPane tabs = new TabPane();
        tabs.setStyle("-fx-color:#87CEEB");
        tabs.getTabs().add(makeTab("All Books", allBooks));
        tabs.getTabs().add(makeTab("Issue Book", new IssueBook(student)));
        tabs.getTabs().add(makeTab("Return Book", new ReturnBook(student)));
        tabs.getTabs().add(makeTab("My Books", myBooks));

        tabs.getSelectionModel().selectedItemProperty().addListener((observable, oldTab, newTab) -> {
            String name = newTab.getText();
            if (name.equals("All Books")) {
                allBooks.refresh();
            } else if (name.equals("My Books")) {
                myBooks.refresh();
            }
        });
        return tabs;
    }

    private Tab makeTab(String name, Node content) {
        Tab tab = new Tab(name, content);
        tab.setClosable(false);
        return tab;
    }
}
