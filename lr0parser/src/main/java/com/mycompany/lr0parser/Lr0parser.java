package com.mycompany.lr0parser;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import static javax.swing.SwingConstants.CENTER;

public class Lr0parser extends JFrame {

    private static final Color C_HEADER   = new Color(25,  65,  140);
    private static final Color C_SUBHDR   = new Color(41,  98,  181);
    private static final Color C_FOOTER   = new Color(30,  50,  95);
    private static final Color C_BG       = new Color(236, 240, 248);
    private static final Color C_WHITE    = Color.WHITE;
    private static final Color C_BORDER   = new Color(180, 200, 230);
    private static final Color C_BTN      = new Color(41,  98,  181);
    private static final Color C_SHIFT    = new Color(214, 234, 255);
    private static final Color C_REDUCE   = new Color(255, 235, 205);
    private static final Color C_ACCEPT   = new Color(204, 245, 220);
    private static final Color C_GOTO_CLR = new Color(235, 225, 255);
    private static final Color C_ROW2     = new Color(247, 249, 255);

    private static final Font F_TITLE  = new Font("Segoe UI", Font.BOLD,  18);
    private static final Font F_HEAD   = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font F_BODY   = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font F_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font F_MONO   = new Font("Consolas", Font.PLAIN, 12);
    private static final Font F_MONO_B = new Font("Consolas", Font.BOLD,  12);

    private JTextArea   grammarArea;
    private JTextField  testInputField;
    private JLabel      statusLabel;
    private JLabel      parseResultLabel;
    private JTabbedPane tabs;
    private JScrollPane dfaScroll;
    private JPanel      tablePanel;
    private Parser      parser;

    public Lr0parser() {
        setTitle("Compiler Construction Project | LR(0) Parser");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 730);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(C_BG);
        setLayout(new BorderLayout());

        add(makeHeader(), BorderLayout.NORTH);
        add(makeCenter(), BorderLayout.CENTER);
        add(makeFooter(), BorderLayout.SOUTH);
        
