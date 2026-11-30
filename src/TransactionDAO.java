import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public List<Transaction> findByCustomerId(String customerID)
            throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = """
            SELECT t.transaction_id, t.transaction_type,
                   t.amount, t.transaction_date, t.description
            FROM transactions t
            JOIN accounts a ON t.account_number = a.account_number
            WHERE a.customer_id = ?
            ORDER BY t.transaction_date DESC
        """;

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customerID);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    transactions.add(new Transaction(
                            result.getString("transaction_id"),
                            result.getString("transaction_type"),
                            result.getDouble("amount"),
                            LocalDate.parse(result.getString("transaction_date")),
                            result.getString("description")
                    ));
                }
            }
        }

        return transactions;
    }
}
