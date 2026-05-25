package basecalc;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.math.BigInteger;

public class BaseCalculatorDashboard extends JFrame {

    // ── Palette ──────────────────────────────────────────────────────────
    private static final Color C_BG_DEEP    = new Color(0x05, 0x0D, 0x1A);
    private static final Color C_BG_CARD    = new Color(0x0B, 0x14, 0x28);
    private static final Color C_BG_PANEL   = new Color(0x0F, 0x1E, 0x3A);
    private static final Color C_BG_FIELD   = new Color(0x0A, 0x16, 0x30);
    private static final Color C_BORDER     = new Color(0x1A, 0x30, 0x60);
    private static final Color C_ACCENT     = new Color(0x1E, 0x90, 0xFF);
    private static final Color C_CYAN       = new Color(0x00, 0xD4, 0xFF);
    private static final Color C_TEAL       = new Color(0x00, 0xFF, 0xCC);
    private static final Color C_TEXT       = new Color(0xE8, 0xF0, 0xFF);
    private static final Color C_TEXT_DIM   = new Color(0x70, 0x90, 0xC0);
    private static final Color C_TEXT_MUTED = new Color(0x3A, 0x50, 0x80);
    private static final Color C_RESULT_BG  = new Color(0x06, 0x12, 0x28);
    private static final Color C_ERROR      = new Color(0xFF, 0x4D, 0x6D);
    private static final Color C_BIN        = new Color(0xFF, 0x99, 0x99);
    private static final Color C_OCT        = new Color(0xFF, 0xD1, 0x66);
    private static final Color C_HEX        = new Color(0x00, 0xD4, 0xFF);

    // ── Fonts ─────────────────────────────────────────────────────────────
    private static final Font F_MONO_LG  = new Font("Consolas",     Font.BOLD,  15);
    private static final Font F_MONO_SM  = new Font("Consolas",     Font.PLAIN, 12);
    private static final Font F_LABEL    = new Font("Segoe UI",     Font.BOLD,  10);
    private static final Font F_BODY     = new Font("Segoe UI",     Font.PLAIN, 13);
    private static final Font F_TITLE    = new Font("Segoe UI",     Font.BOLD,  11);
    private static final Font F_HEADER   = new Font("Segoe UI",     Font.BOLD,  30);
    private static final Font F_SUB      = new Font("Segoe UI",     Font.PLAIN, 14);
    private static final Font F_BADGE    = new Font("Consolas",     Font.BOLD,  11);
    private static final Font F_RESULT   = new Font("Consolas",     Font.BOLD,  14);

    // ── Fields ────────────────────────────────────────────────────────────
    private final JTextField arithInput1 = styledField("e.g.  1010");
    private final JTextField arithInput2 = styledField("e.g.  0110");
    private final JTextField convInput   = styledField("Enter a number…");

    private final JComboBox<String> base1    = styledCombo(new String[]{"Binary (2)","Octal (8)","Decimal (10)","Hex (16)"});
    private final JComboBox<String> base2    = styledCombo(new String[]{"Binary (2)","Octal (8)","Decimal (10)","Hex (16)"});
    private final JComboBox<String> ops      = styledCombo(new String[]{"+","−","×","÷"});
    private final JComboBox<String> fromBase = styledCombo(new String[]{"Binary (2)","Octal (8)","Decimal (10)","Hex (16)"});
    private final JComboBox<String> toBase   = styledCombo(new String[]{"Binary (2)","Octal (8)","Decimal (10)","Hex (16)"});

    private final JPanel arithResultPanel = new JPanel();
    private final JLabel convResultLabel  = monoLabel("— awaiting conversion —", C_TEXT_MUTED, F_RESULT);
    private final JLabel allBinLabel      = monoLabel("---", C_BIN,   F_MONO_SM);
    private final JLabel allOctLabel      = monoLabel("---", C_OCT,   F_MONO_SM);
    private final JLabel allDecLabel      = monoLabel("---", C_TEAL,  F_MONO_SM);
    private final JLabel allHexLabel      = monoLabel("---", C_HEX,   F_MONO_SM);

    private final HistoryManager historyMgr  = new HistoryManager();
    private final JList<String>  historyList = new JList<>(historyMgr.getModel());

