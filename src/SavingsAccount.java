import java.time.LocalDate;

public class SavingsAccount extends Account
        implements InterestBearing {

    private double interestRate = 0.0005;

    public SavingsAccount(String accountNumber, double balance,
                          LocalDate dateOpened, String status,
                          String branch, Customer owner) {

        super(accountNumber, balance, dateOpened,
              status, branch, owner);
    }

    @Override
    public boolean withdraw(double amount) {
        System.out.println("Savings account withdrawals are not allowed.");
        return false;
    }

    @Override
    public double calculateMonthlyInterest() {

        return getBalance() * interestRate;
    }
}
