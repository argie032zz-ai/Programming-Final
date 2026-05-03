import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.util.ArrayList;
import java.util.List;

public class GWAPanel extends JPanel {
    //colors
    private static final Color BG_DARK = new Color(18, 20, 30);
    private static final Color BG_PANEL = new Color(26, 30, 46);
    private static final Color BG_INPUT = new Color(36, 41, 62);
    private static final Color ACCENT = new Color(99, 179, 237);
    private static final Color ACCENT_HOVER = new Color(144, 205, 244);
    private static final Color TEXT_PRIMARY = new Color(235, 238, 248);
    private static final Color TEXT_MUTED = new Color(130, 140, 170);
    private static final Color SUCCESS = new Color(72, 199, 142);
    private static final Color DANGER = new Color(240, 100, 100);
    private static final Color ROW_ALT = new Color(32, 37, 56);
    private static final Color BORDER_COLOR = new Color(50, 58, 90);

    //fonts
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_GWA = new Font("Segoe UI", Font.BOLD, 30);
    private static final Font FONT_BTN = new Font("Segoe UI", Font.BOLD, 12);

    //input fields
    private JTextField subjectNameField;
    private JTextField unitsField;
    private JTextField gradeField;

    //buttons
    private JButton addButton;
    private JButton removeButton;
    private JButton clearButton;
    private JButton saveButton;
    private JButton loadButton;

    //table
    private JTable subjectTable;
    private DefaultTableModel tableModel;

    //result
    private JLabel gwaValueLabel;
    private JLabel totalUnitsLabel;
    private JLabel subjectCountLabel;

    private final List<Subject> subjects = new ArrayList<>();

    public GWAPanel(){
        setBackground(BG_DARK);
        setPreferredSize(new Dimension(720, 600));
        setLayout(new BorderLayout(0, 0));
        setBorder(new EmptyBorder(24, 24, 24, 24));

        add(buildTitlePanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildResultPanel(), BorderLayout.SOUTH);
    }

