import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;

public class App extends JFrame {

    private static final String APP_NAME = "Phones Catalog";
    private static final String AUTHOR = "Станимир Димитров";
    private static final String FACULTY_NUMBER = "24180035";

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;"
            + "databaseName=ZADANIE;"
            + "encrypt=true;"
            + "trustServerCertificate=true;"
            + "user=phones_user;"
            + "password=Phones123!;";

    private JTextField idField = new JTextField();
    private JTextField brandField = new JTextField();
    private JTextField priceField = new JTextField();
    private JTextField qtyField = new JTextField();

    // Table cells are read-only; data is changed through the fields and buttons
    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"Phone ID", "Brand", "Price (EUR)", "Quantity"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable table = new JTable(model);

    public App() {
        setTitle(APP_NAME + " - " + AUTHOR + " - " + FACULTY_NUMBER);
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ---------- Menu bar ----------
        setJMenuBar(createMenuBar());

        // ---------- Input panel with "Phone Information" border ----------
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Phone Information",
                TitledBorder.LEFT,
                TitledBorder.TOP));

        inputPanel.add(new JLabel("Phone ID:"));
        inputPanel.add(idField);

        inputPanel.add(new JLabel("Brand:"));
        inputPanel.add(brandField);

        inputPanel.add(new JLabel("Price (EUR):"));
        inputPanel.add(priceField);

        inputPanel.add(new JLabel("Quantity:"));
        inputPanel.add(qtyField);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 0, 10));
        topPanel.add(inputPanel, BorderLayout.CENTER);

        // ---------- Buttons ----------
        JButton showButton = new JButton("Show All");
        JButton addButton = new JButton("Add Phone");
        JButton updateButton = new JButton("Update Phone");
        JButton deleteButton = new JButton("Delete Phone");
        JButton clearButton = new JButton("Clear Fields");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(showButton);
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // ---------- Table ----------
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        // Clicking a row fills the fields, so it can be updated or deleted
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFieldsFromSelectedRow();
            }
        });

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        showButton.addActionListener(e -> showPhones());
        addButton.addActionListener(e -> addPhone());
        updateButton.addActionListener(e -> updatePhone());
        deleteButton.addActionListener(e -> deletePhone());
        clearButton.addActionListener(e -> clearFields());

        showPhones();
        setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        // Operations
        JMenu operationsMenu = new JMenu("Operations");
        JMenuItem showItem = new JMenuItem("Show All");
        JMenuItem addItem = new JMenuItem("Add Phone");
        JMenuItem updateItem = new JMenuItem("Update Phone");
        JMenuItem deleteItem = new JMenuItem("Delete Phone");
        JMenuItem clearItem = new JMenuItem("Clear Fields");

        showItem.addActionListener(e -> showPhones());
        addItem.addActionListener(e -> addPhone());
        updateItem.addActionListener(e -> updatePhone());
        deleteItem.addActionListener(e -> deletePhone());
        clearItem.addActionListener(e -> clearFields());

        operationsMenu.add(showItem);
        operationsMenu.add(addItem);
        operationsMenu.add(updateItem);
        operationsMenu.add(deleteItem);
        operationsMenu.addSeparator();
        operationsMenu.add(clearItem);

        // Help
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                APP_NAME + "\n"
                        + "Author: " + AUTHOR + "\n"
                        + "Faculty Number: " + FACULTY_NUMBER));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(operationsMenu);
        menuBar.add(helpMenu);

        return menuBar;
    }

    private void showPhones() {
        model.setRowCount(0);

        String sql = "SELECT ID, Brand, Price, Quantity FROM Phones ORDER BY ID";

        try (Connection connection = DriverManager.getConnection(URL);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                model.addRow(new Object[]{
                        resultSet.getInt("ID"),
                        resultSet.getString("Brand"),
                        resultSet.getBigDecimal("Price"),
                        resultSet.getInt("Quantity")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Reads and checks the fields. Returns null if something is wrong.
    private Object[] readFields() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String brand = brandField.getText().trim();
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());

            // Same rules as the table: Price >= 0, Quantity > 0, Brand up to 30 chars
            if (id <= 0 || brand.isEmpty() || brand.length() > 30
                    || price.compareTo(BigDecimal.ZERO) < 0 || qty <= 0) {
                JOptionPane.showMessageDialog(this, "Invalid input!");
                return null;
            }

            return new Object[]{id, brand, price, qty};

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number!");
            return null;
        }
    }

    private void addPhone() {
        Object[] data = readFields();
        if (data == null) {
            return;
        }

        String sql = "INSERT INTO Phones (ID, Brand, Price, Quantity) VALUES (?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, (Integer) data[0]);
            statement.setString(2, (String) data[1]);
            statement.setBigDecimal(3, (BigDecimal) data[2]);
            statement.setInt(4, (Integer) data[3]);

            statement.executeUpdate();

            JOptionPane.showMessageDialog(this, "Phone added!");
            clearFields();
            showPhones();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void updatePhone() {
        Object[] data = readFields();
        if (data == null) {
            return;
        }

        String sql = "UPDATE Phones SET Brand = ?, Price = ?, Quantity = ? WHERE ID = ?";

        try (Connection connection = DriverManager.getConnection(URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, (String) data[1]);
            statement.setBigDecimal(2, (BigDecimal) data[2]);
            statement.setInt(3, (Integer) data[3]);
            statement.setInt(4, (Integer) data[0]);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Phone updated!");
                clearFields();
                showPhones();
            } else {
                JOptionPane.showMessageDialog(this, "Phone not found!");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void deletePhone() {
        try {
            int id = Integer.parseInt(idField.getText().trim());

            String sql = "DELETE FROM Phones WHERE ID = ?";

            try (Connection connection = DriverManager.getConnection(URL);
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, id);

                int rows = statement.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Phone deleted!");
                    clearFields();
                    showPhones();
                } else {
                    JOptionPane.showMessageDialog(this, "Phone not found!");
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid ID!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void fillFieldsFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }

        idField.setText(String.valueOf(model.getValueAt(row, 0)));
        Object brand = model.getValueAt(row, 1);
        brandField.setText(brand == null ? "" : brand.toString());
        priceField.setText(String.valueOf(model.getValueAt(row, 2)));
        qtyField.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    private void clearFields() {
        idField.setText("");
        brandField.setText("");
        priceField.setText("");
        qtyField.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App());
    }
}