import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDateTime;


// ============================================================
// 1. TRANSACTION INTERFACE
// ============================================================

interface Transactionable {

    void execute();

    void displayTransaction();
}


// ============================================================
// 2. ABSTRACT ACCOUNT CLASS
// Demonstrates ABSTRACTION + ENCAPSULATION
// ============================================================

abstract class Account {

    private String accountNumber;
    private String accountHolder;
    private double balance;


    // Constructor
    public Account(String accountNumber,
                   String accountHolder,
                   double initialBalance) {

        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = initialBalance;
    }


    // Getters
    public String getAccountNumber() {
        return accountNumber;
    }


    public String getAccountHolder() {
        return accountHolder;
    }


    public double getBalance() {
        return balance;
    }


    // Deposit
    public void deposit(double amount) {

        if (amount <= 0) {

            throw new IllegalArgumentException(
                    "Deposit amount must be greater than zero."
            );
        }

        balance += amount;

        System.out.println();
        System.out.println("Deposit successful.");
        System.out.println("Amount deposited: " + amount);
    }


    // Withdraw
    public void withdraw(double amount) {

        if (amount <= 0) {

            throw new IllegalArgumentException(
                    "Withdrawal amount must be greater than zero."
            );
        }


        if (amount > balance) {

            throw new IllegalArgumentException(
                    "Insufficient funds."
            );
        }


        balance -= amount;

        System.out.println();
        System.out.println("Withdrawal successful.");
        System.out.println("Amount withdrawn: " + amount);
    }


    // Used by child classes
    protected void addToBalance(double amount) {

        balance += amount;
    }


    protected void subtractFromBalance(double amount) {

        balance -= amount;
    }


    // Abstract method
    public abstract void displayAccountType();


    // Display account information
    public void displayAccountDetails() {

        System.out.println("--------------------------------------");
        System.out.println("Account Number : " + accountNumber);
        System.out.println("Account Holder : " + accountHolder);
        System.out.println("Balance        : " + balance);

        displayAccountType();

        System.out.println("--------------------------------------");
    }
}


// ============================================================
// 3. SAVINGS ACCOUNT
// Demonstrates INHERITANCE + POLYMORPHISM
// ============================================================

class SavingsAccount extends Account {

    private double interestRate;


    public SavingsAccount(String accountNumber,
                          String accountHolder,
                          double initialBalance,
                          double interestRate) {

        super(accountNumber,
              accountHolder,
              initialBalance);

        this.interestRate = interestRate;
    }


    @Override
    public void displayAccountType() {

        System.out.println("Account Type   : Savings Account");
        System.out.println("Interest Rate  : " + interestRate + "%");
    }


    // Savings account specific method
    public void addInterest() {

        double interest =
                getBalance() * interestRate / 100;

        addToBalance(interest);

        System.out.println(
                "Interest added: " + interest);
    }
}


// ============================================================
// 4. CURRENT ACCOUNT
// Demonstrates INHERITANCE + METHOD OVERRIDING
// ============================================================

class CurrentAccount extends Account {

    private double overdraftLimit;


    public CurrentAccount(String accountNumber,
                          String accountHolder,
                          double initialBalance,
                          double overdraftLimit) {

        super(accountNumber,
              accountHolder,
              initialBalance);

        this.overdraftLimit = overdraftLimit;
    }


    @Override
    public void displayAccountType() {

        System.out.println("Account Type   : Current Account");
        System.out.println("Overdraft Limit: " + overdraftLimit);
    }


    // Current account can use overdraft
    @Override
    public void withdraw(double amount) {

        if (amount <= 0) {

            throw new IllegalArgumentException(
                    "Withdrawal amount must be greater than zero."
            );
        }


        if (amount >
                getBalance() + overdraftLimit) {

            throw new IllegalArgumentException(
                    "Withdrawal exceeds overdraft limit."
            );
        }


        subtractFromBalance(amount);

        System.out.println();
        System.out.println("Withdrawal successful.");
        System.out.println("Amount withdrawn: " + amount);
    }
}


// ============================================================
// 5. ABSTRACT TRANSACTION CLASS
// Demonstrates ABSTRACTION
// ============================================================

abstract class Transaction
        implements Transactionable {

    private String transactionId;
    private String date;


    public Transaction(String transactionId,
                       String date) {

        this.transactionId = transactionId;
        this.date = date;
    }


    public String getTransactionId() {

        return transactionId;
    }


    public String getDate() {

        return date;
    }


    @Override
    public abstract void execute();
}