    private BigInteger lastArithResult = null;
    private String     lastConvResult  = null;

    // ══════════════════════════════════════════════════════════════════════
    public BaseCalculatorDashboard() {
        setTitle("BASE CALCULATOR DASHBOARD");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 980);
        setMinimumSize(new Dimension(900, 800));
        setLocationRelativeTo(null);
        setBackground(C_BG_DEEP);

        // Default base selections
        base1.setSelectedIndex(2);
        base2.setSelectedIndex(2);
        fromBase.setSelectedIndex(2);
        toBase.setSelectedIndex(3);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(C_BG_DEEP);
        root.setBorder(new EmptyBorder(22, 22, 22, 22));

        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildCenter(),  BorderLayout.CENTER);
        root.add(buildBottom(),  BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ── HEADER ────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BG_PANEL);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                // top glow
                GradientPaint glow = new GradientPaint(
                    getWidth()/2f, 0, new Color(0x1E,0x90,0xFF,55),
                    getWidth()/2f, getHeight(), new Color(0,0,0,0));
                g2.setPaint(glow);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(24, 30, 20, 30));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        // Badge
        JLabel badge = new JLabel("▸  NUMBASE SYSTEM v2.0  ◂", SwingConstants.CENTER);
        badge.setFont(F_BADGE);
        badge.setForeground(C_CYAN);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        badge.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(C_BORDER, 14),
            new EmptyBorder(4, 18, 4, 18)
        ));

        JLabel title = new JLabel("BASE CALCULATOR DASHBOARD", SwingConstants.CENTER);
        title.setFont(F_HEADER);
        title.setForeground(C_ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Arithmetic Engine  &  Number Base Conversion System", SwingConstants.CENTER);
        sub.setFont(F_SUB);
        sub.setForeground(C_TEXT_DIM);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        badges.setOpaque(false);
        badges.setAlignmentX(Component.CENTER_ALIGNMENT);
        badges.add(baseBadge("BIN · Base 2",  C_BIN));
        badges.add(baseBadge("OCT · Base 8",  C_OCT));
        badges.add(baseBadge("DEC · Base 10", C_TEAL));
        badges.add(baseBadge("HEX · Base 16", C_HEX));

        p.add(badge);
        p.add(Box.createVerticalStrut(10));
        p.add(title);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(12));
        p.add(badges);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(p);
        wrap.setBorder(new EmptyBorder(0, 0, 18, 0));
        return wrap;
    }

    // ── CENTER (2 engines side-by-side) ───────────────────────────────────
    private JPanel buildCenter() {
        JPanel p = new JPanel(new GridLayout(1, 2, 18, 0));
        p.setOpaque(false);
        p.add(buildCard("⬡  ARITHMETIC ENGINE",     buildArithmeticUI()));
        p.add(buildCard("⇄  BASE CONVERSION ENGINE", buildConversionUI()));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(p);
        wrap.setBorder(new EmptyBorder(0, 0, 18, 0));
        return wrap;
    }

    // ── ARITHMETIC UI ─────────────────────────────────────────────────────
    private JPanel buildArithmeticUI() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        p.add(fieldRow("INPUT 1", arithInput1, "BASE OF INPUT 1", base1));
        p.add(Box.createVerticalStrut(10));

        // Op pill
        JPanel opRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        opRow.setOpaque(false);
        JLabel opPill = new JLabel();
        opPill.setFont(new Font("Consolas", Font.BOLD, 20));
        opPill.setForeground(C_ACCENT);
        opPill.setHorizontalAlignment(SwingConstants.CENTER);
        opPill.setPreferredSize(new Dimension(60, 34));
        opPill.setOpaque(true);
        opPill.setBackground(new Color(0x1E,0x90,0xFF,30));
        opPill.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(new Color(0x1E,0x90,0xFF,100), 18),
            new EmptyBorder(2, 14, 2, 14)));
        opPill.setText((String) ops.getSelectedItem());
        ops.addActionListener(e -> opPill.setText((String) ops.getSelectedItem()));
        opRow.add(opPill);
        p.add(opRow);
        p.add(Box.createVerticalStrut(8));

        p.add(fieldSingle("OPERATION", ops));
        p.add(Box.createVerticalStrut(10));
        p.add(fieldRow("INPUT 2", arithInput2, "BASE OF INPUT 2", base2));
        p.add(Box.createVerticalStrut(14));
        p.add(buildButtonRow(
            primaryBtn("▶  Calculate",   e -> calculateArithmetic()),
            secondaryBtn("↺  Clear",     e -> clearArith()),
            ghostBtn("⎘  Copy",          e -> copyArith())
        ));
        p.add(Box.createVerticalStrut(12));
        p.add(buildArithResultBox());
        return p;
    }

    private JPanel buildArithResultBox() {
        arithResultPanel.setLayout(new GridLayout(0, 1, 4, 4));
        arithResultPanel.setOpaque(false);
        arithResultPanel.add(resultPlaceholder("— awaiting calculation —"));

        JPanel outer = new JPanel(new BorderLayout(0, 6));
        outer.setOpaque(false);
        outer.add(resultLabel("RESULT OUTPUT"), BorderLayout.NORTH);
        outer.add(wrapResultBox(arithResultPanel), BorderLayout.CENTER);
        return outer;
    }

    // ── CONVERSION UI ─────────────────────────────────────────────────────
    private JPanel buildConversionUI() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        p.add(fieldSingle("NUMBER TO CONVERT", convInput));
        p.add(Box.createVerticalStrut(10));
        p.add(fieldRow("FROM BASE", fromBase, "TO BASE", toBase));
        p.add(Box.createVerticalStrut(14));
        p.add(buildButtonRow(
            primaryBtn("▶  Convert",  e -> calculateConversion()),
            secondaryBtn("↺  Clear",  e -> clearConv()),
            ghostBtn("⎘  Copy",       e -> copyConv())
        ));
        p.add(Box.createVerticalStrut(12));

        // Main result
        JPanel mainRes = new JPanel(new BorderLayout(0, 6));
        mainRes.setOpaque(false);
        mainRes.add(resultLabel("CONVERTED VALUE"), BorderLayout.NORTH);
        convResultLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainRes.add(wrapResultBox(convResultLabel), BorderLayout.CENTER);
        p.add(mainRes);
        p.add(Box.createVerticalStrut(10));

        // All-bases preview
        JPanel allBox = new JPanel(new GridLayout(2, 2, 8, 6));
        allBox.setOpaque(false);
        allBox.add(baseRow("BIN", allBinLabel, C_BIN));
        allBox.add(baseRow("OCT", allOctLabel, C_OCT));
        allBox.add(baseRow("DEC", allDecLabel, C_TEAL));
        allBox.add(baseRow("HEX", allHexLabel, C_HEX));

        JPanel allOuter = new JPanel(new BorderLayout(0, 6));
        allOuter.setOpaque(false);
        JLabel allTitle = new JLabel("ALL BASES PREVIEW");
        allTitle.setFont(F_LABEL);
        allTitle.setForeground(C_TEXT_MUTED);
        allOuter.add(allTitle, BorderLayout.NORTH);
        allOuter.add(wrapResultBox(allBox), BorderLayout.CENTER);
        p.add(allOuter);
        return p;
    }

    // ── BOTTOM ROW ────────────────────────────────────────────────────────
    private JPanel buildBottom() {
        JPanel p = new JPanel(new GridLayout(1, 2, 18, 0));
        p.setOpaque(false);
        p.add(buildCard("ℹ  QUICK REFERENCE",       buildTipsUI()));
        p.add(buildCard("⏱  CALCULATION HISTORY",   buildHistoryUI()));
        return p;
    }

    private JPanel buildTipsUI() {
        JPanel p = new JPanel(new GridLayout(2, 2, 10, 10));
        p.setOpaque(false);
        p.add(tipCard("Binary — Base 2",  "Digits: 0, 1",        C_BIN));
        p.add(tipCard("Octal — Base 8",   "Digits: 0 – 7",       C_OCT));
        p.add(tipCard("Decimal — Base 10","Digits: 0 – 9",       C_TEAL));
        p.add(tipCard("Hexadecimal — 16", "Digits: 0–9, A–F",    C_HEX));
        return p;
    }

    private JPanel buildHistoryUI() {
        historyList.setBackground(C_BG_PANEL);
        historyList.setForeground(C_TEXT);
        historyList.setFont(F_MONO_SM);
        historyList.setSelectionBackground(new Color(0x1E,0x90,0xFF,60));
        historyList.setSelectionForeground(C_TEXT);
        historyList.setBorder(new EmptyBorder(6, 8, 6, 8));
        historyList.setFixedCellHeight(28);

        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setPreferredSize(new Dimension(0, 140));
        scroll.setBorder(new RoundedBorder(C_BORDER, 8));
        scroll.getViewport().setBackground(C_BG_PANEL);
        scroll.setBackground(C_BG_PANEL);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(new EmptyBorder(8, 0, 0, 0));
        btnRow.add(secondaryBtn("✕  Delete Selected", e -> historyMgr.removeEntry(historyList.getSelectedIndex())));
        btnRow.add(secondaryBtn("⊘  Clear All",       e -> historyMgr.clear()));

        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setOpaque(false);
        p.add(scroll,  BorderLayout.CENTER);
        p.add(btnRow,  BorderLayout.SOUTH);
        return p;
    }

    // ── LOGIC ─────────────────────────────────────────────────────────────
    private void calculateArithmetic() {
        try {
            int b1  = baseIndex(base1);
            int b2  = baseIndex(base2);
            String op = (String) ops.getSelectedItem();
            BigInteger v1 = new BigInteger(arithInput1.getText().trim(), b1);
            BigInteger v2 = new BigInteger(arithInput2.getText().trim(), b2);
            BigInteger res;
            switch (op) {
                case "+"  -> res = v1.add(v2);
                case "−"  -> res = v1.subtract(v2);
                case "×"  -> res = v1.multiply(v2);
                case "÷"  -> { if (v2.equals(BigInteger.ZERO)) throw new ArithmeticException("div0"); res = v1.divide(v2); }
                default   -> res = BigInteger.ZERO;
            }
            lastArithResult = res;
            arithResultPanel.removeAll();
            arithResultPanel.setLayout(new GridLayout(2, 2, 8, 6));
            arithResultPanel.add(baseRow("DEC", monoLabel(res.toString(10),                   C_TEAL, F_MONO_SM), C_TEAL));
            arithResultPanel.add(baseRow("BIN", monoLabel(res.toString(2),                    C_BIN,  F_MONO_SM), C_BIN));
            arithResultPanel.add(baseRow("OCT", monoLabel(res.toString(8),                    C_OCT,  F_MONO_SM), C_OCT));
            arithResultPanel.add(baseRow("HEX", monoLabel(res.toString(16).toUpperCase(),     C_HEX,  F_MONO_SM), C_HEX));
            arithResultPanel.revalidate();
            arithResultPanel.repaint();
            historyMgr.addHistory(arithInput1.getText() + " " + op + " " + arithInput2.getText(), res.toString(10));
        } catch (ArithmeticException ae) {
            showArithError("⚠  Division by zero");
        } catch (Exception e) {
            showArithError("⚠  Invalid input — check digits match base");
        }
    }

    private void showArithError(String msg) {
        lastArithResult = null;
        arithResultPanel.removeAll();
        arithResultPanel.setLayout(new GridLayout(1,1));
        JLabel err = new JLabel(msg, SwingConstants.CENTER);
        err.setFont(F_BODY);
        err.setForeground(C_ERROR);
        arithResultPanel.add(err);
        arithResultPanel.revalidate();
        arithResultPanel.repaint();
    }

    private void clearArith() {
        arithInput1.setText("");
        arithInput2.setText("");
        lastArithResult = null;
        arithResultPanel.removeAll();
        arithResultPanel.setLayout(new GridLayout(1,1));
        arithResultPanel.add(resultPlaceholder("— awaiting calculation —"));
        arithResultPanel.revalidate();
        arithResultPanel.repaint();
    }

    private void calculateConversion() {
        try {
            int from = baseIndex(fromBase);
            int to   = baseIndex(toBase);
            BigInteger dec = new BigInteger(convInput.getText().trim(), from);
            String res = dec.toString(to).toUpperCase();
            lastConvResult = res;
            convResultLabel.setText(res);
            convResultLabel.setForeground(C_TEAL);
            allBinLabel.setText(dec.toString(2));
            allOctLabel.setText(dec.toString(8));
            allDecLabel.setText(dec.toString(10));
            allHexLabel.setText(dec.toString(16).toUpperCase());
            historyMgr.addHistory("Conv " + convInput.getText() + " (b" + from + ")", res);
        } catch (Exception e) {
            lastConvResult = null;
            convResultLabel.setText("⚠  Invalid input — check digits match base");
            convResultLabel.setForeground(C_ERROR);
            allBinLabel.setText("---");
            allOctLabel.setText("---");
            allDecLabel.setText("---");
            allHexLabel.setText("---");
        }
    }

    private void clearConv() {
        convInput.setText("");
        lastConvResult = null;
        convResultLabel.setText("— awaiting conversion —");
        convResultLabel.setForeground(C_TEXT_MUTED);
        allBinLabel.setText("---"); allOctLabel.setText("---");
        allDecLabel.setText("---"); allHexLabel.setText("---");
    }

    private void copyArith() {
        if (lastArithResult != null) copy(lastArithResult.toString(10));
    }
    private void copyConv() {
        if (lastConvResult != null) copy(lastConvResult);
    }
    private void copy(String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard()
            .setContents(new StringSelection(text), null);
        JOptionPane optionPane = new JOptionPane("Copied: " + text,
            JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = optionPane.createDialog(this, "Copied");
        dialog.getContentPane().setBackground(C_BG_CARD);
        dialog.setVisible(true);
    }

    // ── HELPER: base index → int ──────────────────────────────────────────
    private int baseIndex(JComboBox<String> cb) {
        return switch (cb.getSelectedIndex()) {
            case 0 -> 2;
            case 1 -> 8;
            case 2 -> 10;
            case 3 -> 16;
            default -> 10;
        };
    }

    // ══════════════════════════════════════════════════════════════════════
    // UI FACTORY METHODS
    // ══════════════════════════════════════════════════════════════════════

    /** Rounded card wrapper */
    private JPanel buildCard(String title, JPanel content) {
        JPanel card = new JPanel(new BorderLayout(0, 14)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(C_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 16, 16));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(F_TITLE);
        titleLabel.setForeground(C_CYAN);
        titleLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER),
            new EmptyBorder(0, 0, 10, 0)));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(content,    BorderLayout.CENTER);
        return card;
    }

    /** Two-column field row */
    private JPanel fieldRow(String l1, JComponent c1, String l2, JComponent c2) {
        JPanel p = new JPanel(new GridLayout(1, 2, 12, 0));
        p.setOpaque(false);
        p.add(labeledField(l1, c1));
        p.add(labeledField(l2, c2));
        return p;
    }

    /** Single field with label */
    private JPanel fieldSingle(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(F_LABEL);
        lbl.setForeground(C_TEXT_DIM);
        p.add(lbl,  BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JPanel labeledField(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(F_LABEL);
        lbl.setForeground(C_TEXT_DIM);
        p.add(lbl,  BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    /** 3-button row */
    private JPanel buildButtonRow(JButton b1, JButton b2, JButton b3) {
        JPanel p = new JPanel(new GridLayout(1, 3, 8, 0));
        p.setOpaque(false);
        p.add(b1); p.add(b2); p.add(b3);
        return p;
    }

    /** Base row (tag + value) */
    private JPanel baseRow(String tag, JLabel value, Color tagColor) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JLabel t = new JLabel(tag);
        t.setFont(new Font("Consolas", Font.BOLD, 9));
        t.setForeground(C_TEXT_MUTED);
        t.setPreferredSize(new Dimension(28, 16));
        p.add(t);
        p.add(value);
        return p;
    }

    /** Result section label */
    private JLabel resultLabel(String text) {
        JLabel l = new JLabel("● " + text);
        l.setFont(F_LABEL);
        l.setForeground(C_ACCENT);
        return l;
    }

    /** Placeholder italic label */
    private JLabel resultPlaceholder(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        l.setForeground(C_TEXT_MUTED);
        return l;
    }

    /** Wrap content in a dark rounded result box */
    private JPanel wrapResultBox(JComponent content) {
        JPanel box = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_RESULT_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(C_ACCENT);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setBorder(new EmptyBorder(12, 14, 12, 14));
        box.add(content, BorderLayout.CENTER);
        return box;
    }

    /** Tip card */
    private JPanel tipCard(String name, String desc, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BG_PANEL);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(C_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 12, 10, 12));
        JLabel n = new JLabel(name);
        n.setFont(new Font("Consolas", Font.BOLD, 12));
        n.setForeground(accent);
        JLabel d = new JLabel(desc);
        d.setFont(F_BODY);
        d.setForeground(C_TEXT_DIM);
        p.add(n, BorderLayout.NORTH);
        p.add(d, BorderLayout.CENTER);
        return p;
    }

    /** Header base badge */
    private JLabel baseBadge(String text, Color color) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = new Color(color.getRed(), color.getGreen(), color.getBlue(), 22);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                Color border = new Color(color.getRed(), color.getGreen(), color.getBlue(), 120);
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(F_BADGE);
        l.setForeground(color);
        l.setOpaque(false);
        l.setBorder(new EmptyBorder(5, 14, 5, 14));
        return l;
    }

    // ── STYLED INPUT FACTORY ──────────────────────────────────────────────
    private static JTextField styledField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BG_FIELD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setBackground(C_BG_FIELD);
        tf.setForeground(C_TEXT);
        tf.setCaretColor(C_ACCENT);
        tf.setFont(F_MONO_LG);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(C_BORDER, 8),
            new EmptyBorder(8, 12, 8, 12)));
        tf.putClientProperty("placeholder", placeholder);
        return tf;
    }

    private static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(C_BG_FIELD);
        cb.setForeground(C_TEXT);
        cb.setFont(F_BODY);
        cb.setBorder(new RoundedBorder(C_BORDER, 8));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                super.getListCellRendererComponent(l, v, i, sel, foc);
                setBackground(sel ? new Color(0x1E,0x90,0xFF,80) : C_BG_PANEL);
                setForeground(C_TEXT);
                setBorder(new EmptyBorder(6, 12, 6, 12));
                return this;
            }
        });
        cb.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton b = new JButton("▾");
                b.setBackground(C_BG_PANEL);
                b.setForeground(C_TEXT_DIM);
                b.setBorder(new EmptyBorder(0, 6, 0, 6));
                b.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                return b;
            }
        });
        return cb;
    }

    // ── BUTTON FACTORY ────────────────────────────────────────────────────
    private JButton primaryBtn(String text, ActionListener al) {
        JButton b = roundedBtn(text, new Color(0x15,0x65,0xC0), C_TEXT, C_ACCENT);
        b.addActionListener(al);
        return b;
    }
    private JButton secondaryBtn(String text, ActionListener al) {
        JButton b = roundedBtn(text, C_BG_PANEL, C_TEXT_DIM, C_BORDER);
        b.addActionListener(al);
        return b;
    }
    private JButton ghostBtn(String text, ActionListener al) {
        JButton b = roundedBtn(text, new Color(0x00,0xD4,0xFF,20), C_CYAN, new Color(0x00,0xD4,0xFF,80));
        b.addActionListener(al);
        return b;
    }

    private JButton roundedBtn(String text, Color bg, Color fg, Color border) {
        JButton b = new JButton(text) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fillColor = hovered
                    ? bg.brighter()
                    : bg;
                g2.setColor(fillColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (hovered) {
                    g2.setColor(new Color(255,255,255,18));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setForeground(fg);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 12, 9, 12));
        return b;
    }

    // ── LABEL FACTORY ─────────────────────────────────────────────────────
    private static JLabel monoLabel(String text, Color color, Font font) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    // ══════════════════════════════════════════════════════════════════════
    // RoundedBorder helper
    // ══════════════════════════════════════════════════════════════════════
    static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int   radius;
        RoundedBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, w-1, h-1, radius, radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(4,8,4,8); }
        @Override public Insets getBorderInsets(Component c, Insets i) { i.set(4,8,4,8); return i; }
    }

    // ══════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new BaseCalculatorDashboard().setVisible(true);
        });
    }
}