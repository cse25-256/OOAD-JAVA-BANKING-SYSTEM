
public class BankingService {

    // Register a new customer
    public void registerCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer information is required.");
        }

        try {
            new CustomerDAO().save(customer);
            System.out.println(customer.register());
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                    "Could not save customer registration.", e);
        }
    }

    // Authenticate customer during login
    public Customer authenticateCustomer(String username, String password)
            throws java.sql.SQLException {

        Customer customer =
                new CustomerDAO().findByUsername(username);

        if (customer != null && PasswordUtil.verifyPassword(
                password, customer.getPasswordHash())) {
            return customer;
        }

        return null;
    }

    // Open a new bank account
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
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                    "Could not save the account.", e);
        }
    }

    // Deposit money
    public void depositFunds(Account account, double amount) {
        validateAccountAndAmount(account, amount);

        double newBalance = account.getBalance() + amount;

        saveTransaction(account, newBalance, "Deposit",
                amount, "Funds deposited");

        account.setBalance(newBalance);
    }

    // Withdraw money
    public boolean withdrawFunds(Account account, double amount) {
        validateAccountAndAmount(account, amount);

        if (account instanceof SavingsAccount) {
            throw new IllegalArgumentException(
                    "Withdrawals are not allowed from savings accounts.");
        }

        if (amount > account.getBalance()) {
            throw new IllegalArgumentException("Insufficient funds.");
        }

        double newBalance = account.getBalance() - amount;

        saveTransaction(account, newBalance, "Withdrawal",
                amount, "Funds withdrawn");

        account.setBalance(newBalance);
        return true;
    }

    // Validate account and amount
    private void validateAccountAndAmount(Account account, double amount) {
        if (account == null) {
            throw new IllegalArgumentException(
                    "Please select an account.");
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Enter an amount greater than zero.");
        }
    }

    // Save transactions through TransactionDAO
    private void saveTransaction(Account account,
                                 double newBalance,
                                 String type,
                                 double amount,
                                 String description) {

        try {
            new TransactionDAO().saveTransaction(
                    account.getAccountNumber(),
                    newBalance,
                    type,
                    amount,
                    description
            );
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                    "Could not save the banking transaction.", e);
        }
    }

    // Process monthly interest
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

    // Get transaction history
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
