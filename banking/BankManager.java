package banking;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class BankManager {

    // Hardcoded staff credentials for simple authentication
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "1234";

    // MySQL JDBC configuration (used only if MySQL & Connector/J are available)
    private static final String DB_URL = "jdbc:mysql://localhost:3306/bank_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";

    // Generic stores for accounts and transaction logs
    private final RecordStore<Account> accountStore = new RecordStore<>();
    private final RecordStore<String> transactionStore = new RecordStore<>();

    // Tracks if JDBC fallback notice was already shown
    private boolean dbNoticeShown = false;

    /**
     * Syllabus Concept: Generics
     * A reusable generic container class parameterized by type <T>.
     */
    public static class RecordStore<T> {
        private final List<T> items = new ArrayList<>();

        public void add(T item) {
            items.add(item);
        }

        public List<T> getAll() {
            return items;
        }

        public boolean isEmpty() {
            return items.isEmpty();
        }

        public int size() {
            return items.size();
        }
    }

    /**
     * Syllabus Concept: Multithreading (Thread subclass)
     * Prints an asynchronous audit confirmation message for each transaction.
     */
    private static class AuditLoggerThread extends Thread {
        private final String logMessage;

        public AuditLoggerThread(String logMessage) {
            this.logMessage = logMessage;
        }

        @Override
        public void run() {
            System.out.println("[Audit Thread] Logged -> " + logMessage);
        }
    }

    // Helper to trigger and wait for the audit thread using start() and join()
    private void logTransactionAsync(String entry) {
        transactionStore.add(entry);
        AuditLoggerThread logger = new AuditLoggerThread(entry);
        logger.start();
        try {
            logger.join(); // Wait briefly so console output stays neat before next prompt
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Staff Login validation using custom BankException
    public void login(String username, String password) throws BankException {
        if (!ADMIN_USER.equals(username) || !ADMIN_PASS.equals(password)) {
            throw new BankException("Invalid username or password!");
        }
    }

    // Alias kept for compatibility
    public void authenticate(String username, String password) throws BankException {
        login(username, password);
    }

    // Create Account using Enum (AccountType) and Dynamic Method Dispatch
    public Account createAccount(String holderName, AccountType type, double initialDeposit) throws BankException {
        Account account; // Base class reference (Polymorphism)
        if (type == AccountType.SAVINGS) {
            account = new SavingsAccount(holderName, initialDeposit);
        } else {
            account = new CurrentAccount(holderName, initialDeposit);
        }

        accountStore.add(account);

        // Wrapper & Autoboxing/Unboxing demonstration
        Integer boxedAccNo = account.getAccountNumber(); // Autoboxing int -> Integer
        Double boxedAmount = initialDeposit;             // Autoboxing double -> Double
        int accNo = boxedAccNo;                          // Unboxing Integer -> int
        double amt = boxedAmount;                        // Unboxing Double -> double

        String logEntry = String.format("CREATE | Acc#%d | %s | Opening: Rs. %.2f", accNo, type, amt);
        logTransactionAsync(logEntry);
        saveToDatabase(account, "CREATE", amt);

        return account;
    }

    // Method Overloading (1): Search account by account number
    public Account searchAccount(int accountNumber) throws BankException {
        // for-each loop over generic store
        for (Account acc : accountStore.getAll()) {
            if (acc.getAccountNumber() == accountNumber) {
                return acc;
            }
        }
        throw new BankException("Account #" + accountNumber + " not found.");
    }

    // Method Overloading (2): Search account by holder name
    public Account searchAccount(String holderName) throws BankException {
        for (Account acc : accountStore.getAll()) {
            if (acc.getHolderName().equalsIgnoreCase(holderName.trim())) {
                return acc;
            }
        }
        throw new BankException("No account found for holder: " + holderName);
    }

    // Method Overloading (1): Standard deposit (returns formatted receipt for GUI)
    public String deposit(int accountNumber, double amount) throws BankException {
        return deposit(accountNumber, amount, "Cash Deposit");
    }

    // Method Overloading (2): Deposit with custom remark (returns formatted receipt for GUI)
    public String deposit(int accountNumber, double amount, String remark) throws BankException {
        Account acc = searchAccount(accountNumber);
        Double boxedAmt = amount; // Autoboxing
        double amt = boxedAmt;    // Unboxing

        acc.deposit(amt);
        String receipt = acc.formatReceipt("DEPOSIT (" + remark + ")", amt);
        System.out.println(receipt);

        String logEntry = String.format("DEPOSIT | Acc#%d | Rs. %.2f | Note: %s",
                acc.getAccountNumber(), amt, remark);
        logTransactionAsync(logEntry);
        saveToDatabase(acc, "DEPOSIT", amt);
        return receipt + "\n[Audit Thread] Logged -> " + logEntry;
    }

    // Withdraw using Dynamic Method Dispatch (calls SavingsAccount or CurrentAccount withdraw)
    public String withdraw(int accountNumber, double amount) throws BankException {
        Account acc = searchAccount(accountNumber);
        Double boxedAmt = amount; // Autoboxing
        double amt = boxedAmt;    // Unboxing

        acc.withdraw(amt); // Dynamic Method Dispatch
        String receipt = acc.formatReceipt("WITHDRAWAL", amt);
        System.out.println(receipt);

        String logEntry = String.format("WITHDRAW | Acc#%d | Rs. %.2f | New Bal: Rs. %.2f",
                acc.getAccountNumber(), amt, acc.getBalance());
        logTransactionAsync(logEntry);
        saveToDatabase(acc, "WITHDRAW", amt);
        return receipt + "\n[Audit Thread] Logged -> " + logEntry;
    }

    // Balance Enquiry using interface default method checkBalance()
    public double checkBalance(int accountNumber) throws BankException {
        Account acc = searchAccount(accountNumber);
        return acc.checkBalance();
    }

    // Formatted balance enquiry summary for GUI display
    public String getBalanceSummary(int accountNumber) throws BankException {
        Account acc = searchAccount(accountNumber);
        return String.format(
                "--- BALANCE ENQUIRY ---%n"
                        + "Account No. : Acc#%d%n"
                        + "Holder Name : %s%n"
                        + "Account Type: %s%n"
                        + "Balance     : Rs. %.2f%n"
                        + "Rule        : %s",
                acc.getAccountNumber(), acc.getHolderName(), acc.getType(),
                acc.checkBalance(), acc.getRuleSummary());
    }

    // Returns formatted list of all accounts using for-each loop
    public String getAllAccountsText() {
        if (accountStore.isEmpty()) {
            return "No accounts registered yet.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("--- All Registered Accounts (").append(accountStore.size()).append(") ---\n");
        for (Account acc : accountStore.getAll()) {
            sb.append(acc).append("\n");
        }
        return sb.toString().trim();
    }

    // Returns formatted transaction history using for-each loop
    public String getTransactionHistoryText() {
        if (transactionStore.isEmpty()) {
            return "No transactions recorded yet.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("--- Transaction History (").append(transactionStore.size()).append(") ---\n");
        for (String record : transactionStore.getAll()) {
            sb.append(" * ").append(record).append("\n");
        }
        return sb.toString().trim();
    }

    // Display all accounts to console
    public void displayAllAccounts() {
        System.out.println("\n" + getAllAccountsText());
    }

    // Display transaction history to console
    public void displayTransactions() {
        System.out.println("\n" + getTransactionHistoryText());
    }

    /**
     * Syllabus Concept: JDBC with try-catch-finally & Safe In-Memory Fallback
     * Attempts to save account & transaction data to MySQL.
     * If MySQL driver or server is unavailable, catches the error gracefully
     * so the application continues working in memory without crashing.
     */
    public void saveToDatabase(Account account, String action, double amount) {
        if (dbNoticeShown) {
            return; // Already switched to in-memory mode
        }

        Connection conn = null;
        PreparedStatement accStmt = null;
        PreparedStatement txnStmt = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            String upsertAccountSql = "INSERT INTO accounts (account_number, holder_name, account_type, balance) "
                    + "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE balance = VALUES(balance)";
            accStmt = conn.prepareStatement(upsertAccountSql);
            accStmt.setInt(1, account.getAccountNumber());
            accStmt.setString(2, account.getHolderName());
            accStmt.setString(3, account.getType().name());
            accStmt.setDouble(4, account.getBalance());
            accStmt.executeUpdate();

            String insertTxnSql = "INSERT INTO transactions (account_number, action_type, amount) VALUES (?, ?, ?)";
            txnStmt = conn.prepareStatement(insertTxnSql);
            txnStmt.setInt(1, account.getAccountNumber());
            txnStmt.setString(2, action);
            txnStmt.setDouble(3, amount);
            txnStmt.executeUpdate();

        } catch (ClassNotFoundException | SQLException e) {
            dbNoticeShown = true;
            System.out.println("[JDBC Notice] MySQL/JDBC driver not connected ("
                    + e.getClass().getSimpleName() + "). Continuing in in-memory mode.");
        } finally {
            // Always close JDBC resources in finally block
            try {
                if (txnStmt != null) txnStmt.close();
                if (accStmt != null) accStmt.close();
                if (conn != null) conn.close();
            } catch (SQLException ignored) {
                // Safe cleanup
            }
        }
    }
}

