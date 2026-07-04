// AI enhanced version

// javac -cp "studentapp/lib/*" studentapp/StudentManagementGUI.java studentapp/db/*.java studentapp/manager/*.java studentapp/model/*.java studentapp/exceptions/*.java studentapp/utils/*.java
// java -cp ".;studentapp/lib/*" studentapp.StudentManagementGUI


package studentapp;

import studentapp.db.DatabaseHelper;
import studentapp.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class StudentManagementGUI {

    private DatabaseHelper db;

    private JFrame frame;

    // Left panel
    private JTextField nameField;
    private JTextField rollField;
    private JTextField[] markFields;
    private JButton addBtn;
    private JButton clearBtn;

    // Right panel
    private JTable studentTable;
    private DefaultTableModel tableModel;

    // Bottom
    private JButton searchBtn;
    private JButton deleteBtn;
    private JButton statsBtn;
    private JLabel statusLabel;
    private JButton showAllBtn;    
    private JLabel  rowCountLabel; 

    // UI
    public StudentManagementGUI() {
        db = new DatabaseHelper();
        db.initialize();
        buildUI();
        buildMenuBar();
        attachListeners();
        attachRowSelectionListener();
        attachKeyboardShortcuts();
        attachWindowCloseHandler();
        attachTooltips();
        loadStudentsIntoTable();
    }

    private void buildUI() {

        // Frame 
        frame = new JFrame("Student Management System");
        frame.setSize(950,600);
        frame.setMinimumSize(new Dimension(800, 500));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10,10));

        frame.add(buildTitlePanel(),  BorderLayout.NORTH);
        frame.add(buildCenterPanel(), BorderLayout.CENTER);
        frame.add(buildSouthPanel(),  BorderLayout.SOUTH);

        // Padding
        ((JPanel) frame.getContentPane()).setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        frame.setVisible(true);
    }

    private JPanel buildTitlePanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(33, 97, 140)); // dark blue
        panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel title = new JLabel("Student Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Manage student records with ease");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(200, 220, 240));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false); // transparent background
        textPanel.add(title);
        textPanel.add(subtitle);

        panel.add(textPanel, BorderLayout.WEST);
        return panel;
    }

    private JSplitPane buildCenterPanel() {

        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            buildFormPanel(),   // left side
            buildTablePanel()   // right side
        );

        split.setDividerLocation(280);  // left panel width in pixels
        split.setDividerSize(5);
        split.setResizeWeight(0.0);     // right panel gets extra space when resized
        return split;
    }

    private JPanel buildFormPanel() {

        JPanel outer = new JPanel(new BorderLayout());
        outer.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(33, 97, 140), 1),
            "  Add New Student  ",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 13),
            new Color(33, 97, 140)
        ));

        // Form fields using GridBagLayout 
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(5, 5, 5, 5); // padding around each cell
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Name field 
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(makeLabel("Name:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(nameField, gbc);

        // Roll number field 
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(makeLabel("Roll No:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        rollField = new JTextField();
        rollField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(rollField, gbc);

        // 5 Mark fields 
        markFields = new JTextField[5];
        String[] subjects = {"Mark 1:", "Mark 2:", "Mark 3:",
                             "Mark 4:", "Mark 5:"};

        for (int i = 0; i < 5; i++) {
            gbc.gridx = 0; gbc.gridy = i + 2; gbc.weightx = 0;
            form.add(makeLabel(subjects[i]), gbc);

            gbc.gridx = 1; gbc.weightx = 1.0;
            markFields[i] = new JTextField();
            markFields[i].setFont(new Font("Segoe UI", Font.PLAIN, 13));
            form.add(markFields[i], gbc);
        }

        // Buttons
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2; // span both columns
        gbc.weightx   = 1.0;

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));

        addBtn = new JButton("Add Student");
        addBtn.setBackground(new Color(39, 174, 96));  // green
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addBtn.setFocusPainted(false);

        clearBtn = new JButton("Clear");
        clearBtn.setBackground(new Color(189, 195, 199)); // gray
        clearBtn.setForeground(Color.DARK_GRAY);
        clearBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        clearBtn.setFocusPainted(false);

        btnPanel.add(addBtn);
        btnPanel.add(clearBtn);
        form.add(btnPanel, gbc);

        outer.add(form, BorderLayout.NORTH);
        return outer;
    }

    private JPanel buildTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(33, 97, 140), 1),
            "  Student Records  ",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 13),
            new Color(33, 97, 140)
        ));

        // Table Model — defines columns 
        String[] columns = {
            "Roll No", "Name", "M1", "M2", "M3", "M4", "M5",
            "Average", "Grade"
        };

        // DefaultTableModel with non-editable cells:
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // user cannot edit cells directly
            }
        };

        // JTable setup 
        studentTable = new JTable(tableModel);
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        studentTable.setRowHeight(28);
        studentTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION); // one row at a time
        studentTable.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 13));
        studentTable.getTableHeader().setBackground(
            new Color(33, 97, 140));
        studentTable.getTableHeader().setForeground(Color.WHITE);

        // Column widths
        int[] widths = {65, 150, 50, 50, 50, 50, 50, 75, 60};
        for (int i = 0; i < widths.length; i++) {
            studentTable.getColumnModel()
                        .getColumn(i)
                        .setPreferredWidth(widths[i]);
        }

        // Alternating row colors 
        studentTable.setDefaultRenderer(Object.class,
            new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(
                        JTable table, Object value, boolean isSelected,
                        boolean hasFocus, int row, int col) {

                    super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);

                    if (!isSelected) {
                        setBackground(row % 2 == 0
                            ? Color.WHITE
                            : new Color(235, 245, 255)); // light blue stripe
                    }
                    return this;
                }
            });

        // Wrap table in scroll pane 
        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildSouthPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        //  Action buttons 
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        searchBtn = new JButton("Search");
        deleteBtn = new JButton("Delete Selected");
        statsBtn  = new JButton("Statistics");
        showAllBtn = new JButton("Show All");

        styleActionButton(searchBtn, new Color(41, 128, 185));  // blue
        styleActionButton(deleteBtn, new Color(192, 57,  43));  // red
        styleActionButton(statsBtn,  new Color(142, 68, 173)); // purple
        styleActionButton(showAllBtn, new Color(39, 174, 96)); // green


        btnPanel.add(searchBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(statsBtn);
        btnPanel.add(showAllBtn);

        // Status label 
        statusLabel = new JLabel("System ready.");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(100, 100, 100));

        rowCountLabel = new JLabel("  0 student(s) in list");
        rowCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        rowCountLabel.setForeground(Color.GRAY);

        JPanel rightStatus = new JPanel(new GridLayout(2, 1));
        rightStatus.add(statusLabel);
        rightStatus.add(rowCountLabel);

        panel.add(btnPanel,    BorderLayout.WEST);
        panel.add(statusLabel, BorderLayout.CENTER);

        return panel;
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return label;
    }

    private void styleActionButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loadStudentsIntoTable() {

        tableModel.setRowCount(0);

        List<Student> students = db.getAllStudents();

        for (Student s: students) {
            double[] m = s.getMarks();
            tableModel.addRow(new Object[] {
                s.getRollNumber(),
                s.getName(),
                m[0], m[1], m[2], m[3], m[4],
                String.format("%.2f",s.getAverage()),
                s.getGrade()
            });
        }
        
        rowCountLabel.setText("  " + students.size() + " student(s) in database");
        setStatus("Loaded " + students.size() + " student(s).", new Color(39, 174, 96));
    }

    private void setStatus(String msg, Color colour) {
        statusLabel.setText(" "+msg);
        statusLabel.setForeground(colour);
    }


    private void attachListeners() {

        addBtn.addActionListener(e -> handleAdd());
        clearBtn.addActionListener(e -> handleClear());
        deleteBtn.addActionListener(e -> handleDelete());
        searchBtn.addActionListener(e -> handleSearch());
        statsBtn.addActionListener(e -> handleStatistics());
        markFields[4].addActionListener(e -> handleAdd());
        rollField.addActionListener(e -> markFields[0].requestFocus());
    }

    private void handleAdd(){

        String name = nameField.getText().trim();

        if (name.isEmpty()){
            setStatus("Name cannot be empty", Color.RED);
            nameField.requestFocus();
            return;
        }

        int rollNumber;
        try{
            rollNumber = Integer.parseInt(rollField.getText().trim());
            if (rollNumber < 1 || rollNumber > 75) {
                setStatus("Roll number must be between 1 and 75.", Color.RED);
                rollField.requestFocus();
                return;
            }
        } catch(NumberFormatException e) {
            setStatus("Roll number must be a valid integer.", Color.RED);
            rollField.selectAll();
            rollField.requestFocus();
            return;
        }

        if (db.rollNumberExists(rollNumber)) {
            setStatus("Roll number " + rollNumber + " already exists!", Color.RED);
            rollField.selectAll();
            rollField.requestFocus();
            return;
        }

        double[] marks = new double[5];
        for (int i = 0; i < 5; i++) {
            try {
                marks[i] = Double.parseDouble(
                                markFields[i].getText().trim());
                if (marks[i] < 0 || marks[i] > 100) {
                    setStatus("Mark " + (i+1)
                            + " must be between 0 and 100.", Color.RED);
                    markFields[i].selectAll();
                    markFields[i].requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                setStatus("Mark " + (i+1) + " is not a valid number.",
                        Color.RED);
                markFields[i].selectAll();
                markFields[i].requestFocus();
                return;
            }
        }

        try {
            Student s = new Student(name, rollNumber, marks);

            if (db.insertStudent(s)) {
                loadStudentsIntoTable(); 
                handleClear();
                setStatus("Student \"" + name + "\" added successfully!",
                        new Color(39, 174, 96));
            } else {
                setStatus("Failed to save student to database.", Color.RED);
            }

        } catch (studentapp.exceptions.InvalidMarksException e) {
            // Should never reach here — already validated above
            // but handled for safety (checked exception)
            setStatus("Error: " + e.getMessage(), Color.RED);
        }
    }

    private void handleClear() {
        nameField.setText("");
        rollField.setText("");
        for (JTextField field : markFields) {
            field.setText("");
        }
        nameField.requestFocus();
        setStatus("  Form cleared.", Color.GRAY);
    }

    private void handleDelete() {

        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            setStatus("Please select a student to delete.", Color.RED);
            return;
        }

        int    rollNumber = (int)    tableModel.getValueAt(selectedRow, 0);
        String name       = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
            frame,
            "Are you sure you want to delete:\n\n"
                + "  Name    : " + name + "\n"
                + "  Roll No : " + rollNumber + "\n\n"
                + "This action cannot be undone!",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            setStatus("Deletion cancelled.", Color.GRAY);
            return;
        }

        if (db.deleteStudent(rollNumber)) {
            loadStudentsIntoTable();
            setStatus("Student \"" + name + "\" deleted successfully.",
                    new Color(39, 174, 96));
        } else {
            setStatus("Failed to delete student.", Color.RED);
        }
    }

    private void handleSearch() {

        String query = JOptionPane.showInputDialog(
            frame,
            "Enter student name to search:",
            "Search Student",
            JOptionPane.QUESTION_MESSAGE
        );

        if (query == null) return;
        query = query.trim();

        if (query.isEmpty()) {
            loadStudentsIntoTable();
            setStatus("Showing all students.", Color.GRAY);
            return;
        }

        List<Student> results = db.searchByName(query);

        tableModel.setRowCount(0); // clear table

        if (results.isEmpty()) {
            setStatus("No students found matching \""
                    + query + "\".", Color.RED);
            return;
        }

        for (Student s : results) {
            double[] m = s.getMarks();
            tableModel.addRow(new Object[]{
                s.getRollNumber(),
                s.getName(),
                m[0], m[1], m[2], m[3], m[4],
                String.format("%.2f", s.getAverage()),
                s.getGrade()
            });
        }

        setStatus("Found " + results.size() + " result(s) for \"" + query + "\". " + "[Clear search to show all]", new Color(41, 128, 185));
    }

    private void handleStatistics() {

        List<Student> all = db.getAllStudents();

        if (all.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No student data available.", "Statistics", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        double totalAvg   = 0;
        double maxAvg     = all.get(0).getAverage();
        double minAvg     = all.get(0).getAverage();
        String topStudent = all.get(0).getName();
        String lowStudent = all.get(0).getName();

        int cntAPlus=0, cntA=0, cntB=0, cntC=0, cntD=0,  cntE=0, cntF=0;

        for (Student s : all) {
            double avg = s.getAverage();
            totalAvg += avg;

            if (avg > maxAvg) {
                maxAvg = avg;
                topStudent = s.getName();
            }
            if (avg < minAvg) {
                minAvg = avg;
                lowStudent = s.getName();
            }

            switch (s.getGrade()) {
                case "A+": cntAPlus++; break;
                case "A":  cntA++;     break;
                case "B":  cntB++;     break;
                case "C":  cntC++;     break;
                case "D":  cntD++;     break;
                case "E":  cntE++;     break;
                default:   cntF++;
            }
        }

        double classAvg = totalAvg / all.size();

        JPanel statsPanel = new JPanel(new BorderLayout(10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("Class Statistics", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        statsPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 8));

        grid.add(makeBoldLabel("Total Students:"));
        grid.add(new JLabel("" + all.size()));

        grid.add(makeBoldLabel("Class Average:"));
        grid.add(new JLabel(String.format("%.2f", classAvg)));

        grid.add(makeBoldLabel("Highest Average:"));
        grid.add(new JLabel(String.format(
            "%.2f  (%s)", maxAvg, topStudent)));

        grid.add(makeBoldLabel("Lowest Average:"));
        grid.add(new JLabel(String.format(
            "%.2f  (%s)", minAvg, lowStudent)));

        grid.add(new JSeparator());
        grid.add(new JSeparator());

        grid.add(makeBoldLabel("Grade Distribution:"));
        grid.add(new JLabel(""));

        String[][] grades = {
            {"A+", "" + cntAPlus},
            {"A",  "" + cntA},
            {"B",  "" + cntB},
            {"C",  "" + cntC},
            {"D",  "" + cntD},
            {"E",  "" + cntE},
            {"F",  "" + cntF}
        };

        for (String[] row : grades) {
            grid.add(new JLabel("   Grade " + row[0] + ":"));
            grid.add(new JLabel(row[1] + " student(s)"));
        }

        statsPanel.add(grid, BorderLayout.CENTER);

        JOptionPane.showMessageDialog( frame, statsPanel, "Class Statistics", JOptionPane.PLAIN_MESSAGE
        );

        setStatus("Statistics calculated for " + all.size() + " student(s).", new Color(142, 68, 173));
    }

    // Helper for bold labels in stats:
    private JLabel makeBoldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return lbl;
    }

    private void attachRowSelectionListener() {
        studentTable.getSelectionModel()
            .addListSelectionListener(e -> {

            if (e.getValueIsAdjusting()) return;

            int selectedRow = studentTable.getSelectedRow();
            if (selectedRow == -1) return; // nothing selected

            int    roll = (int)    tableModel.getValueAt(selectedRow, 0);
            String name = (String) tableModel.getValueAt(selectedRow, 1);

            rollField.setText(String.valueOf(roll));
            nameField.setText(name);

            for (int i = 0; i < 5; i++) {
                markFields[i].setText(
                    String.valueOf(tableModel.getValueAt(selectedRow, i + 2))
                );
            }

            setStatus("  Viewing: " + name + " (Roll: " + roll + ")",
                    new Color(41, 128, 185));
        });
    }

    private void attachKeyboardShortcuts() {

        JRootPane root = frame.getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ctrl N"), "focusName");
        root.getActionMap().put("focusName", new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    handleClear();
                    nameField.requestFocus();
                    setStatus("  Ctrl+N: Ready to add new student.", Color.GRAY);
                }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ctrl F"), "search");
        root.getActionMap().put("search", new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    handleSearch();
                }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "showAll");
        root.getActionMap().put("showAll", new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    loadStudentsIntoTable();
                    setStatus("Showing all students.", Color.GRAY);
                }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("DELETE"), "delete");
        root.getActionMap().put("delete",new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    handleDelete();
                }
            });
    }

    private void attachWindowCloseHandler() {

        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {

                int choice = JOptionPane.showConfirmDialog(
                    frame,
                    "Are you sure you want to exit?\n"
                        + "All data is saved to database.",
                    "Exit Application",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );

                if (choice == JOptionPane.YES_OPTION) {
                    System.out.println("✓ Application closed gracefully.");
                    System.exit(0);
                }
            }
        });
    }

    private void attachTooltips() {
        nameField.setToolTipText("Enter student's full name");
        rollField.setToolTipText("Enter roll number (1-75)");

        for (int i = 0; i < 5; i++) {
            markFields[i].setToolTipText(
                "Enter mark for Subject " + (i+1) + " (0-100)");
        }

        addBtn.setToolTipText("Add student to database (Enter)");
        clearBtn.setToolTipText("Clear all form fields");
        searchBtn.setToolTipText("Search students by name (Ctrl+F)");
        deleteBtn.setToolTipText("Delete selected student (Delete key)");
        statsBtn.setToolTipText("Show class statistics");
        showAllBtn.setToolTipText("Reset search, show all students (Esc)");

        studentTable.setToolTipText(
            "Click a row to view student details");
    }

    private void buildMenuBar() {

        JMenuBar menuBar = new JMenuBar();

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JMenuItem shortcutsItem = new JMenuItem("Keyboard Shortcuts");
        shortcutsItem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        shortcutsItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame,
                "Keyboard Shortcuts\n\n"
                + "  Ctrl+N   →  New student (clear form)\n"
                + "  Ctrl+F   →  Search students\n"
                + "  Escape   →  Show all students\n"
                + "  Delete   →  Delete selected student\n"
                + "  Enter    →  Submit form / move to next field\n",
                "Keyboard Shortcuts",
                JOptionPane.INFORMATION_MESSAGE);
        });

        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        aboutItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame,
                "Student Management System\n\n"
                + "  Version  : 1.0\n"
                + "  Built with: Java Swing + SQLite\n"
                + "  Database : students.db\n",
                "About",
                JOptionPane.INFORMATION_MESSAGE);
        });

        helpMenu.add(shortcutsItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        frame.setJMenuBar(menuBar);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentManagementGUI::new);  
    }

}