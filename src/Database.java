import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String DATABASE_URL =
            "jdbc:sqlite:database/apexbank.db";

    public static Connection getConnection() throws SQLException {
        try {
            Files.createDirectories(Path.of("database"));
        } catch (Exception e) {
            throw new SQLException("Could not create database folder.", e);
        }

        Connection connection =
                DriverManager.getConnection(DATABASE_URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    public static void initialize() throws SQLException {

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id TEXT PRIMARY KEY,
                    full_name TEXT NOT NULL,
                    address TEXT NOT NULL,
                    username TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                )
            """);

            statement.execute("""
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number TEXT PRIMARY KEY,
                    customer_id TEXT NOT NULL,
                    account_type TEXT NOT NULL,
                    balance REAL NOT NULL CHECK(balance >= 0),
                    date_opened TEXT NOT NULL,
                    status TEXT NOT NULL,
                    branch TEXT NOT NULL,
                    employer_name TEXT,
                    company_address TEXT,
                    monthly_interest_rate REAL,
                    FOREIGN KEY(customer_id)
                        REFERENCES customers(customer_id)
                )
            """);

            statement.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    transaction_id TEXT PRIMARY KEY,
                    account_number TEXT NOT NULL,
                    transaction_type TEXT NOT NULL,
                    amount REAL NOT NULL,
                    transaction_date TEXT NOT NULL,
                    description TEXT,
                    FOREIGN KEY(account_number)
                        REFERENCES accounts(account_number)
                )
            """);

            statement.execute("""
                CREATE INDEX IF NOT EXISTS idx_accounts_customer
                ON accounts(customer_id)
            """);

            statement.execute("""
                CREATE INDEX IF NOT EXISTS idx_transactions_account
                ON transactions(account_number)
            """);
        }
    }
}