// ============================================================
// 6. DEPOSIT TRANSACTION
// ============================================================

class DepositTransaction
        extends Transaction {

    private Account account;
    private double amount;


    public DepositTransaction(String transactionId,
                              String date,
                              Account account,
                              double amount) {

        super(transactionId, date);

        this.account = account;
        this.amount = amount;
    }


    @Override
    public void execute() {

        account.deposit(amount);
    }


    @Override
    public void displayTransaction() {

        System.out.println("--------------------------------------");
        System.out.println("Transaction Type: Deposit");
        System.out.println("Transaction ID  : "
                + getTransactionId());
        System.out.println("Date            : "
                + getDate());
        System.out.println("Account         : "
                + account.getAccountNumber());
        System.out.println("Amount          : "
                + amount);
        System.out.println("--------------------------------------");
    }
}


// ============================================================
// 7. WITHDRAWAL TRANSACTION
// ============================================================

class WithdrawalTransaction
        extends Transaction {

    private Account account;
    private double amount;


    public WithdrawalTransaction(String transactionId,
                                 String date,
                                 Account account,
                                 double amount) {

        super(transactionId, date);

        this.account = account;
        this.amount = amount;
    }


    @Override
    public void execute() {

        account.withdraw(amount);
    }


    @Override
    public void displayTransaction() {

        System.out.println("--------------------------------------");
        System.out.println("Transaction Type: Withdrawal");
        System.out.println("Transaction ID  : "
                + getTransactionId());
        System.out.println("Date            : "
                + getDate());
        System.out.println("Account         : "
                + account.getAccountNumber());
        System.out.println("Amount          : "
                + amount);
        System.out.println("--------------------------------------");
    }
}


// ============================================================
// 8. TRANSFER TRANSACTION
// ============================================================

class TransferTransaction
        extends Transaction {

    private Account sender;
    private Account receiver;
    private double amount;


    public TransferTransaction(String transactionId,
                               String date,
                               Account sender,
                               Account receiver,
                               double amount) {

        super(transactionId, date);

        this.sender = sender;
        this.receiver = receiver;
        this.amount = amount;
    }


    @Override
    public void execute() {

        if (amount <= 0) {

            throw new IllegalArgumentException(
                    "Transfer amount must be greater than zero."
            );
        }


        if (sender == receiver) {

            throw new IllegalArgumentException(
                    "You cannot transfer to the same account."
            );
        }


        if (amount > sender.getBalance()) {

            throw new IllegalArgumentException(
                    "Insufficient funds for transfer."
            );
        }


        sender.withdraw(amount);

        receiver.deposit(amount);

        System.out.println();
        System.out.println("Transfer successful.");
        System.out.println(
                "Amount transferred: " + amount);
    }


    @Override
    public void displayTransaction() {

        System.out.println("--------------------------------------");
        System.out.println("Transaction Type: Transfer");
        System.out.println("Transaction ID  : "
                + getTransactionId());
        System.out.println("Date            : "
                + getDate());
        System.out.println("From Account    : "
                + sender.getAccountNumber());
        System.out.println("To Account      : "
                + receiver.getAccountNumber());
        System.out.println("Amount          : "
                + amount);
        System.out.println("--------------------------------------");
    }
}


// ============================================================
// 9. CUSTOMER CLASS
// Demonstrates ENCAPSULATION + COMPOSITION
// ============================================================

class Customer {

    private String customerId;
    private String name;
    private String phoneNumber;

    // PIN is private
    private String pin;

    // Customer HAS accounts
    private List<Account> accounts;


    public Customer(String customerId,
                    String name,
                    String phoneNumber,
                    String pin) {

        this.customerId = customerId;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.pin = pin;

        accounts = new ArrayList<>();
    }


    public String getCustomerId() {

        return customerId;
    }


    public String getName() {

        return name;
    }


    public String getPhoneNumber() {

        return phoneNumber;
    }


    // Verify PIN
    public boolean verifyPin(String enteredPin) {

        return pin.equals(enteredPin);
    }


    // Add account
    public void addAccount(Account account) {

        accounts.add(account);
    }


    // Get accounts
    public List<Account> getAccounts() {

        return accounts;
    }
}


// ============================================================
// 10. ATM SYSTEM
// ============================================================

class ATMSystem {

    private Scanner scanner;

    // Stores all registered customers
    private List<Customer> customers;

