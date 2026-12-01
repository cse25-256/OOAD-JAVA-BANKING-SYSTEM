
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

public class RegistrationController {

    @FXML private TextField customerIdField;
    @FXML private TextField fullNameField;
    @FXML private TextField addressField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private Button togglePasswordButton;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final BankingService bankingService = new BankingService();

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
    private void handleRegister() {
        String customerID = customerIdField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String address = addressField.getText().trim();
        String username = usernameField.getText().trim();

        String password = passwordField.isVisible()
                ? passwordField.getText()
                : passwordVisibleField.getText();

        if (customerID.isEmpty() || fullName.isEmpty()
                || address.isEmpty() || username.isEmpty()
                || password.isEmpty()) {
            showAlert("Missing Information",
                    "Please fill in all registration fields.");
            return;
        }

        if (password.length() < 8) {
            showAlert("Weak Password",
                    "Your password must contain at least 8 characters.");
            return;
        }

        try {
            if (customerDAO.customerIDExists(customerID)
                    || customerDAO.findByUsername(username) != null) {
                showAlert("Registration Failed",
                        "That Customer ID or username is already registered.");
                return;
            }

            String passwordHash = PasswordUtil.hashPassword(password);

            Customer customer = new Customer(
                    customerID,
                    fullName,
                    address,
                    username,
                    passwordHash
            );

            bankingService.registerCustomer(customer);

            showAlert("Registration Successful",
                    "Your customer account has been saved successfully.");

            customerIdField.clear();
            fullNameField.clear();
            addressField.clear();
            usernameField.clear();
            passwordField.clear();
            passwordVisibleField.clear();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error",
                    "Could not check your registration details.");
        } catch (IllegalStateException e) {
            e.printStackTrace();
            showAlert("Database Error",
                    "Could not save your registration. Please try again.");
        }
    }

    @FXML
    private void backToLogin() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/view/LoginView.fxml"));

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Apex Bank Login");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error",
                    "Could not return to the login screen.");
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