        grammarArea.setText(" ");
        setVisible(true);
    }

    private JPanel makeHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_HEADER);
        p.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("Compiler Construction Project | LR(0) Parser");
        title.setFont(F_TITLE);
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Enter your grammar on the left, then click Build.");
        sub.setFont(F_BODY);
        sub.setForeground(new Color(170, 200, 255));

        JPanel col = new JPanel(new GridLayout(2, 1, 0, 2));
        col.setOpaque(false);
        col.add(title);
        col.add(sub);
        p.add(col, BorderLayout.WEST);
        return p;
    }

    private JSplitPane makeCenter() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, makeLeftPanel(), makeRightPanel());
        split.setDividerLocation(310);
        split.setDividerSize(5);
        split.setBorder(null);
        return split;
    }

    private JPanel makeLeftPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(C_WHITE);
        p.setBorder(new CompoundBorder(new MatteBorder(0, 0, 0, 1, C_BORDER), new EmptyBorder(12, 12, 12, 12)));

        JLabel lbl = new JLabel("Grammar Input");
        lbl.setFont(F_HEAD);
        lbl.setForeground(C_HEADER);

        JLabel hint = new JLabel(
            "<html>One rule per line.<br>Format:  <b>A -> B C</b><br>" +
            "Symbols separated by spaces.<br>" +
            "A symbol is a <b>non-terminal</b> if it<br>" +
            "appears on the <b>left side</b> of any rule.<br>" +
            "Everything else is a <b>terminal</b>.<br>" +
            "First rule's LHS = start symbol.</html>"
        );
        hint.setFont(F_SMALL);
        hint.setForeground(new Color(80, 90, 130));
        hint.setBorder(new CompoundBorder(new LineBorder(C_BORDER, 1), new EmptyBorder(6, 8, 6, 8)));
        hint.setBackground(new Color(242, 246, 255));
        hint.setOpaque(true);

        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(lbl,  BorderLayout.NORTH);
        top.add(hint, BorderLayout.CENTER);

        grammarArea = new JTextArea();
        grammarArea.setFont(F_MONO);
        grammarArea.setForeground(new Color(15, 25, 60));
        grammarArea.setBackground(new Color(252, 253, 255));
        grammarArea.setBorder(new EmptyBorder(8, 8, 8, 8));
        grammarArea.setLineWrap(false);
        JScrollPane scroll = new JScrollPane(grammarArea);
        scroll.setBorder(new LineBorder(C_BORDER, 1));

        JButton buildBtn = new JButton("Build DFA and Parsing Table");
        buildBtn.setFont(F_HEAD);
        buildBtn.setBackground(C_BTN);
        buildBtn.setForeground(Color.WHITE);
        buildBtn.setFocusPainted(false);
        buildBtn.setBorderPainted(false);
        buildBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        buildBtn.setBorder(new EmptyBorder(10, 12, 10, 12));
        buildBtn.addActionListener(e -> buildParser());

        statusLabel = new JLabel(" ");
        statusLabel.setFont(F_SMALL);
        statusLabel.setForeground(new Color(80, 80, 100));
        statusLabel.setBorder(new CompoundBorder(new LineBorder(C_BORDER, 1), new EmptyBorder(5, 8, 5, 8)));
        statusLabel.setBackground(new Color(248, 250, 255));
        statusLabel.setOpaque(true);

        // Test string section
        JLabel testLbl = new JLabel("Test String  (tokens separated by spaces)");
        testLbl.setFont(F_SMALL);
        testLbl.setForeground(new Color(40, 60, 120));

        testInputField = new JTextField();
        testInputField.setFont(F_MONO);
        testInputField.setBorder(new CompoundBorder(new LineBorder(C_BORDER, 1), new EmptyBorder(4, 6, 4, 6)));

        JButton testBtn = new JButton("Test");
        testBtn.setFont(F_SMALL);
        testBtn.setBackground(new Color(50, 120, 70));
        testBtn.setForeground(Color.WHITE);
        testBtn.setFocusPainted(false);
        testBtn.setBorderPainted(false);
        testBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        testBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
        testBtn.addActionListener(e -> testInput());

        JPanel testRow = new JPanel(new BorderLayout(4, 0));
        testRow.setOpaque(false);
        testRow.add(testInputField, BorderLayout.CENTER);
        testRow.add(testBtn,        BorderLayout.EAST);

        parseResultLabel = new JLabel(" ");
        parseResultLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        parseResultLabel.setHorizontalAlignment(CENTER);
        parseResultLabel.setBorder(new CompoundBorder(new LineBorder(C_BORDER, 1), new EmptyBorder(6, 8, 6, 8)));
        parseResultLabel.setBackground(new Color(248, 250, 255));
        parseResultLabel.setOpaque(true);

        JPanel testPanel = new JPanel();
        testPanel.setLayout(new BoxLayout(testPanel, BoxLayout.Y_AXIS));
        testPanel.setOpaque(false);
        testPanel.add(testLbl);
        testPanel.add(Box.createVerticalStrut(4));
        testPanel.add(testRow);
        testPanel.add(Box.createVerticalStrut(4));
        testPanel.add(parseResultLabel);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(buildBtn,  BorderLayout.NORTH);
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(testPanel, BorderLayout.SOUTH);

        p.add(top,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel makeRightPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(8, 6, 8, 8));

        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(F_HEAD);

        JPanel dfaPlaceholder = new JPanel(new BorderLayout());
        dfaPlaceholder.setBackground(new Color(245, 248, 255));
        dfaPlaceholder.add(placeholder("Build the grammar to see the DFA."), BorderLayout.CENTER);
        dfaScroll = new JScrollPane(dfaPlaceholder);
        dfaScroll.setBorder(null);
        tabs.addTab("DFA  (States)", dfaScroll);

        tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(C_BG);
        tablePanel.add(placeholder("Build the grammar to see the Parsing Table."), BorderLayout.CENTER);
        tabs.addTab("Parsing Table", tablePanel);

        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    private JLabel placeholder(String msg) {
        JLabel l = new JLabel(msg, CENTER);
        l.setFont(F_BODY);
        l.setForeground(new Color(160, 170, 200));
        return l;
    }

    private JPanel makeFooter() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_FOOTER);
        p.setBorder(new EmptyBorder(6, 16, 6, 16));

        JLabel left = new JLabel(
            "Sharaiz Ahmed   |   SAP ID: 57288   |   BSCS 6-1   |   Compiler Construction   |   Riphah International University"
        );
        left.setFont(F_SMALL);
        left.setForeground(new Color(185, 210, 255));

        JLabel right = new JLabel("LR(0) Parser | Semester Project");
        right.setFont(F_SMALL);
        right.setForeground(new Color(140, 165, 215));

        p.add(left,  BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    private void buildParser() {
        String text = grammarArea.getText().trim();
        if (text.isEmpty()) { setStatus("Please enter a grammar.", Color.RED); return; }

        parser = new Parser();
        try {
            parser.loadGrammar(text);
        } catch (Exception ex) {
            setStatus("Error: " + ex.getMessage(), Color.RED);
            return;
        }

        parser.buildDFA();
        parser.buildTable();

        String msg = "Done.  States: " + parser.states.size()
                   + "   Rules: " + parser.rules.size()
                   + "   Terminals: " + parser.terminals
                   + "   Non-Terminals: " + new ArrayList<>(parser.nonTerminals);
        setStatus(msg, parser.messages.isEmpty() ? new Color(10, 110, 50) : new Color(180, 80, 0));
        if (!parser.messages.isEmpty()) setStatus(msg + "   [CONFLICTS: " + parser.messages.size() + "]", new Color(180, 80, 0));

        JScrollPane newDfaScroll = new JScrollPane(new DFAView(parser));
        newDfaScroll.setBorder(null);
        newDfaScroll.getHorizontalScrollBar().setUnitIncrement(20);
        newDfaScroll.getVerticalScrollBar().setUnitIncrement(20);
        tabs.setComponentAt(0, newDfaScroll);

        tablePanel.removeAll();
        tablePanel.add(buildParsingTablePanel(), BorderLayout.CENTER);
        tablePanel.revalidate();
        tablePanel.repaint();

        parseResultLabel.setText(" ");
        parseResultLabel.setBackground(new Color(248, 250, 255));
        tabs.setSelectedIndex(0);
    }

    private void testInput() {
        if (parser == null) {
            parseResultLabel.setText("Build the grammar first.");
            parseResultLabel.setForeground(new Color(140, 80, 0));
            parseResultLabel.setBackground(new Color(255, 245, 220));
            return;
        }
        String input = testInputField.getText().trim();
        if (input.isEmpty()) {
            parseResultLabel.setText("Enter a string to test.");
            parseResultLabel.setForeground(new Color(80, 80, 100));
            parseResultLabel.setBackground(new Color(248, 250, 255));
            return;
        }
        boolean accepted = parser.parseInput(input);
        if (accepted) {
            parseResultLabel.setText("ACCEPTED");
            parseResultLabel.setForeground(new Color(0, 110, 45));
            parseResultLabel.setBackground(new Color(210, 250, 225));
        } else {
            parseResultLabel.setText("REJECTED");
            parseResultLabel.setForeground(new Color(160, 20, 20));
            parseResultLabel.setBackground(new Color(255, 220, 220));
        }
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText("<html>" + msg + "</html>");
        statusLabel.setForeground(color);
    }

    private JPanel buildParsingTablePanel() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBackground(C_BG);
        main.setBorder(new EmptyBorder(8, 8, 8, 8));

        main.add(makeSectionLabel("Productions  (P0 = augmented start rule)"));
        main.add(Box.createVerticalStrut(4));
        main.add(makeProductionsTable());
        main.add(Box.createVerticalStrut(10));
        main.add(makeSectionLabel("Parsing Table  -  ACTION  (terminals)  +  GOTO  (non-terminals)"));
        main.add(Box.createVerticalStrut(4));
        main.add(makeFullParsingTable());
        main.add(Box.createVerticalStrut(10));
        main.add(makeLegend());

        JScrollPane scroll = new JScrollPane(main);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(C_BG);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel makeSectionLabel(String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(F_HEAD);
        l.setForeground(Color.WHITE);
        l.setBackground(C_SUBHDR);
        l.setOpaque(true);
        l.setBorder(new EmptyBorder(7, 8, 7, 8));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JScrollPane makeProductionsTable() {
        String[] cols = {"#", "Production Rule"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Parser.Rule r : parser.rules)
            model.addRow(new Object[]{"P" + r.number, r.toString()});

        JTable table = buildTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(C_BORDER, 1));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        int h = Math.min(parser.rules.size() * 26 + 28, 180);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        sp.setPreferredSize(new Dimension(500, h));
        return sp;
    }

    private JScrollPane makeFullParsingTable() {
        List<String> termList = new ArrayList<>(parser.terminals);
        List<String> ntList   = new ArrayList<>(parser.nonTerminals);

        int      totalCols = 1 + termList.size() + ntList.size();
        String[] colNames  = new String[totalCols];
        colNames[0] = "State";
        for (int i = 0; i < termList.size(); i++) colNames[1 + i] = termList.get(i);
        for (int i = 0; i < ntList.size();   i++) colNames[1 + termList.size() + i] = ntList.get(i);

        final int gotoStart = 1 + termList.size();

        DefaultTableModel model = new DefaultTableModel(colNames, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Parser.State state : parser.states) {
            Object[] row  = new Object[totalCols];
            row[0] = "I" + state.id;
            Map<String,String> aRow = parser.actionTable.get(state.id);
            Map<String,String> gRow = parser.gotoTable.get(state.id);
            for (int i = 0; i < termList.size(); i++) {
                String val = (aRow != null) ? aRow.get(termList.get(i)) : null;
                row[1 + i] = val != null ? val : "";
            }
            for (int i = 0; i < ntList.size(); i++) {
                String val = (gRow != null) ? gRow.get(ntList.get(i)) : null;
                row[gotoStart + i] = val != null ? val : "";
            }
            model.addRow(row);
        }

        JTable table = buildTable(model);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setHorizontalAlignment(CENTER);
                setFont(F_MONO_B);
                String v = val == null ? "" : val.toString().trim();

                if (sel) { setBackground(new Color(41, 98, 181)); setForeground(Color.WHITE); return this; }

                if (col == 0) {
                    setBackground(new Color(230, 237, 255)); setForeground(new Color(20, 50, 130)); setFont(F_HEAD);
                } else if (col < gotoStart) {
                    if      (v.startsWith("s"))   { setBackground(C_SHIFT);  setForeground(new Color(10, 60, 160)); }
                    else if (v.startsWith("r"))   { setBackground(C_REDUCE); setForeground(new Color(140, 60, 0)); }
                    else if (v.equals("acc"))      { setBackground(C_ACCEPT); setForeground(new Color(0, 100, 40)); }
                    else { setBackground(row % 2 == 0 ? C_WHITE : C_ROW2); setForeground(new Color(200, 205, 220)); setText("-"); }
                } else {
                    if (!v.isEmpty()) { setBackground(C_GOTO_CLR); setForeground(new Color(70, 20, 150)); }
                    else { setBackground(row % 2 == 0 ? C_WHITE : C_ROW2); setForeground(new Color(200, 205, 220)); setText("-"); }
                }
                return this;
            }
        });

        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setHorizontalAlignment(CENTER);
                setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(41, 98, 181)));
                if (col == 0) {
                    setBackground(new Color(50, 75, 140)); setForeground(Color.WHITE); setFont(F_HEAD);
                } else if (col < gotoStart) {
                    setBackground(new Color(41, 98, 181)); setForeground(Color.WHITE); setFont(F_MONO_B);
                    if (col == gotoStart - 1)
                        setBorder(BorderFactory.createMatteBorder(0, 0, 2, 3, new Color(20, 50, 120)));
                } else {
                    setBackground(new Color(90, 50, 160)); setForeground(Color.WHITE); setFont(F_MONO_B);
                }
                return this;
            }
        });

        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        for (int i = 1; i < totalCols; i++) table.getColumnModel().getColumn(i).setPreferredWidth(65);

        JPanel sectionBar = new JPanel(new GridLayout(1, 2));
        sectionBar.setBackground(C_BG);

        JLabel actionLbl = new JLabel("  ACTION", CENTER);
        actionLbl.setFont(F_HEAD); actionLbl.setForeground(Color.WHITE);
        actionLbl.setBackground(new Color(41, 98, 181)); actionLbl.setOpaque(true);
        actionLbl.setBorder(new EmptyBorder(4, 0, 4, 0));

        JLabel gotoLbl = new JLabel("GOTO  ", CENTER);
        gotoLbl.setFont(F_HEAD); gotoLbl.setForeground(Color.WHITE);
        gotoLbl.setBackground(new Color(90, 50, 160)); gotoLbl.setOpaque(true);
        gotoLbl.setBorder(new EmptyBorder(4, 0, 4, 0));

        sectionBar.add(actionLbl);
        sectionBar.add(gotoLbl);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(C_BORDER, 1));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(C_BG);
        wrapper.add(sectionBar, BorderLayout.NORTH);
        wrapper.add(sp,         BorderLayout.CENTER);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JScrollPane outer = new JScrollPane(wrapper);
        outer.setBorder(null);
        outer.setAlignmentX(Component.LEFT_ALIGNMENT);
        return outer;
    }

    private JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(F_MONO);
        table.setRowHeight(26);
        table.setShowGrid(true);
        table.setGridColor(new Color(210, 218, 235));
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(41, 98, 181));
        table.setSelectionForeground(Color.WHITE);

        JTableHeader h = table.getTableHeader();
        h.setFont(F_HEAD);
        h.setBackground(new Color(41, 98, 181));
        h.setForeground(Color.WHITE);
        h.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (sel) { setBackground(new Color(41, 98, 181)); setForeground(Color.WHITE); }
                else      { setBackground(row % 2 == 0 ? C_WHITE : C_ROW2); setForeground(new Color(20, 30, 60)); }
                setBorder(new EmptyBorder(0, 6, 0, 6));
                return this;
            }
        });
        return table;
    }

    private JPanel makeLegend() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        p.setBackground(new Color(248, 250, 255));
        p.setBorder(new CompoundBorder(new LineBorder(C_BORDER, 1), new EmptyBorder(4, 8, 4, 8)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        p.add(chip("sN = Shift to state N",         C_SHIFT,    new Color(10, 60, 160)));
        p.add(chip("rN = Reduce by rule N",         C_REDUCE,   new Color(140, 60, 0)));
        p.add(chip("acc = Accept",                  C_ACCEPT,   new Color(0, 100, 40)));
        p.add(chip("GOTO = next state after reduce",C_GOTO_CLR, new Color(70, 20, 150)));
        p.add(chip("- = Error",                     C_WHITE,    new Color(180, 185, 200)));
        return p;
    }

    private JLabel chip(String text, Color bg, Color fg) {
        JLabel l = new JLabel("  " + text + "  ");
        l.setFont(F_SMALL);
        l.setBackground(bg);
        l.setForeground(fg);
        l.setOpaque(true);
        l.setBorder(new LineBorder(new Color(190, 200, 225), 1));
        return l;
    }

    public static void main(String[] args) { new Lr0parser(); }
}