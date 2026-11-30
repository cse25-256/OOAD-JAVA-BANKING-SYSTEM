import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class AccountController {

    @FXML
    private TableView<Account> accountsTable;

    @FXML
    private TableColumn<Account, String> accountNumberColumn;

    @FXML
    private TableColumn<Account, String> accountTypeColumn;

    @FXML
    private TableColumn<Account, Double> balanceColumn;

    @FXML
    private TableColumn<Account, String> statusColumn;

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
            accountsTable.setItems(FXCollections.observableArrayList());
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