    // Currently logged-in customer
    private Customer loggedInCustomer;

    // Transaction history
    private List<Transaction> transactions;


    public ATMSystem() {

        scanner = new Scanner(System.in);

        customers = new ArrayList<>();

        transactions = new ArrayList<>();
    }


    // ========================================================
    // START ATM
    // ========================================================

    public void start() {

        System.out.println();
        System.out.println("======================================");
        System.out.println("          WELCOME TO SIMPLE ATM");
        System.out.println("======================================");

        mainMenu();
    }


    // ========================================================
    // MAIN MENU
    // ========================================================

    private void mainMenu() {

        int choice = 0;


        do {

            System.out.println();
            System.out.println("======================================");
            System.out.println("              MAIN MENU");
            System.out.println("======================================");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.println("======================================");

            System.out.print("Choose an option: ");


            try {

                choice =
                        Integer.parseInt(
                                scanner.nextLine());


                switch (choice) {

                    case 1:
                        createAccount();
                        break;


                    case 2:
                        login();
                        break;


                    case 3:
                        System.out.println();
                        System.out.println(
                                "Thank you for using Simple ATM.");
                        break;


                    default:
                        System.out.println(
                                "Invalid option.");
                }


            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number.");

                choice = 0;
            }


        } while (choice != 3);
    }


    // ========================================================
    // CREATE ACCOUNT
    // ========================================================

    private void createAccount() {

        System.out.println();
        System.out.println("======================================");
        System.out.println("           CREATE ACCOUNT");
        System.out.println("======================================");


        // Customer name
        System.out.print("Enter your full name: ");

        String name =
                scanner.nextLine();


        // Phone number
        System.out.print("Enter your phone number: ");

        String phoneNumber =
                scanner.nextLine();


        // Choose account type
        System.out.println();
        System.out.println("Choose account type:");
        System.out.println("1. Savings Account");
        System.out.println("2. Current Account");

        System.out.print("Choice: ");

        int accountType;


        try {

            accountType =
                    Integer.parseInt(
                            scanner.nextLine());

        } catch (NumberFormatException e) {

            System.out.println(
                    "Invalid account type.");

            return;
        }


        if (accountType != 1 &&
            accountType != 2) {

            System.out.println(
                    "Invalid account type.");

            return;
        }


        // Initial deposit
        double initialDeposit;


        try {

            System.out.print(
                    "Enter initial deposit: ");

            initialDeposit =
                    Double.parseDouble(
                            scanner.nextLine());


            if (initialDeposit < 0) {

                System.out.println(
                        "Initial deposit cannot be negative.");

                return;
            }


        } catch (NumberFormatException e) {

            System.out.println(
                    "Please enter a valid amount.");

            return;
        }


        // ====================================================
        // CREATE PIN
        // ====================================================

        String pin;
        String confirmPin;


        while (true) {

            System.out.println();
            System.out.println("Create a 4-digit PIN.");

            System.out.print("Enter PIN: ");

            pin = scanner.nextLine();


            if (!pin.matches("\\d{4}")) {

                System.out.println(
                        "PIN must contain exactly 4 digits.");

                continue;
            }


            System.out.print(
                    "Confirm PIN: ");

            confirmPin =
                    scanner.nextLine();


            if (!pin.equals(confirmPin)) {

                System.out.println(
                        "PINs do not match.");

                continue;
            }


            break;
        }


        // ====================================================
        // GENERATE CUSTOMER ID
        // ====================================================

        String customerId =
                "C"
                + String.format(
                        "%03d",
                        customers.size() + 1);


        // ====================================================
        // GENERATE ACCOUNT NUMBER
        // ====================================================

        String accountNumber =
                generateAccountNumber();


        // ====================================================
        // CREATE CUSTOMER
        // ====================================================

        Customer customer =
                new Customer(
                        customerId,
                        name,
                        phoneNumber,
                        pin);


        // ====================================================
        // CREATE ACCOUNT
        // ====================================================

        Account account;


        if (accountType == 1) {

            // Savings account
            account =
                    new SavingsAccount(
                            accountNumber,
                            name,
                            initialDeposit,
                            5.0);

        } else {

            // Current account
            account =
                    new CurrentAccount(
                            accountNumber,
                            name,
                            initialDeposit,
                            5000.0);
        }


        // Add account to customer
        customer.addAccount(account);


        // Save customer
        customers.add(customer);


        // ====================================================
        // DISPLAY SUCCESS
        // ====================================================

        System.out.println();
        System.out.println("======================================");
        System.out.println("       ACCOUNT CREATED SUCCESSFULLY");
        System.out.println("======================================");

        System.out.println(
                "Customer ID   : " + customerId);

        System.out.println(
                "Account Number: " + accountNumber);

        System.out.println(
                "Account Holder: " + name);

        System.out.println(
                "Initial Balance: " + initialDeposit);

        System.out.println(
                "PIN created successfully.");

        System.out.println(
                "Please remember your account number and PIN.");

        System.out.println("======================================");
    }


