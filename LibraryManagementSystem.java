import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * A single-file Library Management System
 * Developed using Java Swing + MySQL (JDBC)
 */
public class LibraryManagementSystem extends JFrame {

    private JTextField titleField, authorField, publisherField, yearField;
    private JTable table;
    private DefaultTableModel model;
    private Connection conn;

    public LibraryManagementSystem() {
        setTitle("📚 Library Management System");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Connect to database
        connectDatabase();

        // Create Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Enter Book Details"));

        inputPanel.add(new JLabel("Title:"));
        titleField = new JTextField();
        inputPanel.add(titleField);

        inputPanel.add(new JLabel("Author:"));
        authorField = new JTextField();
        inputPanel.add(authorField);

        inputPanel.add(new JLabel("Publisher:"));
        publisherField = new JTextField();
        inputPanel.add(publisherField);

        inputPanel.add(new JLabel("Year:"));
        yearField = new JTextField();
        inputPanel.add(yearField);

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        inputPanel.add(addBtn);
        inputPanel.add(updateBtn);
        inputPanel.add(deleteBtn);
        inputPanel.add(refreshBtn);

        add(inputPanel, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Title", "Author", "Publisher", "Year"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Button Listeners
        addBtn.addActionListener(e -> addBook());
        updateBtn.addActionListener(e -> updateBook());
        deleteBtn.addActionListener(e -> deleteBook());
        refreshBtn.addActionListener(e -> loadBooks());

        // Load table data
        loadBooks();
    }

    // ---------------- Database Connection ----------------
    private void connectDatabase() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost/librarydb", "root", "");
            System.out.println("✅ Connected to MySQL!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Connection Failed:\n" + e.getMessage());
            System.exit(0);
        }
    }

    // ---------------- Load Books ----------------
    private void loadBooks() {
        try {
            model.setRowCount(0);
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM books");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("publisher"),
                        rs.getInt("year")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading books:\n" + e.getMessage());
        }
    }

    // ---------------- Add Book ----------------
    private void addBook() {
        try {
            String sql = "INSERT INTO books (title, author, publisher, year) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, titleField.getText());
            ps.setString(2, authorField.getText());
            ps.setString(3, publisherField.getText());
            ps.setInt(4, Integer.parseInt(yearField.getText()));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Book Added Successfully!");
            clearFields();
            loadBooks();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding book:\n" + e.getMessage());
        }
    }

    // ---------------- Update Book ----------------
    private void updateBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a book to update.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        try {
            String sql = "UPDATE books SET title=?, author=?, publisher=?, year=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, titleField.getText());
            ps.setString(2, authorField.getText());
            ps.setString(3, publisherField.getText());
            ps.setInt(4, Integer.parseInt(yearField.getText()));
            ps.setInt(5, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Book Updated!");
            clearFields();
            loadBooks();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating book:\n" + e.getMessage());
        }
    }

    // ---------------- Delete Book ----------------
    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a book to delete.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "🗑️ Book Deleted!");
            loadBooks();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting book:\n" + e.getMessage());
        }
    }

    // ---------------- Clear Input Fields ----------------
    private void clearFields() {
        titleField.setText("");
        authorField.setText("");
        publisherField.setText("");
        yearField.setText("");
    }

    // ---------------- Main ----------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryManagementSystem().setVisible(true));
    }
}
