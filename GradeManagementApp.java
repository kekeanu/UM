import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * GradeManagementApp.java
 * Main GUI application for the Student Grade Management System.
 * Demonstrates POLYMORPHISM (ActionListener implementations) and GUI design.
 */
public class GradeManagementApp extends JFrame {

    // ── Repository ──────────────────────────────────────────────────────────
    private final GradeRepository repo = new FileGradeRepository();

    // ── Colour palette ──────────────────────────────────────────────────────
    private static final Color CLR_BG        = new Color(245, 247, 250);
    private static final Color CLR_HEADER    = new Color(37,  99, 235);
    private static final Color CLR_BTN_ADD   = new Color(34, 197,  94);
    private static final Color CLR_BTN_UPD   = new Color(234, 179,   8);
    private static final Color CLR_BTN_DEL   = new Color(239,  68,  68);
    private static final Color CLR_BTN_CLR   = new Color(107, 114, 128);
    private static final Color CLR_TABLE_HDR = new Color(219, 234, 254);
    private static final Color CLR_ROW_ALT   = new Color(238, 242, 255);

    // ── Input fields ────────────────────────────────────────────────────────
    private JTextField tfId, tfName, tfSubject, tfGrade;

    // ── Table ───────────────────────────────────────────────────────────────
    private JTable table;
    private DefaultTableModel tableModel;

    // ── Status bar ──────────────────────────────────────────────────────────
    private JLabel lblStatus;

