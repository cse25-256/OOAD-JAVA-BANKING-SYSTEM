
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ComboBox<String> roleBox;

    @FXML
    public void initialize() {
        roleBox.getItems().addAll("Customer", "Administrator");
    }

    @FXML
    private void handleLogin() {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String role = roleBox.getValue();

        if (username.isEmpty() || password.isEmpty() || role == null) {
            showAlert("Missing Information",
                    "Please select your role and enter your username and password.");
            return;
        }

        if (role.equals("Administrator")
                && username.equals("admin")
                && password.equals("admin123")) {

            try {
                Parent root = FXMLLoader.load(
                        getClass().getResource("/view/DashboardView.fxml")
                );

                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Apex Bank Dashboard");
                stage.show();

            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Error", "Could not open the dashboard.");
            }

        } else if (role.equals("Customer")) {

            try {
                CustomerDAO customerDAO = new CustomerDAO();
                Customer customer = customerDAO.findByUsername(username);

                if (customer != null && PasswordUtil.verifyPassword(
                        password, customer.getPasswordHash())) {
                    Session.setCurrentCustomer(customer);

                    try {
                        Parent root = FXMLLoader.load(
                                getClass().getResource("/view/DashboardView.fxml")
                        );

                        Stage stage = (Stage) usernameField.getScene().getWindow();
                        stage.setScene(new Scene(root));
                        stage.setTitle("Apex Bank - Customer Dashboard");
                        stage.show();

                    } catch (IOException e) {
                        e.printStackTrace();
                        showAlert("Error", "Could not open the customer dashboard.");
                    }

                } else {
                    showAlert("Login Failed",
                            "Incorrect username or password.");
                }

            } catch (SQLException e) {
                e.printStackTrace();
                showAlert("Database Error",
                        "Could not connect to the database.");
            }

        } else {
            showAlert("Login Failed",
                    "Invalid administrator username or password.");
        }
    }

    @FXML
    private void handleSignUp() {

        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/view/RegistrationView.fxml")
            );

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Apex Bank - Customer Registration");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Registration",
                    "The registration screen has not been created yet.");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}


