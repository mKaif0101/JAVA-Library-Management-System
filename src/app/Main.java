package app;

import dao.StudentDAO;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Student;
import ui.Alerts;
import ui.Dashboard;

// Starts the program and shows the login page.
public class Main extends Application {

    // Admin login details.
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    private Stage stage;
    private StudentDAO studentDAO = new StudentDAO();

    @Override
    public void start(Stage primaryStage) {
      
        stage = primaryStage;
        stage.setTitle("Library Management System");
        showLoginPage();
        stage.show();
    }

    public void showLoginPage() {
        Label title = new Label("Library Management System");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill:#1E40AF;");

        RadioButton studentRadio = new RadioButton("Student");
        studentRadio.setStyle("-fx-font-size: 15px;");
        RadioButton adminRadio = new RadioButton("Admin");
        adminRadio.setStyle("-fx-font-size: 15px;");
        ToggleGroup group = new ToggleGroup();
        studentRadio.setToggleGroup(group);
        adminRadio.setToggleGroup(group);
        studentRadio.setSelected(true);
        HBox radios = new HBox(20, studentRadio, adminRadio);

        Label userLabel = new Label("Roll No");
        userLabel.setStyle("-fx-font-size: 13px;");
        TextField userField = new TextField();
        Label passLabel = new Label("Password");
        passLabel.setStyle("-fx-font-size: 13px;");
        PasswordField passField = new PasswordField();
        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-font-size: 15px;");
        loginButton.setDefaultButton(true);   // pressing Enter clicks Login

        // change the label when Student / Admin is chosen
        studentRadio.setOnAction(e -> userLabel.setText("Roll No"));
        adminRadio.setOnAction(e -> userLabel.setText("Username"));

        loginButton.setOnAction(e -> {
            String user = userField.getText().trim();
            String password = passField.getText();

            if (adminRadio.isSelected()) {
                adminLogin(user, password);
            } else {
                studentLogin(user, password);
            }
        });

        VBox box = new VBox(10, title, radios, userLabel, userField, passLabel, passField, loginButton);
        box.setMaxWidth(500);

        BorderPane root = new BorderPane();
        root.setCenter(box);
        BorderPane.setAlignment(box, Pos.CENTER);
        root.setPadding(new Insets(30));

        stage.setScene(new Scene(root, 600, 500));
    }

    private void adminLogin(String user, String password) {
        if (user.equals(ADMIN_USER) && password.equals(ADMIN_PASS)) {
            showDashboard(null);   // null means admin
        } else {
            Alerts.error("Wrong admin username or password.");
        }
    }

    // A student can log in only if the roll no and password are in the students table
    private void studentLogin(String rollText, String password) {
        try {
            int rollNo = Integer.parseInt(rollText);   // throws NumberFormatException if not a number
            if (password.isEmpty()) {
                Alerts.error("Enter your password.");
                return;
            }

            Student student = studentDAO.login(rollNo, password);
            if (student == null) {
                Alerts.error("Wrong roll no or password.");
            } else {
                showDashboard(student);
            }

        } catch (NumberFormatException e) {
            Alerts.error("Roll no must be a number.");
        } catch (SQLException e) {
            Alerts.error("Login failed.\n" + e.getMessage());
        }
    }

    // student == null means the admin
    private void showDashboard(Student student) {
        stage.setScene(new Scene(new Dashboard(this, student), 900, 600));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
