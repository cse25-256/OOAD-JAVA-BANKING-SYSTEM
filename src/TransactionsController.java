import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import java.util.List;

public class TransactionsController {

    @FXML private TableView<Transaction> transactionsTable;
    @FXML private TableColumn<Transaction, String> transactionIDColumn;
    @FXML private TableColumn<Transaction, String> dateColumn;
    @FXML private TableColumn<Transaction, String> typeColumn;
    @FXML private TableColumn<Transaction, Double> amountColumn;
    @FXML private TableColumn<Transaction, String> descriptionColumn;

    @FXML
    public void initialize() {
        transactionIDColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionID"));
        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionDate"));
        typeColumn.setCellValueFactory(
                new PropertyValueFactory<>("transactionType"));
        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount"));
        descriptionColumn.setCellValueFactory(
                new PropertyValueFactory<>("description"));

        try {
            if (Session.getCurrentCustomer() != null) {
                String customerID =
                        Session.getCurrentCustomer().getCustomerID();

                List<Transaction> transactions =
                        new TransactionDAO().findByCustomerId(customerID);

                transactionsTable.setItems(
                        FXCollections.observableArrayList(transactions));
            }
        } catch (Exception e) {
            e.printStackTrace();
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
