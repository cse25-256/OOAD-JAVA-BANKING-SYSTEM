
import java.time.LocalDate;

public class BankingSystemTest {

    public static void main(String[] args) {

        Customer customer = new Customer(
                "C001",
                "Test Customer",
                "Gaborone",
                "testuser",
                "hashedPassword"
        );

        SavingsAccount savings = new SavingsAccount(
                "S001", 1000.00, LocalDate.now(),
                "Active", "Gaborone", customer
        );

        InvestmentAccount investment = new InvestmentAccount(
                "I001", 1000.00, LocalDate.now(),
                "Active", "Gaborone", customer, 0.05
        );

        ChequeAccount cheque = new ChequeAccount(
                "CH001", 1000.00, LocalDate.now(),
                "Active", "Gaborone", customer,
                "Example Employer", "Gaborone"
        );

        BankingService service = new BankingService();

        // Test 1: Savings withdrawal must be rejected
        savings.withdraw(100);
        System.out.println("Test 1 - Savings balance: "
                + savings.getBalance());

        // Test 2: Investment withdrawal
        investment.withdraw(100);
        System.out.println("Test 2 - Investment balance: "
                + investment.getBalance());

        // Test 3: Cheque withdrawal
        cheque.withdraw(100);
        System.out.println("Test 3 - Cheque balance: "
                + cheque.getBalance());

        // Test 4: Deposit
        service.depositFunds(savings, 200);
        System.out.println("Test 4 - Savings after deposit: "
                + savings.getBalance());

        // Test 5: Savings interest
        service.processMonthlyInterest(savings);
        System.out.println("Test 5 - Savings after interest: "
                + savings.getBalance());

        // Test 6: Investment interest
        service.processMonthlyInterest(investment);
        System.out.println("Test 6 - Investment after interest: "
                + investment.getBalance());

        // Test 7: Failed savings withdrawal
        service.withdrawFunds(savings, 100);
        System.out.println("Test 7 - Savings after rejected withdrawal: "
                + savings.getBalance());

        // Test 8: Invalid deposit
        service.depositFunds(cheque, -50);
        System.out.println("Test 8 - Cheque balance: "
                + cheque.getBalance());

        // Test 9: Insufficient investment funds
        service.withdrawFunds(investment, 5000);
        System.out.println("Test 9 - Investment balance: "
                + investment.getBalance());

        // Test 10: Transaction history
        System.out.println("Test 10 - Transaction history:");
        System.out.println(service.getTransactionHistory(savings));
    }
}

