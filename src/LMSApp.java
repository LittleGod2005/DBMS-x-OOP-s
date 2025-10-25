import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class LMSApp extends JFrame {
    private Connection conn;
    private JTable bookTable;
    private DefaultTableModel bookModel;
    private JComboBox<String> genreFilter;
    private JTextField searchField;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LMSApp().showLoginScreen());
    }

    // ---------- LOGIN SCREEN ----------
    private void showLoginScreen() {
        JFrame loginFrame = new JFrame("LMS Login");
        loginFrame.setSize(420, 300);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setLayout(new BorderLayout());

        JLabel title = new JLabel("Learning Management System", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        loginFrame.add(title, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");

        panel.add(new JLabel("Username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);
        panel.add(new JLabel(""));
        panel.add(loginBtn);

        loginFrame.add(panel, BorderLayout.CENTER);
        loginFrame.setVisible(true);

        loginBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            try {
                conn = LMSConnection.getConnection();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(loginFrame, "DB Connection failed: " + ex.getMessage());
                return;
            }

            if (checkLogin(username, password)) {
                loginFrame.dispose();
                showDashboard(username);
            } else {
                JOptionPane.showMessageDialog(loginFrame, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // ---------- CHECK LOGIN ----------
    private boolean checkLogin(String username, String password) {
        boolean valid = false;
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM Login WHERE login_id=? AND password=?")) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                valid = rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return valid;
    }

    // ---------- DASHBOARD ----------
    private void showDashboard(String username) {
        setTitle("LMS Dashboard - Welcome " + username);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Top heading + controls
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel heading = new JLabel("📚 Learning Management System", JLabel.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        topPanel.add(heading, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        searchField = new JTextField(16);
        JButton searchBtn = new JButton("Search");
        genreFilter = new JComboBox<>(new String[] {"All","Science Fiction","Adventure","Drama","Dystopian","Romance","Fantasy","Philosophical","Horror","Programming"});
        JButton refreshBtn = new JButton("Refresh");
        JButton logoutBtn = new JButton("Logout");

        controls.add(new JLabel("Search:")); controls.add(searchField); controls.add(searchBtn);
        controls.add(new JLabel("Genre:")); controls.add(genreFilter); controls.add(refreshBtn);
        controls.add(logoutBtn);
        topPanel.add(controls, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Table
        bookModel = new DefaultTableModel(new String[] {"Barcode","Title","Author","Genre","Place","Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(bookModel);
        bookTable.setRowHeight(26);
        bookTable.setAutoCreateRowSorter(true);
        add(new JScrollPane(bookTable), BorderLayout.CENTER);

        // Bottom buttons
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addBtn = new JButton("Add Book");
        JButton editBtn = new JButton("Edit Selected");
        JButton delBtn = new JButton("Delete Selected");
        bottom.add(addBtn); bottom.add(editBtn); bottom.add(delBtn);
        add(bottom, BorderLayout.SOUTH);

        // Actions
        refreshBtn.addActionListener(e -> loadBooks());
        genreFilter.addActionListener(e -> filterBooks());
        searchBtn.addActionListener(e -> searchBooks());
        logoutBtn.addActionListener(e -> { try { conn.close(); } catch(Exception ex){}; dispose(); new LMSApp().showLoginScreen(); });

        addBtn.addActionListener(e -> addBookDialog());
        editBtn.addActionListener(e -> editBookDialog());
        delBtn.addActionListener(e -> deleteBook());

        loadBooks();
        setVisible(true);
    }

    // ---------- LOAD BOOKS ----------
    private void loadBooks() {
        try {
            bookModel.setRowCount(0);
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM Book ORDER BY title");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookModel.addRow(new Object[] {
                        rs.getString("book_barcode_no"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("genre"),
                        rs.getString("place"),
                        rs.getString("status")
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Load failed: " + e.getMessage());
        }
    }

    // ---------- FILTER ----------
    private void filterBooks() {
        String genre = genreFilter.getSelectedItem().toString();
        try {
            bookModel.setRowCount(0);
            PreparedStatement ps;
            if ("All".equals(genre)) {
                ps = conn.prepareStatement("SELECT * FROM Book ORDER BY title");
            } else {
                ps = conn.prepareStatement("SELECT * FROM Book WHERE genre = ? ORDER BY title");
                ps.setString(1, genre);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookModel.addRow(new Object[] {
                        rs.getString("book_barcode_no"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("genre"),
                        rs.getString("place"),
                        rs.getString("status")
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Filter failed: " + e.getMessage());
        }
    }

    // ---------- SEARCH ----------
    private void searchBooks() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) { loadBooks(); return; }
        try {
            bookModel.setRowCount(0);
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM Book WHERE LOWER(title) LIKE ? OR LOWER(author) LIKE ? ORDER BY title");
            String pattern = "%" + keyword.toLowerCase() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookModel.addRow(new Object[] {
                        rs.getString("book_barcode_no"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("genre"),
                        rs.getString("place"),
                        rs.getString("status")
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Search failed: " + e.getMessage());
        }
    }

    // ---------- ADD BOOK ----------
    private void addBookDialog() {
        JTextField barcode = new JTextField();
        JTextField title = new JTextField();
        JTextField author = new JTextField();
        JTextField genre = new JTextField();
        JTextField place = new JTextField();
        JComboBox<String> status = new JComboBox<>(new String[] {"Available","Issued"});

        JPanel panel = new JPanel(new GridLayout(6,2,8,8));
        panel.add(new JLabel("Barcode:")); panel.add(barcode);
        panel.add(new JLabel("Title:")); panel.add(title);
        panel.add(new JLabel("Author:")); panel.add(author);
        panel.add(new JLabel("Genre:")); panel.add(genre);
        panel.add(new JLabel("Place:")); panel.add(place);
        panel.add(new JLabel("Status:")); panel.add(status);

        int res = JOptionPane.showConfirmDialog(this, panel, "Add New Book", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement("INSERT INTO Book (book_barcode_no,title,author,genre,place,status) VALUES (?,?,?,?,?,?)");
                ps.setString(1, barcode.getText().trim());
                ps.setString(2, title.getText().trim());
                ps.setString(3, author.getText().trim());
                ps.setString(4, genre.getText().trim());
                ps.setString(5, place.getText().trim());
                ps.setString(6, status.getSelectedItem().toString());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Book added!");
                // log record (optional)
                try (PreparedStatement rec = conn.prepareStatement("INSERT INTO Book_Record (total_books_available, add_record, admin_id) VALUES ((SELECT COUNT(*) FROM Book), ?, ?)")) {
                    rec.setString(1, "Added book " + barcode.getText().trim());
                    rec.setString(2, "Devashish_2006");
                    rec.executeUpdate();
                } catch (Exception ex) { /* ignore record errors */ }
                loadBooks();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Add failed: " + ex.getMessage());
            }
        }
    }

    // ---------- EDIT BOOK ----------
    private void editBookDialog() {
        int r = bookTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }
        int modelRow = bookTable.convertRowIndexToModel(r);
        String barcode = (String) bookModel.getValueAt(modelRow, 0);

        JTextField title = new JTextField((String) bookModel.getValueAt(modelRow, 1));
        JTextField author = new JTextField((String) bookModel.getValueAt(modelRow, 2));
        JTextField genre = new JTextField((String) bookModel.getValueAt(modelRow, 3));
        JTextField place = new JTextField((String) bookModel.getValueAt(modelRow, 4));
        JComboBox<String> status = new JComboBox<>(new String[] {"Available","Issued"});
        status.setSelectedItem(bookModel.getValueAt(modelRow, 5));

        JPanel panel = new JPanel(new GridLayout(5,2,8,8));
        panel.add(new JLabel("Title:")); panel.add(title);
        panel.add(new JLabel("Author:")); panel.add(author);
        panel.add(new JLabel("Genre:")); panel.add(genre);
        panel.add(new JLabel("Place:")); panel.add(place);
        panel.add(new JLabel("Status:")); panel.add(status);

        int res = JOptionPane.showConfirmDialog(this, panel, "Edit Book", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement("UPDATE Book SET title=?, author=?, genre=?, place=?, status=? WHERE book_barcode_no=?");
                ps.setString(1, title.getText().trim());
                ps.setString(2, author.getText().trim());
                ps.setString(3, genre.getText().trim());
                ps.setString(4, place.getText().trim());
                ps.setString(5, status.getSelectedItem().toString());
                ps.setString(6, barcode);
                int upd = ps.executeUpdate();
                if (upd > 0) {
                    JOptionPane.showMessageDialog(this, "Book updated!");
                    try (PreparedStatement rec = conn.prepareStatement("INSERT INTO Book_Record (total_books_available, updated_record, admin_id) VALUES ((SELECT COUNT(*) FROM Book), ?, ?)")) {
                        rec.setString(1, "Updated book " + barcode);
                        rec.setString(2, "Devashish_2006");
                        rec.executeUpdate();
                    } catch (Exception ex) {}
                } else {
                    JOptionPane.showMessageDialog(this, "No rows updated.");
                }
                loadBooks();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage());
            }
        }
    }

    // ---------- DELETE BOOK ----------
    private void deleteBook() {
        int r = bookTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }
        int modelRow = bookTable.convertRowIndexToModel(r);
        String barcode = (String) bookModel.getValueAt(modelRow, 0);

        int conf = JOptionPane.showConfirmDialog(this, "Delete book " + barcode + " ?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM Book WHERE book_barcode_no=?");
                ps.setString(1, barcode);
                int del = ps.executeUpdate();
                if (del > 0) {
                    JOptionPane.showMessageDialog(this, "Deleted.");
                    try (PreparedStatement rec = conn.prepareStatement("INSERT INTO Book_Record (total_books_available, deleted_record, admin_id) VALUES ((SELECT COUNT(*) FROM Book), ?, ?)")) {
                        rec.setString(1, "Deleted book " + barcode);
                        rec.setString(2, "Devashish_2006");
                        rec.executeUpdate();
                    } catch (Exception ex) {}
                } else {
                    JOptionPane.showMessageDialog(this, "No rows deleted.");
                }
                loadBooks();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage());
            }
        }
    }
}
