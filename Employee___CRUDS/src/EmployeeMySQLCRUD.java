import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.DecimalFormat;

public class EmployeeMySQLCRUD extends JFrame {

    private JTextField txtId, txtName, txtSalary;
    private JButton btnInsert, btnRead, btnUpdate, btnDelete, btnShowAll;
    private JTable table;
    private DefaultTableModel tableModel;
    private Connection conn;

    // MySQL Config - UPDATE THESE!
    private static final String URL = "jdbc:mysql://localhost:3306/employee_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "krithi"; // CHANGE THIS!

    private final DecimalFormat df = new DecimalFormat("#,##0.00");

    public EmployeeMySQLCRUD() {
        setTitle("Employee CRUD - MySQL + Swing");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(245, 245, 245));

        initDatabase();
        initComponents();
        loadAllEmployees();
    }

    private void initDatabase() {
        try {
            conn = DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "<html><b>Connection Failed!</b><br><br>" +
                "Check:<br>" +
                "• MySQL is running<br>" +
                "• Database: <code>employee_db</code> exists<br>" +
                "• Credentials are correct<br><br>" +
                "<i>Error:</i> " + e.getMessage() + "</html>",
                "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }

    private void initComponents() {
        // === Title Panel ===
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(30, 144, 255));
        JLabel titleLabel = new JLabel("Employee Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // === Input Panel ===
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(30, 144, 255), 2),
            " Employee Details ", 0, 0,
            new Font("Segoe UI", Font.BOLD, 14), Color.DARK_GRAY));
        inputPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ID
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblId = new JLabel("ID (Read/Update/Delete):");
        lblId.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputPanel.add(lblId, gbc);

        gbc.gridx = 1; gbc.gridwidth = 2;
        txtId = new JTextField(15);
        txtId.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputPanel.add(txtId, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        JLabel lblName = new JLabel("Name:");
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputPanel.add(lblName, gbc);

        gbc.gridx = 1; gbc.gridwidth = 2;
        txtName = new JTextField(15);
        txtName.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputPanel.add(txtName, gbc);

        // Salary
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        JLabel lblSalary = new JLabel("Salary:");
        lblSalary.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputPanel.add(lblSalary, gbc);

        gbc.gridx = 1; gbc.gridwidth = 2;
        txtSalary = new JTextField(15);
        txtSalary.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputPanel.add(txtSalary, gbc);

        // === Button Panel ===
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(245, 245, 245));

        btnInsert = createButton("Insert", new Color(46, 204, 113), Color.WHITE);
        btnRead = createButton("Read by ID", new Color(52, 152, 219), Color.WHITE);
        btnUpdate = createButton("Update", new Color(241, 196, 15), Color.BLACK);
        btnDelete = createButton("Delete", new Color(231, 76, 60), Color.WHITE);
        btnShowAll = createButton("Show All", new Color(155, 89, 182), Color.WHITE);

        buttonPanel.add(btnInsert);
        buttonPanel.add(btnRead);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnShowAll);

        // === Table Panel ===
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(30, 144, 255), 2),
            " All Employees ", 0, 0,
            new Font("Segoe UI", Font.BOLD, 14), Color.DARK_GRAY));
        tablePanel.setBackground(Color.WHITE);

        String[] columns = {"ID", "Name", "Salary"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(30, 144, 255));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(700, 200));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // === Add Panels to Frame ===
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(245, 245, 245));
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);
        centerPanel.add(tablePanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // === Action Listeners ===
        btnInsert.addActionListener(new InsertListener());
        btnRead.addActionListener(new ReadListener());
        btnUpdate.addActionListener(new UpdateListener());
        btnDelete.addActionListener(new DeleteListener());
        btnShowAll.addActionListener(e -> loadAllEmployees());
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadAllEmployees() {
        tableModel.setRowCount(0);
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM employee ORDER BY id");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    df.format(rs.getDouble("salary"))
                });
            }
        } catch (SQLException e) {
            showError("Load Failed", e);
        }
    }

    class InsertListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name = txtName.getText().trim();
            String salaryStr = txtSalary.getText().trim();

            if (name.isEmpty() || salaryStr.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Name and Salary are required!", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                double salary = Double.parseDouble(salaryStr);
                String sql = "INSERT INTO employee (name, salary) VALUES (?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, name);
                pstmt.setDouble(2, salary);
                pstmt.executeUpdate();

                clearFields();
                loadAllEmployees();
                JOptionPane.showMessageDialog(null, "Employee added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Salary must be a number!", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                showError("Insert Failed", ex);
            }
        }
    }

    class ReadListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String idStr = txtId.getText().trim();
            if (idStr.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Enter Employee ID!", "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int id = Integer.parseInt(idStr);
                String sql = "SELECT * FROM employee WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    txtName.setText(rs.getString("name"));
                    txtSalary.setText(df.format(rs.getDouble("salary")));
                    JOptionPane.showMessageDialog(null, "Employee found!", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(null, "No employee with ID: " + id, "Not Found", JOptionPane.INFORMATION_MESSAGE);
                    clearFields();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "ID must be a number!", "Invalid ID", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                showError("Read Failed", ex);
            }
        }
    }

    class UpdateListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String idStr = txtId.getText().trim();
            String name = txtName.getText().trim();
            String salaryStr = txtSalary.getText().trim();

            if (idStr.isEmpty() || name.isEmpty() || salaryStr.isEmpty()) {
                JOptionPane.showMessageDialog(null, "All fields are required for update!", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int id = Integer.parseInt(idStr);
                double salary = Double.parseDouble(salaryStr);

                String sql = "UPDATE employee SET name = ?, salary = ? WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, name);
                pstmt.setDouble(2, salary);
                pstmt.setInt(3, id);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    clearFields();
                    loadAllEmployees();
                    JOptionPane.showMessageDialog(null, "Employee updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(null, "No employee with ID: " + id, "Not Found", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Invalid ID or Salary!", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                showError("Update Failed", ex);
            }
        }
    }

    class DeleteListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String idStr = txtId.getText().trim();
            if (idStr.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Enter ID to delete!", "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                null,
                "<html><b>Delete Employee ID " + idStr + "?</b><br>This action cannot be undone.</html>",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                int id = Integer.parseInt(idStr);
                String sql = "DELETE FROM employee WHERE id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, id);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    clearFields();
                    loadAllEmployees();
                    JOptionPane.showMessageDialog(null, "Employee deleted!", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(null, "Employee not found!", "Not Found", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Invalid ID!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                showError("Delete Failed", ex);
            }
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtSalary.setText("");
    }

    private void showError(String title, SQLException e) {
        JOptionPane.showMessageDialog(this,
            "<html><b>" + title + "</b><br><br>" + e.getMessage() + "</html>",
            "Database Error", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new EmployeeMySQLCRUD().setVisible(true);
        });
    }
}