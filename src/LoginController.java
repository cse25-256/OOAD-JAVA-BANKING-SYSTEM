import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private Button togglePasswordButton;

    @FXML
    public void initialize() {
        passwordVisibleField.setManaged(false);
        passwordVisibleField.setVisible(false);
    }

    @FXML
    private void togglePasswordVisibility() {
        if (passwordField.isVisible()) {
            passwordVisibleField.setText(passwordField.getText());
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);
            togglePasswordButton.setText("Hide");
        } else {
            passwordField.setText(passwordVisibleField.getText());
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            togglePasswordButton.setText("Show");
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();

        String password = passwordField.isVisible()
                ? passwordField.getText()
                : passwordVisibleField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Missing Information",
                    "Please enter your username and password.");
            return;
        }

        try {
            CustomerDAO customerDAO = new CustomerDAO();
            Customer customer = customerDAO.findByUsername(username);

            if (customer != null && PasswordUtil.verifyPassword(
                    password, customer.getPasswordHash())) {

                Session.setCurrentCustomer(customer);

                Parent root = FXMLLoader.load(
                        getClass().getResource("/view/DashboardView.fxml"));

                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Apex Bank - Customer Dashboard");
                stage.show();

            } else {
                showAlert("Login Failed",
                        "Incorrect username or password.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error",
                    "Could not connect to the database.");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error",
                    "Could not open the customer dashboard.");
        }
    }

    @FXML
    private void handleSignUp() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/view/RegistrationView.fxml"));

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Apex Bank - Customer Registration");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Registration",
                    "Could not open the registration screen.");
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
