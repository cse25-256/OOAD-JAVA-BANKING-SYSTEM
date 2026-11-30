import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDAO {

    public void save(Customer customer) throws SQLException {

        String sql = """
            INSERT INTO customers
            (customer_id, full_name, address, username, password_hash)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customer.getCustomerID());
            statement.setString(2, customer.getFullName());
            statement.setString(3, customer.getAddress());
            statement.setString(4, customer.getUsername());
            statement.setString(5, customer.getPasswordHash());

            statement.executeUpdate();
        }
    }

    public Customer findByUsername(String username)
            throws SQLException {

        String sql = """
            SELECT customer_id, full_name, address,
                   username, password_hash
            FROM customers
            WHERE username = ?
        """;

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return new Customer(
                            result.getString("customer_id"),
                            result.getString("full_name"),
                            result.getString("address"),
                            result.getString("username"),
                            result.getString("password_hash")
                    );
                }
            }
        }

        return null;
    }

    public boolean customerIDExists(String customerID)
            throws SQLException {

        String sql =
                "SELECT 1 FROM customers WHERE customer_id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customerID);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public Customer findByCustomerID(String customerID)
            throws SQLException {

        String sql = """
            SELECT customer_id, full_name, address,
                   username, password_hash
            FROM customers
            WHERE customer_id = ?
        """;

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customerID);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Customer(
                            result.getString("customer_id"),
                            result.getString("full_name"),
                            result.getString("address"),
                            result.getString("username"),
                            result.getString("password_hash")
                    );
                }
            }
        }

        return null;
    }
}
