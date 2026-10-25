package banking;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Syllabus Concepts:
 * - Inheritance (MainApp extends JFrame)
 * - Java Swing GUI (CardLayout, BorderLayout, GridLayout, GridBagLayout, JOptionPane)
 * - Event Handling (ActionListener lambdas)
 * - Exception Handling (try-catch-finally for NumberFormatException & BankException)
 * - Event Dispatch Thread safety (SwingUtilities.invokeLater)
 */
public class MainApp extends JFrame {

    private static final String CARD_LOGIN = "LOGIN";
    private static final String CARD_DASHBOARD = "DASHBOARD";

    private static final Font HEADER_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    private static final Font UI_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Font BUTTON_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    private static final Font OUTPUT_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private final BankManager bankManager = new BankManager();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);

    // Login components
    private JTextField usernameField;
    private JPasswordField passwordField;

    // Dashboard output screen
    private JTextArea outputArea;

    public MainApp() {
        setTitle("Banking Management System");
        setSize(800, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window on screen

        mainContainer.add(createLoginPanel(), CARD_LOGIN);
        mainContainer.add(createDashboardPanel(), CARD_DASHBOARD);

        add(mainContainer);
        cardLayout.show(mainContainer, CARD_LOGIN);
    }

    // View 1: Centered Staff/Admin Login Screen
    private JPanel createLoginPanel() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(new Color(241, 245, 249));

        JPanel card = new JPanel(new BorderLayout(10, 15));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(25, 30, 25, 30));
        card.setPreferredSize(new Dimension(420, 250));

        JLabel titleLabel = new JLabel("Banking Management System — Staff/Admin Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        titleLabel.setForeground(new Color(25, 45, 90));

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 12));
        formPanel.setBackground(Color.WHITE);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(UI_FONT);
        usernameField = new JTextField();
        usernameField.setFont(UI_FONT);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(UI_FONT);
        passwordField = new JPasswordField();
        passwordField.setFont(UI_FONT);

        formPanel.add(userLabel);
        formPanel.add(usernameField);
        formPanel.add(passLabel);
        formPanel.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.setFont(BUTTON_FONT);
        loginButton.setBackground(new Color(25, 45, 90));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(e -> handleLogin());

        JLabel hintLabel = new JLabel("Team: Irfan & Srihari  |  Default: admin / 1234", SwingConstants.CENTER);
        hintLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
        hintLabel.setForeground(Color.GRAY);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(loginButton, BorderLayout.CENTER);
        bottomPanel.add(hintLabel, BorderLayout.SOUTH);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(formPanel, BorderLayout.CENTER);
        card.add(bottomPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginButton);
        outerPanel.add(card);
        return outerPanel;
    }

    // View 2: Main Dashboard (Top Navy Bar + Left Menu + Center Output Area)
    private JPanel createDashboardPanel() {
        JPanel dashboard = new JPanel(new BorderLayout());

        // Top Bar (BorderLayout.NORTH)
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(25, 45, 90));
        topBar.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel headerLabel = new JLabel("BANKING MANAGEMENT SYSTEM");
        headerLabel.setFont(HEADER_FONT);
        headerLabel.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(BUTTON_FONT);
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(e -> handleLogout());

        topBar.add(headerLabel, BorderLayout.WEST);
        topBar.add(logoutButton, BorderLayout.EAST);

        // Left Menu Panel (BorderLayout.WEST)
        JPanel menuPanel = new JPanel(new GridLayout(6, 1, 0, 10));
        menuPanel.setBorder(new EmptyBorder(15, 15, 15, 10));
        menuPanel.setPreferredSize(new Dimension(200, 0));
        menuPanel.setBackground(new Color(241, 245, 249));

        String[] buttonLabels = {
            "Create Account",
            "Deposit Money",
            "Withdraw Money",
            "Balance Enquiry",
            "Transaction History",
            "View All Accounts"
        };

        for (String label : buttonLabels) {
            JButton btn = new JButton(label);
            btn.setFont(BUTTON_FONT);
            btn.setFocusPainted(false);
            btn.addActionListener(e -> handleMenuAction(label));
            menuPanel.add(btn);
        }

        // Center Output Area (BorderLayout.CENTER)
        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setBorder(new EmptyBorder(15, 10, 15, 15));

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(OUTPUT_FONT);
        outputArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(outputArea);

        JPanel clearBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton clearButton = new JButton("Clear Screen");
        clearButton.setFont(UI_FONT);
        clearButton.setFocusPainted(false);
        clearButton.addActionListener(e -> outputArea.setText(""));
        clearBar.add(clearButton);

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(clearBar, BorderLayout.SOUTH);

        dashboard.add(topBar, BorderLayout.NORTH);
        dashboard.add(menuPanel, BorderLayout.WEST);
        dashboard.add(centerPanel, BorderLayout.CENTER);

        return dashboard;
    }

    private void handleLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        try {
            bankManager.login(user, pass);
            passwordField.setText("");
            outputArea.setText("Welcome to " + Account.BANK_NAME + "!\n"
                    + "Logged in as: " + user + "\n"
                    + "Select an operation from the left menu.\n\n");
            cardLayout.show(mainContainer, CARD_DASHBOARD);
        } catch (BankException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogout() {
        usernameField.setText("");
        passwordField.setText("");
        outputArea.setText("");
        cardLayout.show(mainContainer, CARD_LOGIN);
    }

    // Dispatches button clicks cleanly using switch statement and try-catch-finally
    private void handleMenuAction(String action) {
        try {
            switch (action) {
                case "Create Account":
                    handleCreateAccount();
                    break;
                case "Deposit Money":
                    handleDeposit();
                    break;
                case "Withdraw Money":
                    handleWithdraw();
                    break;
                case "Balance Enquiry":
                    handleBalanceEnquiry();
                    break;
                case "Transaction History":
                    appendOutput(bankManager.getTransactionHistoryText());
                    break;
                case "View All Accounts":
                    appendOutput(bankManager.getAllAccountsText());
                    break;
                default:
                    break;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numeric values for account number and amount.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (BankException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Banking Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            outputArea.setCaretPosition(outputArea.getDocument().getLength());
        }
    }

    private void handleCreateAccount() throws BankException {
        JTextField nameField = new JTextField();
        JComboBox<AccountType> typeBox = new JComboBox<>(AccountType.values());
        JTextField depositField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Holder Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Account Type:"));
        panel.add(typeBox);
        panel.add(new JLabel("Initial Deposit (Rs.):"));
        panel.add(depositField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Create New Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText();
            AccountType type = (AccountType) typeBox.getSelectedItem();
            double initialDeposit = Double.parseDouble(depositField.getText().trim());

            Account created = bankManager.createAccount(name, type, initialDeposit);
            appendOutput("Account Created Successfully!\n" + created);
        }
    }

    private void handleDeposit() throws BankException {
        JTextField accField = new JTextField();
        JTextField amtField = new JTextField();
        JTextField remarkField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Account Number:"));
        panel.add(accField);
        panel.add(new JLabel("Deposit Amount (Rs.):"));
        panel.add(amtField);
        panel.add(new JLabel("Remark (optional):"));
        panel.add(remarkField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Deposit Money",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int accNo = Integer.parseInt(accField.getText().trim());
            double amount = Double.parseDouble(amtField.getText().trim());
            String remark = remarkField.getText().trim();

            String receipt = remark.isEmpty()
                    ? bankManager.deposit(accNo, amount)
                    : bankManager.deposit(accNo, amount, remark);
            appendOutput(receipt);
        }
    }

    private void handleWithdraw() throws BankException {
        JTextField accField = new JTextField();
        JTextField amtField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.add(new JLabel("Account Number:"));
        panel.add(accField);
        panel.add(new JLabel("Withdrawal Amount (Rs.):"));
        panel.add(amtField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Withdraw Money",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int accNo = Integer.parseInt(accField.getText().trim());
            double amount = Double.parseDouble(amtField.getText().trim());

            String receipt = bankManager.withdraw(accNo, amount);
            appendOutput(receipt);
        }
    }

    private void handleBalanceEnquiry() throws BankException {
        String input = JOptionPane.showInputDialog(this, "Enter Account Number:", "Balance Enquiry",
                JOptionPane.PLAIN_MESSAGE);
        if (input != null && !input.trim().isEmpty()) {
            int accNo = Integer.parseInt(input.trim());
            appendOutput(bankManager.getBalanceSummary(accNo));
        }
    }

    private void appendOutput(String text) {
        outputArea.append(text + "\n\n");
    }

    public static void main(String[] args) {
        // Launch Swing UI safely on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