    // ========================================================
    // GENERATE ACCOUNT NUMBER
    // ========================================================

    private String generateAccountNumber() {

        return "10"
                + String.format(
                        "%04d",
                        customers.size() + 1);
    }


    // ========================================================
    // LOGIN
    // ========================================================

    private void login() {

        System.out.println();
        System.out.println("======================================");
        System.out.println("                LOGIN");
        System.out.println("======================================");


        if (customers.isEmpty()) {

            System.out.println(
                    "No accounts exist yet.");

            System.out.println(
                    "Please create an account first.");

            return;
        }


        System.out.print(
                "Enter account number: ");

        String accountNumber =
                scanner.nextLine();


        System.out.print(
                "Enter PIN: ");

        String pin =
                scanner.nextLine();


        Customer customer =
                findCustomerByAccountNumber(
                        accountNumber);


        if (customer == null) {

            System.out.println(
                    "Account not found.");

            return;
        }


        // Verify PIN
        if (!customer.verifyPin(pin)) {

            System.out.println(
                    "Incorrect PIN.");

            return;
        }


        // Login successful
        loggedInCustomer = customer;


        System.out.println();
        System.out.println(
                "Login successful.");

        System.out.println(
                "Welcome, "
                + customer.getName()
                + "!");


        // Open ATM menu
        atmMenu();
    }


    // ========================================================
    // FIND CUSTOMER
    // ========================================================

    private Customer findCustomerByAccountNumber(
            String accountNumber) {

        for (Customer customer : customers) {

            for (Account account :
                    customer.getAccounts()) {

                if (account.getAccountNumber()
                        .equals(accountNumber)) {

                    return customer;
                }
            }
        }


        return null;
    }


    // ========================================================
    // ATM MENU AFTER LOGIN
    // ========================================================

    private void atmMenu() {

        int choice = 0;


        do {

            System.out.println();
            System.out.println("======================================");
            System.out.println("              ATM MENU");
            System.out.println("======================================");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Funds");
            System.out.println("3. Withdraw Funds");
            System.out.println("4. Transfer Money");
            System.out.println("5. Account Details");
            System.out.println("6. Transaction History");
            System.out.println("7. Logout");
            System.out.println("======================================");


            System.out.print("Choose an option: ");


            try {

                choice =
                        Integer.parseInt(
                                scanner.nextLine());


                switch (choice) {

                    case 1:
                        checkBalance();
                        break;


                    case 2:
                        depositFunds();
                        break;


                    case 3:
                        withdrawFunds();
                        break;


                    case 4:
                        transferMoney();
                        break;


                    case 5:
                        displayAccounts();
                        break;


                    case 6:
                        displayTransactionHistory();
                        break;


                    case 7:
                        logout();
                        break;


                    default:
                        System.out.println(
                                "Invalid option.");
                }


            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number.");

                choice = 0;
            }


        } while (choice != 7);
    }


    // ========================================================
    // SELECT ACCOUNT
    // ========================================================

    private Account selectAccount() {

        List<Account> accounts =
                loggedInCustomer.getAccounts();


        if (accounts.size() == 1) {

            return accounts.get(0);
        }


        System.out.println();
        System.out.println(
                "Select an account:");


        for (int i = 0;
             i < accounts.size();
             i++) {

            Account account =
                    accounts.get(i);


            System.out.println(
                    (i + 1)
                    + ". "
                    + account.getAccountNumber()
                    + " - Balance: "
                    + account.getBalance());
        }


        try {

            int choice =
                    Integer.parseInt(
                            scanner.nextLine());


            if (choice >= 1 &&
                choice <= accounts.size()) {

                return accounts.get(choice - 1);
            }


        } catch (NumberFormatException e) {

            System.out.println(
                    "Invalid selection.");
        }


        return null;
    }


    // ========================================================
    // CHECK BALANCE
    // ========================================================

