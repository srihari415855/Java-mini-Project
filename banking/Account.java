package banking;

public abstract class Account implements BankOperations {

    // final constants: cannot be modified once initialized
    public static final String BANK_NAME = "Sunrise Engineering Bank";
    public static final double MIN_SAVINGS_BALANCE = 500.0;
    public static final double OVERDRAFT_LIMIT = 2000.0;

    // static counter shared by all Account objects to auto-generate unique IDs
    private static int nextAccountNumber = 1001;

    // private fields for Encapsulation
    private final int accountNumber;
    private String holderName;
    protected double balance; // protected so subclasses can update it directly
    private final AccountType type;

    // Constructor using 'this' keyword
    public Account(String holderName, double initialBalance, AccountType type) throws BankException {
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new BankException("Account holder name cannot be empty.");
        }
        if (initialBalance < 0) {
            throw new BankException("Initial deposit cannot be negative.");
        }
        this.accountNumber = nextAccountNumber++;
        this.holderName = holderName.trim();
        this.balance = initialBalance;
        this.type = type;
    }

    // Getters and Setters (Encapsulation)
    public int getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) throws BankException {
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new BankException("Holder name cannot be empty.");
        }
        this.holderName = holderName.trim();
    }

    public AccountType getType() {
        return type;
    }

    @Override
    public double getBalance() {
        return balance;
    }

    // Common deposit logic inherited by all subclasses
    @Override
    public void deposit(double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Deposit amount must be greater than zero.");
        }
        this.balance += amount;
    }

    // Abstract method: each account type enforces its own withdrawal rules
    @Override
    public abstract void withdraw(double amount) throws BankException;

    // Abstract method to show subclass-specific rules in summaries
    public abstract String getRuleSummary();

    @Override
    public String toString() {
        return String.format("Acc#%d | %-15s | %-7s | Balance: Rs. %.2f | %s",
                accountNumber, holderName, type, balance, getRuleSummary());
    }
}

/**
 * Subclass 1: SavingsAccount
 * Demonstrates Inheritance (extends), super() constructor call, and Method Overriding.
 * Enforces a minimum balance of Rs. 500.00.
 */
class SavingsAccount extends Account {

    public SavingsAccount(String holderName, double initialBalance) throws BankException {
        super(holderName, validateOpeningBalance(initialBalance), AccountType.SAVINGS); // Calls Account constructor
    }

    private static double validateOpeningBalance(double initialBalance) throws BankException {
        if (initialBalance < MIN_SAVINGS_BALANCE) {
            throw new BankException("Savings account requires minimum opening balance of Rs. " + MIN_SAVINGS_BALANCE);
        }
        return initialBalance;
    }

    @Override
    public void withdraw(double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Withdrawal amount must be greater than zero.");
        }
        if (this.balance - amount < MIN_SAVINGS_BALANCE) {
            throw new BankException(
                    "Insufficient balance! Savings account must maintain minimum Rs. " + MIN_SAVINGS_BALANCE);
        }
        this.balance -= amount;
    }

    @Override
    public String getRuleSummary() {
        return "Min Bal: Rs. " + MIN_SAVINGS_BALANCE;
    }
}

/**
 * Subclass 2: CurrentAccount
 * Demonstrates Inheritance (extends), super() constructor call, and Method Overriding.
 * Allows overdraft up to Rs. 2000.00.
 */
class CurrentAccount extends Account {

    public CurrentAccount(String holderName, double initialBalance) throws BankException {
        super(holderName, initialBalance, AccountType.CURRENT); // Calls Account constructor
    }

    @Override
    public void withdraw(double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Withdrawal amount must be greater than zero.");
        }
        if (this.balance - amount < -OVERDRAFT_LIMIT) {
            throw new BankException(
                    "Overdraft limit exceeded! Maximum overdraft allowed is Rs. " + OVERDRAFT_LIMIT);
        }
        this.balance -= amount;
    }

    @Override
    public String getRuleSummary() {
        return "Overdraft Limit: Rs. " + OVERDRAFT_LIMIT;
    }
}
