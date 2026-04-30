import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GWAPanel extends JPanel {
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

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_INPUT= new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_GWA = new Font("Segoe UI", Font.BOLD, 30);
    private static final Font FONT_BTN = new Font("Segoe UI", Font.BOLD, 12);

    private JTextField subjectNameField;
    private JTextField unitsField;
    private JTextField gradeField;

    private JButton addButton;
    private JButton removeButton;
    private JButton clearButton;

    private JTable subjectTable;
    private DefaultTableModel tableModel;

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

    private JPanel buildCenterPanel(){
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(BG_DARK);
        p.add(buildInputPanel(), BorderLayout.NORTH);
        p.add(buildTablePanel(), BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildInputPanel(){
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4 ,6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        gc.gridy = 0; gc.weightx = 0.5;
        gc.gridx = 0; card.add(makeLabel("Subject Name"), gc);
        gc.gridx = 1; gc.weightx = 0.15; card.add(makeLabel("Units"), gc);
        gc.gridx = 2; gc.weightx = 0.15; card.add(makeLabel("Grade"), gc);
        gc.gridx = 3; gc.weightx = 0.2; card.add(new JLabel(""), gc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(BG_PANEL);
        removeButton = makeButton("Remove Selected", DANGER, Color.WHITE);
        clearButton = makeButton("Clear All", BG_INPUT, TEXT_MUTED);
        btnRow.add(clearButton);
        btnRow.add(removeButton);

        gc.gridy = 2; gc.gridx = 0; gc.gridwidth = 4; gc.weightx = 1.0;
        card.add(btnRow, gc);

        addButton.addActionListener(e -> handleAdd());
        removeButton.addActionListener(e -> handleRemovee());
        clearButton.addActionListener(e -> handleClear());

        gradeField.addActionListener(e -> handleAdd());

        return card;
    }

    private JPanel buildTablePanel(){
        String[] columns = { "#", "Subject Name", "Units", "Grade", "Weighted Grade" };
        tableModel = new DefaultTableModel(columns, 0){
            @Override public boolean isCellEditable(int r, int c) {
                return false;
            }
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
    private JPanel buildResultPanel(){
        JPanel card = new JPanel(new GridLayout(1, 3, 0, 0));
        card.setBackground(BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(14, 20, 14, 20)
        ));
        JPanel gwaBlock = new JPanel(new BorderLayout(0, 2));
        gwaBlock.setBackground(BG_PANEL);
        gwaValueLabel = new JLabel("-");
        gwaValueLabel.setFont(FONT_GWA);
        gwaValueLabel.setForeground(ACCENT);
        JPanel gwaLbl = new makeLabel("GWA");
        gwaLbl.setFont(FONT_BOLD);
        gwaBlock.add(gwaLbl, BorderLayout.NORTH);
        gwaBlock.add(gwaValueLabel, BorderLayout.CENTER);

        JPanel unitsBlock = makeStatBlock("Total Units", "0");
        totalUnitsLabel = (JLabel) ((BorderLayout) unitsBlock.getLayout()).getLayoutComponent(BorderLayout.CENTER);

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
    private void handleAdd(){
        String name = subjectNameField.getText().trim();
        String uText = unitsField.getText().trim();
        String gText = gradeField.getText().trim();

        if (name.isEmpty() || uText.isEmpty() || gText.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }

        double units, grade;
        try { units = Double.parseDouble(uText); }
        catch (NumberFormatException e) { showError("Units must be a number (e.g. 3)."); return; }

        try { units = Double.parseDouble(gText); }
        catch (NumberFormatException e) { showError("Grade must be a number (e.g. 1.25)."); return; }

        if (units <= 0) { showError("Units must be greater than 0."); return;}
        if (grade < 1.0 || grade > 5.0) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Grade " + grade + "is outside the typical 1.0-5.0 range.\nAdd anyway?",
                "Unsual Grade", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION)
                return;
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

    private void handleRemovee(){
        int row = subjectTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a row to remove.");
            return;
        }
        subjects.remove(row);
        tableModel.removeRow(row);

        for (int i = 0; i < tableModel.getRowCount(); i++)
            tableModel.setValueAt(i + 1, i, 0);
        refreshGWA();
    }
    
    
    private void handleClear(){
        if (subjects.isEmpty()) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Clear all subjects?", "Confirm Clear",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION){
            subjects.clear();
            tableModel.setRowCount(0);
            refreshGWA();
        }
    }

    private void refreshGWA(){
        int n = subjects.size();
        subjectCountLabel.setText(String.valueOf(n));

        if (n == 0) {
            gwaValueLabel.setText("-");
            gwaValueLabel.setForeground(ACCENT);
            totalUnitsLabel.setText("0");
            return;
        }

        double totalUnits = subjects.stream().mapToDouble(Subject::getUnits).sum();
        double totalWeighted = subjects.stream().mapToDouble(Subject::getWeightedGrade).sum();
        double gwa = totalWeighted / totalUnits;

        totalUnitsLabel.setText(String.format("%.0f", totalUnits));
        gwaValueLabel.setText(String.format("%.4f", gwa));

        if (gwa <= 1.5) gwaValueLabel.setForeground(SUCCESS);
        else if (gwa <= 2.5) gwaValueLabel.setForeground(ACCENT);
        else gwaValueLabel.setForeground(DANGER);
    }

    private JTextField makTextField(String placeholder) {
        JTextField tf = new JTextField(){
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if(getText().isEmpty() && !isFocusOwner()) {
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
        tf.setPreferredSize(new Dimension(0, 36));
        return tf;
    }
}
