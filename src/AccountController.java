import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AccountController {

    @FXML private TableView<Account> accountsTable;
    @FXML private TableColumn<Account, String> accountNumberColumn;
    @FXML private TableColumn<Account, String> accountTypeColumn;
    @FXML private TableColumn<Account, Double> balanceColumn;
    @FXML private TableColumn<Account, String> statusColumn;

    private final BankingService bankingService = new BankingService();

    @FXML
    public void initialize() {
        accountNumberColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getAccountNumber()));

        accountTypeColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        getAccountType(data.getValue())));

        balanceColumn.setCellValueFactory(
                data -> new ReadOnlyObjectWrapper<>(
                        data.getValue().getBalance()));

        statusColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getStatus()));

        loadAccounts();
    }

    private String getAccountType(Account account) {
        if (account instanceof SavingsAccount) return "Savings";
        if (account instanceof ChequeAccount) return "Cheque";
        if (account instanceof InvestmentAccount) return "Investment";
        return "Unknown";
    }

    private void loadAccounts() {
        Customer customer = Session.getCurrentCustomer();

        if (customer == null) {
            accountsTable.setItems(
                    FXCollections.observableArrayList());
            return;
        }

        try {
            AccountDAO dao = new AccountDAO();

            List<Account> accounts =
                    dao.findByCustomerId(customer.getCustomerID());

            ObservableList<Account> rows =
                    FXCollections.observableArrayList(accounts);

            accountsTable.setItems(rows);

        } catch (SQLException e) {
            e.printStackTrace();

            new Alert(Alert.AlertType.ERROR,
                    "Could not load your accounts from the database.")
                    .showAndWait();
        }
    }

    @FXML
    private void openNewAccount() {
        Customer customer = Session.getCurrentCustomer();

        if (customer == null) {
            showMessage("Login Required",
                    "Please log in before opening an account.");
            return;
        }

        ChoiceDialog<String> typeDialog = new ChoiceDialog<>(
                "Savings", "Savings", "Cheque", "Investment");

        typeDialog.setTitle("Open New Account");
        typeDialog.setHeaderText("Choose your account type");
        typeDialog.setContentText("Account type:");

        Optional<String> selectedType = typeDialog.showAndWait();

        if (selectedType.isEmpty()) return;

        TextInputDialog depositDialog = new TextInputDialog("0");
        depositDialog.setTitle("Initial Deposit");
        depositDialog.setHeaderText(
                "Opening a " + selectedType.get() + " account");
        depositDialog.setContentText("Initial deposit (P):");

        Optional<String> enteredDeposit = depositDialog.showAndWait();

        if (enteredDeposit.isEmpty()) return;

        double amount;

        try {
            amount = Double.parseDouble(enteredDeposit.get().trim());

            if (!Double.isFinite(amount) || amount <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            showMessage("Invalid Deposit",
                    "Enter a valid amount greater than zero.");
            return;
        }

        String accountNumber = "ACC" +
                UUID.randomUUID().toString()
                        .replace("-", "")
                        .substring(0, 8)
                        .toUpperCase();

        Account newAccount;

        switch (selectedType.get()) {
            case "Savings":
                newAccount = new SavingsAccount(
                        accountNumber, amount, LocalDate.now(),
                        "Active", "Gaborone", customer);
                break;

            case "Cheque":
                Optional<String> employer = askForDetails(
                        "Employer Details", "Enter employer name:");

                if (employer.isEmpty()) return;

                Optional<String> address = askForDetails(
                        "Employer Details", "Enter company address:");

                if (address.isEmpty()) return;

                if (employer.get().isBlank()
                        || address.get().isBlank()) {
                    showMessage("Missing Details",
                            "Please enter both employer name and address.");
                    return;
                }

                newAccount = new ChequeAccount(
                        accountNumber, amount, LocalDate.now(),
                        "Active", "Gaborone", customer,
                        employer.get().trim(), address.get().trim());
                break;

            case "Investment":
                newAccount = new InvestmentAccount(
                        accountNumber, amount, LocalDate.now(),
                        "Active", "Gaborone", customer, 0.005);
                break;

            default:
                return;
        }

        try {
            bankingService.openAccount(customer, newAccount);
            loadAccounts();

            showMessage("Account Opened",
                    "Your " + selectedType.get()
                    + " account was opened successfully."
                    + "\nAccount number: " + accountNumber
                    + "\nInitial balance: P "
                    + String.format("%.2f", amount));

        } catch (IllegalArgumentException | IllegalStateException e) {
            showMessage("Could Not Open Account", e.getMessage());
        }
    }

    private Optional<String> askForDetails(String title, String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void goBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/view/DashboardView.fxml"));

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Apex Bank Dashboard");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
