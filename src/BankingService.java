
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

public class BankingService {

    public void registerCustomer(Customer customer) {
        if (customer != null) {
            System.out.println(customer.register());
        }
    }

    public void openAccount(Customer customer, Account account) {
        if (customer == null || account == null) {
            return;
        }

        if (account instanceof InvestmentAccount investment
                && !investment.validateInitialDeposit(account.getBalance())) {
            throw new IllegalArgumentException(
                    "Minimum investment deposit is P500.00.");
        }

        try {
            new AccountDAO().save(account);
            customer.openAccount(account);
            System.out.println("Account opened successfully.");
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not save the account.", e);
        }
    }

    public void depositFunds(Account account, double amount) {
        validateAccountAndAmount(account, amount);

        double newBalance = account.getBalance() + amount;

        saveTransaction(account, newBalance, "Deposit",
                amount, "Funds deposited");

        account.setBalance(newBalance);
    }

    public boolean withdrawFunds(Account account, double amount) {
        validateAccountAndAmount(account, amount);

        if (account instanceof SavingsAccount) {
            throw new IllegalArgumentException(
                    "Withdrawals are not allowed from savings accounts.");
        }

        if (amount > account.getBalance()) {
            throw new IllegalArgumentException(
                    "Insufficient funds.");
        }

        double newBalance = account.getBalance() - amount;

        saveTransaction(account, newBalance, "Withdrawal",
                amount, "Funds withdrawn");

        account.setBalance(newBalance);
        return true;
    }

    private void validateAccountAndAmount(Account account, double amount) {
        if (account == null) {
            throw new IllegalArgumentException("Please select an account.");
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Enter an amount greater than zero.");
        }
    }

    private void saveTransaction(Account account,
                                 double newBalance,
                                 String type,
                                 double amount,
                                 String description) {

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
                    update.setString(2, account.getAccountNumber());

                    if (update.executeUpdate() != 1) {
                        throw new SQLException("Account was not found.");
                    }
                }

                try (PreparedStatement insert =
                             connection.prepareStatement(insertSQL)) {
                    insert.setString(1, UUID.randomUUID().toString());
                    insert.setString(2, account.getAccountNumber());
                    insert.setString(3, type);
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

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not save the banking transaction.", e);
        }
    }

    public void processMonthlyInterest(Account account) {
        if (account instanceof InterestBearing interestAccount) {
            double interest = interestAccount.calculateMonthlyInterest();

            if (interest > 0 && Double.isFinite(interest)) {
                double newBalance = account.getBalance() + interest;

                saveTransaction(account, newBalance, "Interest",
                        interest, "Monthly interest credited");

                account.setBalance(newBalance);
            }
        }
    }

    public java.util.List<Transaction> getTransactionHistory(Account account) {
        if (account == null) {
            return java.util.List.of();
        }

        try {
            return new TransactionDAO().findByCustomerId(
                    account.getOwner().getCustomerID());
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                    "Could not load transaction history.", e);
        }
    }

}
