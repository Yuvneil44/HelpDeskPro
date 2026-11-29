import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

abstract class User {
    protected String username;
    protected String password;
    protected String name;

    public User(String username, String password, String name) {
        this.username = username;
        this.password = password;
        this.name = name;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }

    public abstract String getRole();
}

class Customer extends User {
    private boolean approved;

    public Customer(String username, String password, String name, boolean approved) {
        super(username, password, name);
        this.approved = approved;
    }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }

    @Override
    public String getRole() { return "Customer"; }
}

class Admin extends User {
    public Admin(String username, String password, String name) {
        super(username, password, name);
    }

    @Override
    public String getRole() { return "Admin"; }
}

class Technician {
    private String name;
    private String specialty;

    public Technician(String name, String specialty) {
        this.name = name;
        this.specialty = specialty;
    }

    public String getName() { return name; }
    public String getSpecialty() { return specialty; }

    @Override
    public String toString() {
        return name + " (" + specialty + ")";
    }
}

class Ticket {
    private String ticketId;
    private String customerUsername;
    private String category;
    private String description;
    private String assignedTech;
    private String status;
    private String createdTime;
    private String resolutionTime;
    private String delayReason;
    private int rating;
    private String feedback;

    public Ticket(String ticketId, String customerUsername, String category, String description,
                  String assignedTech, String status, String createdTime, String resolutionTime,
                  String delayReason, int rating, String feedback) {
        this.ticketId = ticketId;
        this.customerUsername = customerUsername;
        this.category = category;
        this.description = description;
        this.assignedTech = assignedTech;
        this.status = status;
        this.createdTime = createdTime;
        this.resolutionTime = resolutionTime;
        this.delayReason = delayReason;
        this.rating = rating;
        this.feedback = feedback;
    }