    //title
    private JPanel buildTitlePanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(BG_DARK);
        p.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel icon = new JLabel("\uD83C\uDF93");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        JLabel title = new JLabel("GWA Calculator");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRIMARY);

        JLabel sub = new JLabel("General Weighted Average");
        sub.setFont(FONT_LABEL);
        sub.setForeground(TEXT_MUTED);

        p.add(icon);
        p.add(title);
        p.add(sub);
        return p;
    }

    //center [input form ug table]
    private JPanel buildCenterPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(BG_DARK);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setBackground(BG_DARK);
        top.add(buildInputPanel(), BorderLayout.CENTER);
        top.add(buildButtonBar(), BorderLayout.SOUTH);

        p.add(top, BorderLayout.NORTH);
        p.add(buildTablePanel(), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildInputPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        //row 0 label
        gc.gridy = 0; gc.weightx = 0.5;
        gc.gridx = 0; card.add(makeLabel("Subject Name"), gc);
        gc.gridx = 1; gc.weightx = 0.15; card.add(makeLabel("Units"), gc);
        gc.gridx = 2; gc.weightx = 0.15; card.add(makeLabel("Grade"), gc);
        gc.gridx = 3; gc.weightx = 0.2; card.add(new JLabel(""), gc);

        //row 1 input
        subjectNameField = makeTextField("e.g. Mathematics");
        unitsField = makeTextField("e.g. 3");
        gradeField  = makeTextField("e.g. 1.25");
        addButton = makeButton("+ Add", ACCENT, BG_DARK);

        gc.gridy = 1; gc.weightx = 0.5;
        gc.gridx = 0; card.add(subjectNameField, gc);
        gc.gridx = 1; gc.weightx = 0.15; card.add(unitsField, gc);
        gc.gridx = 2; gc.weightx = 0.15; card.add(gradeField, gc);
        gc.gridx = 3; gc.weightx = 0.2;  card.add(addButton, gc);

        //wire ug listener
        addButton.addActionListener(e -> handleAdd());
        gradeField.addActionListener(e -> handleAdd());

        return card;
    }

    private JPanel buildButtonBar() {
        removeButton = makeButton("Remove Selected", DANGER, Color.WHITE);
        clearButton = makeButton("Clear All", BG_INPUT, TEXT_MUTED);
        saveButton = makeButton("Save", new Color(52, 73, 55), new Color(144, 238, 144));
        loadButton = makeButton("Load", new Color(45, 55, 80), ACCENT);

        removeButton.addActionListener(e -> handleRemove());
        clearButton.addActionListener(e -> handleClear());
        saveButton.addActionListener(e -> handleSave());
        loadButton.addActionListener(e -> handleLoad());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bar.setBackground(BG_DARK);
        bar.add(loadButton);
        bar.add(saveButton);
        bar.add(clearButton);
        bar.add(removeButton);
        return bar;
    }

    private JPanel buildTablePanel() {
        String[] columns = { "#", "Subject Name", "Units", "Grade", "Weighted Grade" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        subjectTable = new JTable(tableModel);
        styleTable(subjectTable);

        JScrollPane scroll = new JScrollPane(subjectTable);
        scroll.setBackground(BG_PANEL);
        scroll.getViewport().setBackground(BG_PANEL);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        scroll.setPreferredSize(new Dimension(0, 220));

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_DARK);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    //result bar
    private JPanel buildResultPanel() {
        JPanel card = new JPanel(new GridLayout(1, 3, 0, 0));
        card.setBackground(BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(14, 20, 14, 20)
        ));

        //gwa block
        JPanel gwaBlock = new JPanel(new BorderLayout(0, 2));
        gwaBlock.setBackground(BG_PANEL);
        gwaValueLabel = new JLabel("0");
        gwaValueLabel.setFont(FONT_GWA);
        gwaValueLabel.setForeground(ACCENT);
        JLabel gwaLbl = makeLabel("GWA");
        gwaLbl.setFont(FONT_BOLD);
        gwaBlock.add(gwaLbl, BorderLayout.NORTH);
        gwaBlock.add(gwaValueLabel, BorderLayout.CENTER);

        //total units block
        JPanel unitsBlock = makeStatBlock("Total Units", "0");
        totalUnitsLabel = (JLabel) ((BorderLayout) unitsBlock.getLayout()).getLayoutComponent(BorderLayout.CENTER);

        //subject count block
        JPanel countBlock = makeStatBlock("Subjects", "0");
        subjectCountLabel = (JLabel) ((BorderLayout) countBlock.getLayout()).getLayoutComponent(BorderLayout.CENTER);

        card.add(gwaBlock);
        card.add(unitsBlock);
        card.add(countBlock);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(new EmptyBorder(14, 0, 0, 0));
        wrapper.add(card);
        return wrapper;
    }

    private JPanel makeStatBlock(String title, String initial) {
        JPanel block = new JPanel(new BorderLayout(0, 2));
        block.setBackground(BG_PANEL);
        block.setBorder(new EmptyBorder(0, 20, 0, 0));
        JLabel lbl = makeLabel(title);
        lbl.setFont(FONT_BOLD);
        JLabel val = new JLabel(initial);
        val.setFont(new Font("Segoe UI", Font.BOLD, 26));
        val.setForeground(TEXT_PRIMARY);
        block.add(lbl, BorderLayout.NORTH);
        block.add(val, BorderLayout.CENTER);
        return block;
    }

    //handlers
    private void handleAdd() {
        String name  = subjectNameField.getText().trim();
        String uText = unitsField.getText().trim();
        String gText = gradeField.getText().trim();

        if (name.isEmpty() || uText.isEmpty() || gText.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }

        double units, grade;
        try { units = Double.parseDouble(uText); }
        catch (NumberFormatException e) { showError("Units must be a number (e.g. 3)."); return; }

        try { grade = Double.parseDouble(gText); }
        catch (NumberFormatException e) { showError("Grade must be a number (e.g. 1.25)."); return; }

        if (units <= 0) { showError("Units must be greater than 0."); return; }
        if (grade < 1.0 || grade > 5.0) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Grade " + grade + " is outside the typical 1.0–5.0 range.\nAdd anyway?",
                "Unusual Grade", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        Subject s = new Subject(name, units, grade);
        subjects.add(s);

        tableModel.addRow(new Object[]{
            subjects.size(),
            s.getName(),
            String.format("%.0f", s.getUnits()),
            String.format("%.2f", s.getGrade()),
            String.format("%.2f", s.getWeightedGrade())
        });

        subjectNameField.setText("");
        unitsField.setText("");
        gradeField.setText("");
        subjectNameField.requestFocus();
        refreshGWA();
    }

    private void handleRemove() {
        int row = subjectTable.getSelectedRow();
        if (row < 0) { showError("Please select a row to remove."); return; }
        subjects.remove(row);
        tableModel.removeRow(row);
        //for renumbering column
        for (int i = 0; i < tableModel.getRowCount(); i++)
            tableModel.setValueAt(i + 1, i, 0);
        refreshGWA();
    }

    private void handleClear() {
        if (subjects.isEmpty()) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Clear all subjects?", "Confirm Clear",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            subjects.clear();
            tableModel.setRowCount(0);
            refreshGWA();
        }
    }

    private void handleSave() {
        if (subjects.isEmpty()) {
            showError("Nothing to save! Add some subjects first.");
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save GWA Data");
        fc.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        fc.setSelectedFile(new File("gwa_data.txt"));

        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt"))
            file = new File(file.getAbsolutePath() + ".txt");

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            // Header
            pw.println("# GWA Calculator Save File");
            pw.println("# Saved: " + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            pw.println("# Format: SubjectName|Units|Grade");
            pw.println();

            for (Subject s : subjects)
                pw.printf("%s|%.0f|%.2f%n", s.getName(), s.getUnits(), s.getGrade());

            pw.println();
            // Summary footer
            double totalUnits    = subjects.stream().mapToDouble(Subject::getUnits).sum();
            double totalWeighted = subjects.stream().mapToDouble(Subject::getWeightedGrade).sum();
            double gwa           = totalWeighted / totalUnits;
            pw.println("# --- Summary ---");
            pw.printf("# Subjects   : %d%n", subjects.size());
            pw.printf("# Total Units: %.0f%n", totalUnits);
            pw.printf("# GWA        : %.4f%n", gwa);

            JOptionPane.showMessageDialog(this,
                "Saved to:\n" + file.getAbsolutePath(),
                "Saved", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            showError("Could not save file:\n" + ex.getMessage());
        }
    }

    private void handleLoad() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Load GWA Data");
        fc.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));

        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        List<Subject> loaded = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("\\|");
                if (parts.length != 3) {
                    showError("Bad format on line " + lineNum + ":\n\"" + line
                        + "\"\nExpected: SubjectName|Units|Grade");
                    return;
                }

                String name  = parts[0].trim();
                double units, grade;
                try { units = Double.parseDouble(parts[1].trim()); }
                catch (NumberFormatException e) {
                    showError("Invalid units on line " + lineNum + ": \"" + parts[1] + "\""); return;
                }
                try { grade = Double.parseDouble(parts[2].trim()); }
                catch (NumberFormatException e) {
                    showError("Invalid grade on line " + lineNum + ": \"" + parts[2] + "\""); return;
                }

                loaded.add(new Subject(name, units, grade));
            }
        } catch (IOException ex) {
            showError("Could not read file:\n" + ex.getMessage());
            return;
        }

        if (loaded.isEmpty()) {
            showError("No valid subject data found in the file.");
            return;
        }

        // Confirm if current data will be replaced
        if (!subjects.isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "This will replace your current " + subjects.size() + " subject(s).\nContinue?",
                "Replace Current Data?", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        subjects.clear();
        tableModel.setRowCount(0);
        for (Subject s : loaded) {
            subjects.add(s);
            tableModel.addRow(new Object[]{
                subjects.size(),
                s.getName(),
                String.format("%.0f", s.getUnits()),
                String.format("%.2f", s.getGrade()),
                String.format("%.2f", s.getWeightedGrade())
            });
        }
        refreshGWA();

        JOptionPane.showMessageDialog(this,
            "Loaded " + loaded.size() + " subject(s) from:\n" + file.getName(),
            "Loaded", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshGWA() {
        int n = subjects.size();
        subjectCountLabel.setText(String.valueOf(n));

        if (n == 0) {
            gwaValueLabel.setText("0");
            gwaValueLabel.setForeground(ACCENT);
            totalUnitsLabel.setText("0");
            return;
        }

        double totalUnits = subjects.stream().mapToDouble(Subject::getUnits).sum();
        double totalWeighted = subjects.stream().mapToDouble(Subject::getWeightedGrade).sum();
        double gwa = totalWeighted / totalUnits;

        totalUnitsLabel.setText(String.format("%.0f", totalUnits));
        gwaValueLabel.setText(String.format("%.4f", gwa));

        //color-code for gwa
        if (gwa <= 1.5) gwaValueLabel.setForeground(SUCCESS);
        else if (gwa <= 2.5) gwaValueLabel.setForeground(ACCENT);
        else gwaValueLabel.setForeground(DANGER);
    }
    
    //helpers
    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JTextField makeTextField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(FONT_INPUT.deriveFont(Font.ITALIC));
                    Insets ins = getInsets();
                    g2.drawString(placeholder, ins.left + 2, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                }
            }
        };
        tf.setFont(FONT_INPUT);
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        tf.setPreferredSize(new Dimension(100, 36));
        return tf;
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BTN);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setBackground(BG_PANEL);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_INPUT);
        table.setRowHeight(34);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(new Color(60, 80, 120));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        //alternating rows via renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(sel ? t.getSelectionBackground() : (row % 2 == 0 ? BG_PANEL : ROW_ALT));
                setForeground(TEXT_PRIMARY);
                setFont(FONT_INPUT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(col == 1 ? LEFT : CENTER);
                return this;
            }
        });

        //header
        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_INPUT);
        header.setForeground(TEXT_MUTED);
        header.setFont(FONT_BOLD);
        header.setBorder(new LineBorder(BORDER_COLOR, 1));
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
            .setHorizontalAlignment(SwingConstants.CENTER);

            //column widths
        int[] widths = { 40, 260, 70, 80, 120 };
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}
