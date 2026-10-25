package banking;

public interface BankOperations {

    void deposit(double amount) throws BankException;

    void withdraw(double amount) throws BankException;

    double getBalance();

    // Default method in interface: provides a reusable balance check helper
    default double checkBalance() {
        return getBalance();
    }

    // Default method in interface: builds a formatted transaction receipt string
    default String formatReceipt(String action, double amount) {
        return "----------------------------------------\n"
                + "           TRANSACTION RECEIPT          \n"
                + "Action  : " + action + "\n"
                + String.format("Amount  : Rs. %.2f%n", amount)
                + String.format("Balance : Rs. %.2f%n", getBalance())
                + "----------------------------------------";
    }

    // Default method in interface: prints the formatted transaction receipt to console
    default void printReceipt(String action, double amount) {
        System.out.println(formatReceipt(action, amount));
    }
}