    public String getTicketId() { return ticketId; }
    public String getCustomerUsername() { return customerUsername; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getAssignedTech() { return assignedTech; }
    public void setAssignedTech(String assignedTech) { this.assignedTech = assignedTech; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedTime() { return createdTime; }
    public String getResolutionTime() { return resolutionTime; }
    public void setResolutionTime(String resolutionTime) { this.resolutionTime = resolutionTime; }
    public String getDelayReason() { return delayReason; }
    public void setDelayReason(String delayReason) { this.delayReason = delayReason; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
}

class HelpDeskManager {
    private static final String USERS_FILE = "users.csv";
    private static final String TICKETS_FILE = "tickets.csv";
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private List<Customer> customers = new ArrayList<>();
    private List<Ticket> tickets = new ArrayList<>();
    private List<Technician> technicians = new ArrayList<>();
    private Admin defaultAdmin = new Admin("admin", "iamadmin123", "System Administrator");

    public HelpDeskManager() {
        technicians.add(new Technician("Cris Ronaldo", "Network/Wi-Fi"));
        technicians.add(new Technician("Leo Messi", "Software/OS"));
        technicians.add(new Technician("Robert Lewa", "Hardware"));
        technicians.add(new Technician("Harry Kane", "Account/Login"));

        loadUsers();
        loadTickets();
    }

    public Admin getAdmin() { return defaultAdmin; }
    public List<Customer> getCustomers() { return customers; }
    public List<Ticket> getTickets() { return tickets; }
    public List<Technician> getTechnicians() { return technicians; }

    public void addCustomer(Customer c) {
        customers.add(c);
        saveUsers();
    }

    public void addTicket(Ticket t) {
        tickets.add(t);
        saveTickets();
    }

    public String generateTicketId() {
        loadTickets(); 
        return "TKT-" + (1000 + tickets.size() + 1);
    }

    public String getMostCommonProblem() {
        if (tickets.isEmpty()) return "No tickets yet";
        Map<String, Integer> counts = new HashMap<>();
        for (Ticket t : tickets) {
            counts.put(t.getCategory(), counts.getOrDefault(t.getCategory(), 0) + 1);
        }
        String topCat = "";
        int max = 0;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                topCat = entry.getKey();
            }
        }
        return topCat + " (" + max + " tickets)";
    }

    public void saveUsers() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (Customer c : customers) {
                pw.println(c.getUsername() + "," + c.getPassword() + "," + c.getName() + "," + c.isApproved());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadUsers() {
        customers.clear();
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            customers.add(new Customer("student", "123", "Default Student", true));
            saveUsers();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 4) {
                    customers.add(new Customer(parts[0], parts[1], parts[2], Boolean.parseBoolean(parts[3])));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveTickets() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TICKETS_FILE))) {
            for (Ticket t : tickets) {
                String safeDesc = t.getDescription() != null ? t.getDescription().replace(",", ";") : "";
                String safeDelay = t.getDelayReason() != null ? t.getDelayReason().replace(",", ";") : "";
                String safeFeedback = t.getFeedback() != null ? t.getFeedback().replace(",", ";") : "";
                
                pw.println(String.join(",", 
                    t.getTicketId(), 
                    t.getCustomerUsername(), 
                    t.getCategory(),
                    safeDesc, 
                    t.getAssignedTech(), 
                    t.getStatus(), 
                    t.getCreatedTime(), 
                    t.getResolutionTime(),
                    safeDelay,
                    String.valueOf(t.getRating()),
                    safeFeedback
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadTickets() {
        tickets.clear(); 
        File file = new File(TICKETS_FILE);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length >= 8) {
                    String id = p[0];
                    String cust = p[1];
                    String cat = p[2];
                    String desc = p[3];
                    String tech = p[4];
                    String status = p[5];
                    String cTime = p[6];
                    String rTime = p[7];
                    String delay = p.length > 8 ? p[8] : "";
                    int rat = (p.length > 9 && !p[9].isEmpty()) ? Integer.parseInt(p[9]) : 0;
                    String feed = p.length > 10 ? p[10] : "";
                    
                    tickets.add(new Ticket(id, cust, cat, desc, tech, status, cTime, rTime, delay, rat, feed));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

public class HelpDeskPro extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private HelpDeskManager manager = new HelpDeskManager();
    private Customer currentCustomer;

    public HelpDeskPro() {
        setTitle("HelpDesk Pro - IT Support Ticket System");
        setSize(950, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(createRoleSelectionPanel(), "ROLE_SELECT");
        mainPanel.add(createAdminLoginPanel(), "ADMIN_LOGIN");
        mainPanel.add(createCustomerAuthPanel(), "CUST_AUTH");

        add(mainPanel);
        cardLayout.show(mainPanel, "ROLE_SELECT");
    }

    private JPanel createRoleSelectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JLabel title = new JLabel("Welcome to HelpDesk Pro");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JButton btnCustomer = new JButton("Continue as Customer");
        btnCustomer.setPreferredSize(new Dimension(220, 45));
        btnCustomer.addActionListener(e -> {
            manager.loadUsers(); 
            cardLayout.show(mainPanel, "CUST_AUTH");
        });

        JButton btnAdmin = new JButton("Continue as Admin");
        btnAdmin.setPreferredSize(new Dimension(220, 45));
        btnAdmin.addActionListener(e -> cardLayout.show(mainPanel, "ADMIN_LOGIN"));

        gbc.gridx = 0; gbc.gridy = 0; panel.add(title, gbc);
        gbc.gridy = 1; panel.add(btnCustomer, gbc);
        gbc.gridy = 2; panel.add(btnAdmin, gbc);
        return panel;
    }

    private JPanel createAdminLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JTextField userField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        JButton loginBtn = new JButton("Login as Admin");
        JButton backBtn = new JButton("Back");

        loginBtn.addActionListener(e -> {
            String u = userField.getText();
            String p = new String(passField.getPassword());
            if (u.equals(manager.getAdmin().getUsername()) && p.equals(manager.getAdmin().getPassword())) {
                mainPanel.add(createAdminDashboard(), "ADMIN_DASH");
                cardLayout.show(mainPanel, "ADMIN_DASH");
                userField.setText(""); passField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin Credentials");
            }
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "ROLE_SELECT"));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(new JLabel("Admin Login Portal"), gbc);
        gbc.gridwidth = 1;
        gbc.gridy = 1; panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; panel.add(userField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(passField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; panel.add(backBtn, gbc);
        gbc.gridx = 1; panel.add(loginBtn, gbc);

        return panel;
    }

    private JPanel createCustomerAuthPanel() {
        JTabbedPane tabs = new JTabbedPane();

        JPanel loginPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JTextField lUser = new JTextField(15);
        JPasswordField lPass = new JPasswordField(15);
        JButton lBtn = new JButton("Login");
        JButton backBtn = new JButton("Back");

        lBtn.addActionListener(e -> {
            manager.loadUsers(); 
            String u = lUser.getText().trim();
            String p = new String(lPass.getPassword()).trim();
            for (Customer c : manager.getCustomers()) {
                if (c.getUsername().equals(u) && c.getPassword().equals(p)) {
                    if (!c.isApproved()) {
                        JOptionPane.showMessageDialog(this, "Your account is still pending Admin approval.");
                        return;
                    }
                    currentCustomer = c;
                    mainPanel.add(createCustomerDashboard(), "CUST_DASH");
                    cardLayout.show(mainPanel, "CUST_DASH");
                    lUser.setText(""); lPass.setText("");
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Invalid username or password!");
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "ROLE_SELECT"));

        gbc.gridx = 0; gbc.gridy = 0; loginPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; loginPanel.add(lUser, gbc);
        gbc.gridx = 0; gbc.gridy = 1; loginPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; loginPanel.add(lPass, gbc);
        gbc.gridx = 0; gbc.gridy = 2; loginPanel.add(backBtn, gbc);
        gbc.gridx = 1; loginPanel.add(lBtn, gbc);

        JPanel regPanel = new JPanel(new GridBagLayout());
        JTextField rName = new JTextField(15);
        JTextField rUser = new JTextField(15);
        JPasswordField rPass = new JPasswordField(15);
        JButton rBtn = new JButton("Request Account");

        rBtn.addActionListener(e -> {
            String name = rName.getText().trim();
            String user = rUser.getText().trim();
            String pass = new String(rPass.getPassword()).trim();
            if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }
            manager.loadUsers();
            manager.addCustomer(new Customer(user, pass, name, false));
            JOptionPane.showMessageDialog(this, "Account requested! Wait for Admin approval before logging in.");
            rName.setText(""); rUser.setText(""); rPass.setText("");
        });

        gbc.gridx = 0; gbc.gridy = 0; regPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; regPanel.add(rName, gbc);
        gbc.gridx = 0; gbc.gridy = 1; regPanel.add(new JLabel("Choose Username:"), gbc);
        gbc.gridx = 1; regPanel.add(rUser, gbc);
        gbc.gridx = 0; gbc.gridy = 2; regPanel.add(new JLabel("Choose Password:"), gbc);
        gbc.gridx = 1; regPanel.add(rPass, gbc);
        gbc.gridx = 1; gbc.gridy = 3; regPanel.add(rBtn, gbc);

        tabs.addTab("Customer Login", loginPanel);
        tabs.addTab("Create New Account", regPanel);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(tabs, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createCustomerDashboard() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        header.add(new JLabel("Logged in as: " + currentCustomer.getName()), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "ROLE_SELECT"));
        header.add(logoutBtn, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        JPanel reportPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        String[] categories = {"Network/Wi-Fi", "Software/OS", "Hardware", "Account/Login"};
        JComboBox<String> catBox = new JComboBox<>(categories);
        JTextArea descArea = new JTextArea(4, 25);
        JButton submitBtn = new JButton("Submit Support Ticket");

        String[] cols = {"Ticket ID", "Category", "Description", "Technician", "Status", "Resolution Target/Time", "Delay Reason", "Rating", "Feedback"};
        DefaultTableModel tableModel = new DefaultTableModel(cols, 0);
        JTable ticketTable = new JTable(tableModel);

        Runnable refreshMyTickets = () -> {
            manager.loadTickets(); 
            tableModel.setRowCount(0);
            for (Ticket t : manager.getTickets()) {
                if (t.getCustomerUsername().equals(currentCustomer.getUsername())) {
                    tableModel.addRow(new Object[]{
                            t.getTicketId(), t.getCategory(), t.getDescription(),
                            t.getAssignedTech(), t.getStatus(), t.getResolutionTime(),
                            t.getDelayReason(), t.getRating() > 0 ? t.getRating() + " / 5 Stars" : "Unrated",
                            t.getFeedback()
                    });
                }
            }
        };
        refreshMyTickets.run();

        submitBtn.addActionListener(e -> {
            String desc = descArea.getText().trim();
            if (desc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please describe your problem.");
                return;
            }
            String id = manager.generateTicketId();
            String now = LocalDateTime.now().format(HelpDeskManager.FORMATTER);
            Ticket newTicket = new Ticket(id, currentCustomer.getUsername(), (String) catBox.getSelectedItem(),
                    desc, "Unassigned", "Open", now, "Pending", "", 0, "");
            manager.addTicket(newTicket);
            descArea.setText("");
            refreshMyTickets.run();
            JOptionPane.showMessageDialog(this, "Ticket Submitted! Your Ticket ID is: " + id);
        });

        gbc.gridx = 0; gbc.gridy = 0; reportPanel.add(new JLabel("Problem Category:"), gbc);
        gbc.gridx = 1; reportPanel.add(catBox, gbc);
        gbc.gridx = 0; gbc.gridy = 1; reportPanel.add(new JLabel("Describe Issue:"), gbc);
        gbc.gridx = 1; reportPanel.add(new JScrollPane(descArea), gbc);
        gbc.gridx = 1; gbc.gridy = 2; reportPanel.add(submitBtn, gbc);

        JPanel custActionPanel = new JPanel(new FlowLayout());
        JButton rateBtn = new JButton("Rate & Provide Feedback");
        JButton custRefreshBtn = new JButton("Refresh Table");

        custRefreshBtn.addActionListener(e -> refreshMyTickets.run());

        rateBtn.addActionListener(e -> {
            int row = ticketTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a resolved ticket from your table first.");
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            manager.loadTickets();
            Ticket targetTicket = null;
            for (Ticket t : manager.getTickets()) {
                if (t.getTicketId().equals(id)) {
                    targetTicket = t;
                    break;
                }
            }

            if (targetTicket == null || !targetTicket.getStatus().equals("Resolved")) {
                JOptionPane.showMessageDialog(this, "You can only rate tickets that have been marked as 'Resolved'.");
                return;
            }

            JPanel rPanel = new JPanel(new GridLayout(3, 2, 8, 8));
            JComboBox<Integer> starBox = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
            if (targetTicket.getRating() > 0) starBox.setSelectedItem(targetTicket.getRating());
            JTextArea fbArea = new JTextArea(3, 20);
            if (targetTicket.getFeedback() != null) fbArea.setText(targetTicket.getFeedback());

            rPanel.add(new JLabel("Select Rating:"));
            rPanel.add(starBox);
            rPanel.add(new JLabel("Suggestion / Complaint:"));
            rPanel.add(new JScrollPane(fbArea));

            int result = JOptionPane.showConfirmDialog(this, rPanel, "Customer Review", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION && targetTicket != null) {
                targetTicket.setRating((Integer) starBox.getSelectedItem());
                targetTicket.setFeedback(fbArea.getText().trim());
                manager.saveTickets();
                refreshMyTickets.run();
                JOptionPane.showMessageDialog(this, "Thank you for your feedback and rating!");
            }
        });

        custActionPanel.add(rateBtn);
        custActionPanel.add(custRefreshBtn);

        JPanel myTicketsPanel = new JPanel(new BorderLayout());
        myTicketsPanel.add(new JScrollPane(ticketTable), BorderLayout.CENTER);
        myTicketsPanel.add(custActionPanel, BorderLayout.SOUTH);

        tabs.addTab("Report New Problem", reportPanel);
        tabs.addTab("My Logged Requests & Status", myTicketsPanel);

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAdminDashboard() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel statsLabel = new JLabel("Most Common Problem: " + manager.getMostCommonProblem());
        statsLabel.setFont(new Font("Arial", Font.BOLD, 13));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "ROLE_SELECT"));

        topBar.add(statsLabel, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        JPanel ticketPanel = new JPanel(new BorderLayout());
        String[] tCols = {"Ticket ID", "Customer", "Category", "Issue", "Assigned Tech", "Status", "Resolution Target/Time", "Delay Reason", "Rating", "Feedback"};
        DefaultTableModel tModel = new DefaultTableModel(tCols, 0);
        JTable tTable = new JTable(tModel);

        Runnable refreshTickets = () -> {
            manager.loadTickets(); 
            tModel.setRowCount(0);
            for (Ticket t : manager.getTickets()) {
                tModel.addRow(new Object[]{
                        t.getTicketId(), t.getCustomerUsername(), t.getCategory(), t.getDescription(),
                        t.getAssignedTech(), t.getStatus(), t.getResolutionTime(),
                        t.getDelayReason(), t.getRating() > 0 ? t.getRating() + " / 5" : "-",
                        t.getFeedback()
                });
            }
            statsLabel.setText("Most Common Problem: " + manager.getMostCommonProblem());
        };
        refreshTickets.run();

        JPanel actionPanel = new JPanel(new FlowLayout());
        JComboBox<Technician> techBox = new JComboBox<>(manager.getTechnicians().toArray(new Technician[0]));
        JButton assignBtn = new JButton("Assign Tech");
        JButton scheduleBtn = new JButton("Schedule Target");
        JButton delayBtn = new JButton("Delay Ticket");
        JButton resolveBtn = new JButton("Mark Resolved");
        JButton adminRefreshBtn = new JButton("Refresh Table");

        adminRefreshBtn.addActionListener(e -> refreshTickets.run());

        assignBtn.addActionListener(e -> {
            int row = tTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a ticket from the table first.");
                return;
            }
            String id = (String) tModel.getValueAt(row, 0);
            Technician selectedTech = (Technician) techBox.getSelectedItem();
            manager.loadTickets();
            for (Ticket t : manager.getTickets()) {
                if (t.getTicketId().equals(id)) {
                    t.setAssignedTech(selectedTech.getName());
                    t.setStatus("In Progress");
                    break;
                }
            }
            manager.saveTickets();
            refreshTickets.run();
        });

        scheduleBtn.addActionListener(e -> {
            int row = tTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a ticket from the table first.");
                return;
            }
            String id = (String) tModel.getValueAt(row, 0);
            
            String defaultTime = LocalDateTime.now().plusDays(1).format(HelpDeskManager.FORMATTER);
            String inputTime = JOptionPane.showInputDialog(this, "Enter future resolution target date and time (yyyy-MM-dd HH:mm):", defaultTime);
            
            if (inputTime != null && !inputTime.trim().isEmpty()) {
                manager.loadTickets();
                for (Ticket t : manager.getTickets()) {
                    if (t.getTicketId().equals(id)) {
                        t.setResolutionTime("Target: " + inputTime.trim());
                        t.setStatus("Scheduled");
                        break;
                    }
                }
                manager.saveTickets();
                refreshTickets.run();
                JOptionPane.showMessageDialog(this, "Future resolution schedule set successfully!");
            }
        });

        delayBtn.addActionListener(e -> {
            int row = tTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a ticket from the table first.");
                return;
            }
            String id = (String) tModel.getValueAt(row, 0);
            String reason = JOptionPane.showInputDialog(this, "Enter the reason for delaying this ticket:");
            
            if (reason != null && !reason.trim().isEmpty()) {
                manager.loadTickets();
                for (Ticket t : manager.getTickets()) {
                    if (t.getTicketId().equals(id)) {
                        t.setStatus("Delayed");
                        t.setDelayReason(reason.trim());
                        break;
                    }
                }
                manager.saveTickets();
                refreshTickets.run();
                JOptionPane.showMessageDialog(this, "Ticket marked as Delayed.");
            }
        });

        resolveBtn.addActionListener(e -> {
            int row = tTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a ticket from the table first.");
                return;
            }
            String id = (String) tModel.getValueAt(row, 0);

            manager.loadTickets();
            for (Ticket t : manager.getTickets()) {
                if (t.getTicketId().equals(id)) {
                    t.setStatus("Resolved");
                    LocalDateTime start = LocalDateTime.parse(t.getCreatedTime(), HelpDeskManager.FORMATTER);
                    long mins = Duration.between(start, LocalDateTime.now()).toMinutes();
                    t.setResolutionTime("Resolved in " + mins + " mins");
                    break;
                }
            }
            manager.saveTickets();
            refreshTickets.run();
            JOptionPane.showMessageDialog(this, "Issue marked as Solved/Resolved!");
        });

        actionPanel.add(new JLabel("Tech:"));
        actionPanel.add(techBox);
        actionPanel.add(assignBtn);
        actionPanel.add(scheduleBtn);
        actionPanel.add(delayBtn);
        actionPanel.add(resolveBtn);
        actionPanel.add(adminRefreshBtn);

        ticketPanel.add(new JScrollPane(tTable), BorderLayout.CENTER);
        ticketPanel.add(actionPanel, BorderLayout.SOUTH);

        JPanel approvalPanel = new JPanel(new BorderLayout());
        String[] uCols = {"Username", "Full Name", "Approved Status"};
        DefaultTableModel uModel = new DefaultTableModel(uCols, 0);
        JTable uTable = new JTable(uModel);

        Runnable refreshUsers = () -> {
            manager.loadUsers();
            uModel.setRowCount(0);
            for (Customer c : manager.getCustomers()) {
                uModel.addRow(new Object[]{c.getUsername(), c.getName(), c.isApproved() ? "Approved" : "Pending"});
            }
        };
        refreshUsers.run();

        JButton approveBtn = new JButton("Approve Selected Account");
        approveBtn.addActionListener(e -> {
            int row = uTable.getSelectedRow();
            if (row == -1) return;
            String username = (String) uModel.getValueAt(row, 0);
            manager.loadUsers();
            for (Customer c : manager.getCustomers()) {
                if (c.getUsername().equals(username)) {
                    c.setApproved(true);
                    break;
                }
            }
            manager.saveUsers();
            refreshUsers.run();
            JOptionPane.showMessageDialog(this, "User Approved Successfully!");
        });

        approvalPanel.add(new JScrollPane(uTable), BorderLayout.CENTER);
        approvalPanel.add(approveBtn, BorderLayout.SOUTH);

        tabs.addTab("Manage Support Tickets", ticketPanel);
        tabs.addTab("Customer Account Approvals", approvalPanel);

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HelpDeskPro().setVisible(true));
    }
}
