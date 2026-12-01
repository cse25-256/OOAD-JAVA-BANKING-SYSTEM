
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransactionDAO {

    public void saveTransaction(String accountNumber,
                                double newBalance,
                                String transactionType,
                                double amount,
                                String description)
            throws SQLException {

        String updateSQL = """
            UPDATE accounts
            SET balance = ?
            WHERE account_number = ?
        """;

        String insertSQL = """
            INSERT INTO transactions
            (transaction_id, account_number, transaction_type,
             amount, transaction_date, description)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement update =
                             connection.prepareStatement(updateSQL)) {

                    update.setDouble(1, newBalance);
                    update.setString(2, accountNumber);

                    if (update.executeUpdate() != 1) {
                        throw new SQLException("Account was not found.");
                    }
                }

                try (PreparedStatement insert =
                             connection.prepareStatement(insertSQL)) {

                    insert.setString(1, UUID.randomUUID().toString());
                    insert.setString(2, accountNumber);
                    insert.setString(3, transactionType);
                    insert.setDouble(4, amount);
                    insert.setString(5, LocalDate.now().toString());
                    insert.setString(6, description);

                    insert.executeUpdate();
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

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
