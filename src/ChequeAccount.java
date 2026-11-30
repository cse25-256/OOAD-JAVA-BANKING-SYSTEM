import java.time.LocalDate;

public class ChequeAccount extends Account {

    private String employerName;
    private String companyAddress;

    public ChequeAccount(String accountNumber, double balance,
                         LocalDate dateOpened, String status,
                         String branch, Customer owner,
                         String employerName, String companyAddress) {

        super(accountNumber, balance, dateOpened,
              status, branch, owner);

        this.employerName = employerName;
        this.companyAddress = companyAddress;
    }

    @Override
    public boolean withdraw(double amount) {

        if (amount > 0 && amount <= getBalance()) {

            setBalance(getBalance() - amount);

            System.out.println("Cheque withdrawal successful.");
            return true;

        } else {
            System.out.println("Insufficient funds or invalid amount.");
            return false;
        }
    }
    public String getEmployerName() {
        return employerName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

}
