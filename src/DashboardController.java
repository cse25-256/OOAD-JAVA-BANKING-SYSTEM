
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

public class DashboardController {

    private void openPage(String fileName, String title, ActionEvent event) {
        try {
            java.net.URL url = getClass().getResource("/view/" + fileName);

            if (url == null) {
                throw new RuntimeException("FXML NOT FOUND: /view/" + fileName);
            }

            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Page unavailable", e.getMessage());
        }
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void openDashboard() {
        showMessage("Dashboard", "You are already on the dashboard.");
    }

    @FXML
    private void openAccounts(ActionEvent event) {
        openPage("AccountView.fxml", "My Accounts", event);
    }

    @FXML
    private void openTransfer() {
        showMessage("Transfer Money", "Transfer feature.");
    }

    @FXML
    private void openTransactions(ActionEvent event) {
        openPage("TransactionsView.fxml", "Transactions", event);
    }

    @FXML
    private void openProfile() {
        showMessage("Profile", "Profile feature.");
    }

    @FXML
    private void logout(ActionEvent event) {
        Session.clear();
        openPage("LoginView.fxml", "Apex Bank Login", event);
    }
}