    // ════════════════════════════════════════════════════════════════════════
    public GradeManagementApp() {
        super("Student Grade Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 640);
        setMinimumSize(new Dimension(780, 540));
        setLocationRelativeTo(null);
        setBackground(CLR_BG);

        buildUI();
        refreshTable();
        setVisible(true);
    }

    // ════════════════════════════════════════════════════════════════════════
    // UI CONSTRUCTION
    // ════════════════════════════════════════════════════════════════════════
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(CLR_BG);

        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildCenter(),  BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ── Header ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CLR_HEADER);
        p.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Student Grade Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Track • Manage • Analyse");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(186, 210, 255));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(title);
        text.add(sub);
        p.add(text, BorderLayout.WEST);
        return p;
    }

    // ── Centre split pane ─────────────────────────────────────────────────
    private JSplitPane buildCenter() {
        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildFormPanel(), buildTablePanel());
        sp.setDividerLocation(310);
        sp.setDividerSize(6);
        sp.setBorder(null);
        sp.setBackground(CLR_BG);
        return sp;
    }

    // ── Form panel (left) ────────────────────────────────────────────────
    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(CLR_BG);
        outer.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 8));

        // Card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(209, 213, 219), 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel cardTitle = new JLabel("Student Record");
        cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cardTitle.setForeground(CLR_HEADER);
        cardTitle.setAlignmentX(LEFT_ALIGNMENT);
        card.add(cardTitle);
        card.add(Box.createVerticalStrut(18));

        // Fields
        tfId      = addField(card, "Student ID",   "e.g. 2024-0001");
        tfName    = addField(card, "Full Name",     "e.g. Juan dela Cruz");
        tfSubject = addField(card, "Subject",       "e.g. Mathematics");
        tfGrade   = addField(card, "Grade (0–100)", "e.g. 88.5");

        card.add(Box.createVerticalStrut(20));

        // Buttons
        JButton btnAdd = makeButton("➕  Add",    CLR_BTN_ADD);
        JButton btnUpd = makeButton("✏️  Update", CLR_BTN_UPD);
        JButton btnDel = makeButton("🗑  Delete",  CLR_BTN_DEL);
        JButton btnClr = makeButton("✖  Clear",   CLR_BTN_CLR);

        for (JButton b : new JButton[]{btnAdd, btnUpd, btnDel, btnClr}) {
            b.setAlignmentX(LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            card.add(b);
            card.add(Box.createVerticalStrut(8));
        }

        // Listeners
        btnAdd.addActionListener(e -> onAdd());
        btnUpd.addActionListener(e -> onUpdate());
        btnDel.addActionListener(e -> onDelete());
        btnClr.addActionListener(e -> clearForm());

        outer.add(card, BorderLayout.NORTH);
        return outer;
    }

    private JTextField addField(JPanel parent, String label, String hint) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(75, 85, 99));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));

        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(209, 213, 219), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tf.setAlignmentX(LEFT_ALIGNMENT);
        tf.putClientProperty("hint", hint);

        // Placeholder hint colour
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(CLR_HEADER, 2, true),
                        BorderFactory.createEmptyBorder(5, 9, 5, 9)));
            }
            public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(209, 213, 219), 1, true),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            }
        });

        parent.add(tf);
        parent.add(Box.createVerticalStrut(12));
        return tf;
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(bg.darker());
            }
            public void mouseExited(MouseEvent e) {
                b.setBackground(bg);
            }
        });
        return b;
    }

    // ── Table panel (right) ──────────────────────────────────────────────
    private JPanel buildTablePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(CLR_BG);
        p.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 16));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        JLabel lbl = new JLabel("All Student Records");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(new Color(31, 41, 55));
        JButton btnRefresh = makeButton("⟳ Refresh", CLR_HEADER);
        btnRefresh.setPreferredSize(new Dimension(110, 30));
        btnRefresh.addActionListener(e -> refreshTable());
        toolbar.add(lbl);
        toolbar.add(Box.createHorizontalStrut(12));
        toolbar.add(btnRefresh);
        p.add(toolbar, BorderLayout.NORTH);

        // Table model
        String[] cols = {"Student ID", "Full Name", "Subject", "Grade", "Letter"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.setGridColor(new Color(229, 231, 235));
        table.setSelectionBackground(new Color(191, 219, 254));
        table.setSelectionForeground(Color.BLACK);
        table.setShowVerticalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);

        // Header style
        JTableHeader header = table.getTableHeader();
        header.setBackground(CLR_TABLE_HDR);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setForeground(CLR_HEADER);
        header.setReorderingAllowed(false);

        // Alternating row renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : CLR_ROW_ALT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        // Row click → populate form
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) populateForm(row);
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(new Color(209, 213, 219), 1, true));
        p.add(sp, BorderLayout.CENTER);

        // Summary label
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblStatus.setForeground(new Color(107, 114, 128));
        p.add(lblStatus, BorderLayout.SOUTH);

        return p;
    }

    // ── Status bar ───────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        p.setBackground(new Color(243, 244, 246));
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                new Color(209, 213, 219)));
        JLabel lbl = new JLabel("Data is saved to grades.txt in the working directory.");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(new Color(107, 114, 128));
        p.add(lbl);
        return p;
    }

    // ════════════════════════════════════════════════════════════════════════
    // ACTIONS
    // ════════════════════════════════════════════════════════════════════════
    private void onAdd() {
        try {
            Student s = readForm();
            repo.addStudent(s);
            refreshTable();
            clearForm();
            showSuccess("Record added successfully for " + s.getName() + ".");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onUpdate() {
        String id = tfId.getText().trim();
        if (id.isEmpty()) { showError("Please enter the Student ID to update."); return; }
        try {
            Student s = readForm();
            repo.updateStudent(id, s);
            refreshTable();
            clearForm();
            showSuccess("Record updated successfully.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onDelete() {
        String id = tfId.getText().trim();
        if (id.isEmpty()) { showError("Please enter or select a Student ID to delete."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete Student ID: " + id + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            repo.deleteStudent(id);
            refreshTable();
            clearForm();
            showSuccess("Record deleted successfully.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // HELPERS
    // ════════════════════════════════════════════════════════════════════════

    /** Reads and validates the form, returns a Student. */
    private Student readForm() throws Exception {
        String id      = tfId.getText().trim();
        String name    = tfName.getText().trim();
        String subject = tfSubject.getText().trim();
        String gradeStr = tfGrade.getText().trim();

        if (id.isEmpty())      throw new Exception("Student ID cannot be empty.");
        if (name.isEmpty())    throw new Exception("Student Name cannot be empty.");
        if (subject.isEmpty()) throw new Exception("Subject cannot be empty.");
        if (gradeStr.isEmpty()) throw new Exception("Grade cannot be empty.");

        // Validate grade is numeric and in range
        double grade;
        try {
            grade = Double.parseDouble(gradeStr);
        } catch (NumberFormatException e) {
            throw new Exception("Grade must be a numeric value (e.g. 88.5).");
        }
        if (grade < 0 || grade > 100) {
            throw new Exception("Grade must be between 0 and 100.");
        }

        // Validate no commas (CSV safety)
        if (id.contains(",") || name.contains(",") || subject.contains(",")) {
            throw new Exception("Fields must not contain commas.");
        }

        return new Student(id, name, subject, grade);
    }

    /** Refreshes the JTable from the file. */
    private void refreshTable() {
        try {
            List<Student> students = repo.getAllStudents();
            tableModel.setRowCount(0);
            for (Student s : students) {
                tableModel.addRow(new Object[]{
                    s.getStudentId(), s.getName(), s.getSubject(),
                    String.format("%.2f", s.getGrade()), s.getLetterGrade()
                });
            }
            lblStatus.setText("  Total records: " + students.size());
        } catch (Exception e) {
            showError("Could not load records: " + e.getMessage());
        }
    }

    /** Populates the form from a selected table row. */
    private void populateForm(int row) {
        tfId.setText((String) tableModel.getValueAt(row, 0));
        tfName.setText((String) tableModel.getValueAt(row, 1));
        tfSubject.setText((String) tableModel.getValueAt(row, 2));
        tfGrade.setText(((String) tableModel.getValueAt(row, 3)));
    }

    private void clearForm() {
        tfId.setText("");
        tfName.setText("");
        tfSubject.setText("");
        tfGrade.setText("");
        table.clearSelection();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // ════════════════════════════════════════════════════════════════════════
    // ENTRY POINT
    // ════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Use system look-and-feel for native widgets, then override our colours
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(GradeManagementApp::new);
    }
}