    private void checkBalance() {

        Account account =
                selectAccount();


        if (account != null) {

            System.out.println();
            System.out.println(
                    "Current Balance: "
                    + account.getBalance());
        }
    }


    // ========================================================
    // DEPOSIT
    // ========================================================

    private void depositFunds() {

        Account account =
                selectAccount();


        if (account == null) {

            return;
        }


        try {

            System.out.print(
                    "Enter amount to deposit: ");


            double amount =
                    Double.parseDouble(
                            scanner.nextLine());


            Transaction transaction =
                    new DepositTransaction(
                            generateTransactionId(),
                            getCurrentDate(),
                            account,
                            amount);


            transaction.execute();

            transaction.displayTransaction();

            transactions.add(transaction);


        } catch (NumberFormatException e) {

            System.out.println(
                    "Please enter a valid amount.");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Error: "
                    + e.getMessage());
        }
    }


    // ========================================================
    // WITHDRAW
    // ========================================================

    private void withdrawFunds() {

        Account account =
                selectAccount();


        if (account == null) {

            return;
        }


        try {

            System.out.print(
                    "Enter amount to withdraw: ");


            double amount =
                    Double.parseDouble(
                            scanner.nextLine());


            Transaction transaction =
                    new WithdrawalTransaction(
                            generateTransactionId(),
                            getCurrentDate(),
                            account,
                            amount);


            transaction.execute();

            transaction.displayTransaction();

            transactions.add(transaction);


        } catch (NumberFormatException e) {

            System.out.println(
                    "Please enter a valid amount.");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Error: "
                    + e.getMessage());
        }
    }


    // ========================================================
    // TRANSFER
    // ========================================================

    private void transferMoney() {

        System.out.println();
        System.out.println("========== TRANSFER MONEY ==========");


        Account sender =
                selectAccount();


        if (sender == null) {

            return;
        }


        System.out.print(
                "Enter destination account number: ");

        String destination =
                scanner.nextLine();


        Account receiver = null;


        // Search for destination account
        for (Customer customer :
                customers) {

            for (Account account :
                    customer.getAccounts()) {

                if (account.getAccountNumber()
                        .equals(destination)) {

                    receiver = account;

                    break;
                }
            }


            if (receiver != null) {

                break;
            }
        }


        if (receiver == null) {

            System.out.println(
                    "Destination account not found.");

            return;
        }


        try {

            System.out.print(
                    "Enter amount to transfer: ");


            double amount =
                    Double.parseDouble(
                            scanner.nextLine());


            Transaction transaction =
                    new TransferTransaction(
                            generateTransactionId(),
                            getCurrentDate(),
                            sender,
                            receiver,
                            amount);


            transaction.execute();

            transaction.displayTransaction();

            transactions.add(transaction);


        } catch (NumberFormatException e) {

            System.out.println(
                    "Please enter a valid amount.");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Error: "
                    + e.getMessage());
        }
    }


    // ========================================================
    // DISPLAY ACCOUNT DETAILS
    // ========================================================

    private void displayAccounts() {

        System.out.println();
        System.out.println(
                "========== ACCOUNT DETAILS ==========");


        for (Account account :
                loggedInCustomer.getAccounts()) {

            account.displayAccountDetails();
        }
    }


    // ========================================================
    // TRANSACTION HISTORY
    // ========================================================

    private void displayTransactionHistory() {

        System.out.println();
        System.out.println(
                "======= TRANSACTION HISTORY =======");


        if (transactions.isEmpty()) {

            System.out.println(
                    "No transactions have been made.");

            return;
        }


        for (Transaction transaction :
                transactions) {

            transaction.displayTransaction();
        }
    }


    // ========================================================
    // GENERATE TRANSACTION ID
    // ========================================================

    private String generateTransactionId() {

        return "TXN"
                + String.format(
                        "%04d",
                        transactions.size() + 1);
    }


    // ========================================================
    // GET DATE
    // ========================================================

    private String getCurrentDate() {

        return LocalDateTime
                .now()
                .toString();
    }


    // ========================================================
    // LOGOUT
    // ========================================================

    private void logout() {

        loggedInCustomer = null;

        System.out.println();
        System.out.println(
                "You have been successfully logged out.");
    }
}


// ============================================================
// 11. MAIN CLASS
// ============================================================

public class ATM {

    public static void main(String[] args) {

        // Create the ATM system
        ATMSystem atm =
                new ATMSystem();


        // Start the ATM
        atm.start();
    }
}