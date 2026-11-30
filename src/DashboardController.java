import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label balanceLabel;
    @FXML private Label accountCountLabel;

    private final AccountDAO accountDAO = new AccountDAO();
    private final BankingService bankingService = new BankingService();
    private List<Account> accounts = List.of();

    @FXML
    public void initialize() {
        refreshDashboard();
    }

    private void refreshDashboard() {
        Customer customer = Session.getCurrentCustomer();

        if (customer == null) {
            welcomeLabel.setText("Welcome");
            balanceLabel.setText("P 0.00");
            accountCountLabel.setText("0");
            accounts = List.of();
            return;
        }

        welcomeLabel.setText("Welcome, " + customer.getFullName());

        try {
            accounts = accountDAO.findByCustomerId(
                    customer.getCustomerID());

            double totalBalance = accounts.stream()
                    .mapToDouble(Account::getBalance)
                    .sum();

            balanceLabel.setText(String.format(
                    java.util.Locale.US, "P %,.2f", totalBalance));

            accountCountLabel.setText(String.valueOf(accounts.size()));

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("Database Error",
                    "Could not load your account information.");
        }
    }

    private void openPage(String fileName, String title,
                          ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/view/" + fileName));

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
        refreshDashboard();
    }

    @FXML
    private void openAccounts(ActionEvent event) {
        openPage("AccountView.fxml", "My Accounts", event);
    }

    @FXML
    private void openTransfer() {
        showMessage("Transfer Money",
                "The transfer feature has not been connected yet.");
    }

    @FXML
    private void openTransactions(ActionEvent event) {
        openPage("TransactionsView.fxml", "Transactions", event);
    }

    @FXML
    private void openProfile() {
        Customer customer = Session.getCurrentCustomer();

        if (customer != null) {
            showMessage("My Profile",
                    "Name: " + customer.getFullName()
                    + "\nCustomer ID: " + customer.getCustomerID()
                    + "\nAddress: " + customer.getAddress()
                    + "\nUsername: " + customer.getUsername());
        }
    }

    @FXML
    private void depositMoney() {
        performTransaction(true);
    }

    @FXML
    private void withdrawMoney() {
        performTransaction(false);
    }

    private void performTransaction(boolean deposit) {
        if (accounts == null || accounts.isEmpty()) {
            refreshDashboard();

            if (accounts.isEmpty()) {
                showMessage("No Accounts",
                        "You do not have any accounts to use yet.");
                return;
            }
        }

        List<String> accountNumbers = accounts.stream()
                .map(Account::getAccountNumber)
                .toList();

        ChoiceDialog<String> accountDialog =
                new ChoiceDialog<>(accountNumbers.get(0), accountNumbers);

        accountDialog.setTitle(deposit ? "Deposit Money" : "Withdraw Money");
        accountDialog.setHeaderText("Select the account");
        accountDialog.setContentText("Account number:");

        Optional<String> selected = accountDialog.showAndWait();

        if (selected.isEmpty()) {
            return;
        }

        Account account = accounts.stream()
                .filter(a -> a.getAccountNumber().equals(selected.get()))
                .findFirst()
                .orElse(null);

        if (account == null) {
            showMessage("Error", "The selected account could not be found.");
            return;
        }

        TextInputDialog amountDialog = new TextInputDialog();
        amountDialog.setTitle(deposit ? "Deposit Money" : "Withdraw Money");
        amountDialog.setHeaderText(
                "Current balance: P " + String.format("%.2f", account.getBalance()));
        amountDialog.setContentText("Enter amount (P):");

        Optional<String> enteredAmount = amountDialog.showAndWait();

        if (enteredAmount.isEmpty()) {
            return;
        }

        try {
            double amount = Double.parseDouble(
                    enteredAmount.get().trim());

            if (deposit) {
                bankingService.depositFunds(account, amount);
            } else {
                bankingService.withdrawFunds(account, amount);
            }

            refreshDashboard();

            showMessage("Successful",
                    (deposit ? "Deposit" : "Withdrawal")
                    + " completed successfully.");

        } catch (NumberFormatException e) {
            showMessage("Invalid Amount",
                    "Please enter a valid number.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            showMessage("Transaction Unsuccessful", e.getMessage());
        }
    }

    @FXML
    private void logout(ActionEvent event) {
        Session.clear();
        openPage("LoginView.fxml", "Apex Bank Login", event);
    }
}
