import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public void save(Account account) throws SQLException {

        if (account == null || account.getOwner() == null) {
            throw new IllegalArgumentException(
                    "Account and account owner are required.");
        }

        String accountType;
        String employerName = null;
        String companyAddress = null;
        Double interestRate = null;

        if (account instanceof SavingsAccount) {
            accountType = "Savings";
        } else if (account instanceof ChequeAccount) {
            accountType = "Cheque";
            ChequeAccount cheque = (ChequeAccount) account;
            employerName = cheque.getEmployerName();
            companyAddress = cheque.getCompanyAddress();
        } else if (account instanceof InvestmentAccount) {
            accountType = "Investment";
            InvestmentAccount investment =
                    (InvestmentAccount) account;
            interestRate = investment.getMonthlyInterestRate();
        } else {
            throw new IllegalArgumentException(
                    "Unsupported account type.");
        }

        String sql = """
            INSERT INTO accounts
            (account_number, customer_id, account_type, balance,
             date_opened, status, branch, employer_name,
             company_address, monthly_interest_rate)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, account.getAccountNumber());
            statement.setString(2, account.getOwner().getCustomerID());
            statement.setString(3, accountType);
            statement.setDouble(4, account.getBalance());
            statement.setString(5, account.getDateOpened().toString());
            statement.setString(6, account.getStatus());
            statement.setString(7, account.getBranch());
            statement.setString(8, employerName);
            statement.setString(9, companyAddress);

            if (interestRate == null) {
                statement.setNull(10, java.sql.Types.REAL);
            } else {
                statement.setDouble(10, interestRate);
            }

            statement.executeUpdate();
        }
    }

    public List<Account> findByCustomerId(String customerID)
            throws SQLException {

        List<Account> accounts = new ArrayList<>();

        String sql = """
            SELECT * FROM accounts
            WHERE customer_id = ?
            ORDER BY date_opened DESC
        """;

        CustomerDAO customerDAO = new CustomerDAO();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customerID);

            try (ResultSet result = statement.executeQuery()) {

                Customer owner = null;

                while (result.next()) {

                    if (owner == null) {
                        owner = customerDAO.findByCustomerID(customerID);
                    }

                    if (owner == null) {
                        continue;
                    }

                    String number =
                            result.getString("account_number");
                    double balance =
                            result.getDouble("balance");
                    LocalDate date =
                            LocalDate.parse(result.getString("date_opened"));
                    String status =
                            result.getString("status");
                    String branch =
                            result.getString("branch");
                    String type =
                            result.getString("account_type");

                    Account account = null;

                    switch (type) {
                        case "Savings":
                            account = new SavingsAccount(
                                    number, balance, date,
                                    status, branch, owner);
                            break;

                        case "Cheque":
                            account = new ChequeAccount(
                                    number, balance, date,
                                    status, branch, owner,
                                    result.getString("employer_name"),
                                    result.getString("company_address"));
                            break;

                        case "Investment":
                            account = new InvestmentAccount(
                                    number, balance, date,
                                    status, branch, owner,
                                    result.getDouble("monthly_interest_rate"));
                            break;
                    }

                    if (account != null) {
                        accounts.add(account);
                    }
                }
            }
        }

        return accounts;
    }

    public void updateBalance(String accountNumber, double balance)
            throws SQLException {

        String sql = """
            UPDATE accounts
            SET balance = ?
            WHERE account_number = ?
        """;

        try (Connection connection = Database.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDouble(1, balance);
            statement.setString(2, accountNumber);
            statement.executeUpdate();
        }
    }
}
