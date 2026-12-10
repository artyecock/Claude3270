package com.tn3270.ui.dialogs;

import static com.tn3270.constants.ProtocolConstants.AID_ATTN;
import static com.tn3270.constants.ProtocolConstants.AID_CLEAR;
import static com.tn3270.constants.ProtocolConstants.AID_ENTER;
import static com.tn3270.constants.ProtocolConstants.AID_PA1;
import static com.tn3270.constants.ProtocolConstants.AID_PA2;
import static com.tn3270.constants.ProtocolConstants.AID_PA3;
import static com.tn3270.constants.ProtocolConstants.AID_PF1;
import static com.tn3270.constants.ProtocolConstants.AID_PF2;
import static com.tn3270.constants.ProtocolConstants.AID_PF3;
import static com.tn3270.constants.ProtocolConstants.AID_PF4;
import static com.tn3270.constants.ProtocolConstants.AID_PF5;
import static com.tn3270.constants.ProtocolConstants.AID_PF6;
import static com.tn3270.constants.ProtocolConstants.AID_PF7;
import static com.tn3270.constants.ProtocolConstants.AID_PF8;
import static com.tn3270.constants.ProtocolConstants.AID_PF9;
import static com.tn3270.constants.ProtocolConstants.AID_PF10;
import static com.tn3270.constants.ProtocolConstants.AID_PF11;
import static com.tn3270.constants.ProtocolConstants.AID_PF12;
import static com.tn3270.constants.ProtocolConstants.AID_PF13;
import static com.tn3270.constants.ProtocolConstants.AID_PF14;
import static com.tn3270.constants.ProtocolConstants.AID_PF15;
import static com.tn3270.constants.ProtocolConstants.AID_PF16;
import static com.tn3270.constants.ProtocolConstants.AID_PF17;
import static com.tn3270.constants.ProtocolConstants.AID_PF18;
import static com.tn3270.constants.ProtocolConstants.AID_PF19;
import static com.tn3270.constants.ProtocolConstants.AID_PF20;
import static com.tn3270.constants.ProtocolConstants.AID_PF21;
import static com.tn3270.constants.ProtocolConstants.AID_PF22;
import static com.tn3270.constants.ProtocolConstants.AID_PF23;
import static com.tn3270.constants.ProtocolConstants.AID_PF24;
import static com.tn3270.constants.ProtocolConstants.AID_SYSREQ;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

import com.tn3270.TN3270Session;
import com.tn3270.TN3270Session.KeyMapping;

public class KeyboardSettingsDialog extends JDialog {

    // -----------------------------------------------------------------------
    // Colour palette — matches Tab 1 key groups
    // -----------------------------------------------------------------------
    private static final Color C_PF_BG     = new Color(216, 232, 248);
    private static final Color C_PF_BORDER = new Color(100, 148, 196);
    private static final Color C_PF_FG     = new Color(10, 48, 96);

    private static final Color C_PA_BG     = new Color(252, 232, 200);
    private static final Color C_PA_BORDER = new Color(200, 160, 80);
    private static final Color C_PA_FG     = new Color(90, 56, 0);

    private static final Color C_ENTER_BG     = new Color(208, 240, 216);
    private static final Color C_ENTER_BORDER = new Color(80, 160, 96);
    private static final Color C_ENTER_FG     = new Color(10, 56, 24);

    private static final Color C_CLEAR_BG     = new Color(248, 216, 216);
    private static final Color C_CLEAR_BORDER = new Color(192, 80, 80);
    private static final Color C_CLEAR_FG     = new Color(90, 0, 0);

    private static final Color C_EDIT_BG     = new Color(232, 216, 248);
    private static final Color C_EDIT_BORDER = new Color(153, 96, 204);
    private static final Color C_EDIT_FG     = new Color(58, 0, 112);

    private static final Color C_FIELD_BG     = new Color(255, 240, 204);
    private static final Color C_FIELD_BORDER = new Color(200, 168, 64);
    private static final Color C_FIELD_FG     = new Color(74, 48, 0);

    private static final Color C_NAV_BG     = new Color(224, 224, 224);
    private static final Color C_NAV_BORDER = new Color(153, 153, 153);
    private static final Color C_NAV_FG     = new Color(51, 51, 51);

    private static final Color C_ATTN_BG     = new Color(255, 240, 204);
    private static final Color C_ATTN_BORDER = new Color(200, 168, 64);
    private static final Color C_ATTN_FG     = new Color(74, 48, 0);

    // PC keyboard colours (Tab 2)
    private static final Color C_DIGIT_BG     = new Color(255, 240, 204);
    private static final Color C_DIGIT_BORDER = new Color(200, 168, 64);
    private static final Color C_DIGIT_FG     = new Color(74, 48, 0);

    private static final Color C_SYMBOL_BG     = C_PF_BG;
    private static final Color C_SYMBOL_BORDER = C_PF_BORDER;
    private static final Color C_SYMBOL_FG     = C_PF_FG;

    private static final Color C_LETTER_BG     = C_NAV_BG;
    private static final Color C_LETTER_BORDER = C_NAV_BORDER;
    private static final Color C_LETTER_FG     = C_NAV_FG;

    private static final Color C_SHIFT_BG     = C_EDIT_BG;
    private static final Color C_SHIFT_BORDER = C_EDIT_BORDER;
    private static final Color C_SHIFT_FG     = C_EDIT_FG;

    private static final Color C_MAPPED = new Color(0, 176, 80);

    // -----------------------------------------------------------------------
    // State
    // -----------------------------------------------------------------------
    private final TN3270Session session;
    private final Map<Integer, KeyMapping> tempKeyMap;
    private final Map<Integer, KeyMapping> tempAltKeyMap;
    private final Map<Character, Character> tempCharMap;
    private final JLabel statusLabel;

    // Tab 1
    private final List<FuncButton> funcButtons = new ArrayList<>();
    private JPanel panel3270;

    // Tab 2
    private boolean shiftPCActive = false;
    private boolean altPCActive = false;
    private final List<PCCharButton> pcButtons = new ArrayList<>();
    private JPanel panelPC;
    private JTextField tfFrom;
    private JTextField tfTo;

    private Border defaultBorder;
    private Color defaultBg;
    private boolean stylesCaptured = false;

    private static final int KW = 68;
    private static final int KH = 52;

    private static final int[] PF_AIDS = {
        AID_PF1,  AID_PF2,  AID_PF3,  AID_PF4,  AID_PF5,  AID_PF6,
        AID_PF7,  AID_PF8,  AID_PF9,  AID_PF10, AID_PF11, AID_PF12,
        AID_PF13, AID_PF14, AID_PF15, AID_PF16, AID_PF17, AID_PF18,
        AID_PF19, AID_PF20, AID_PF21, AID_PF22, AID_PF23, AID_PF24
    };

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------
    public KeyboardSettingsDialog(Frame owner, TN3270Session session) {
        super(owner, "Keyboard Remapping", true);
        this.session = session;
        this.tempKeyMap    = new HashMap<>(session.getKeyMap());
        this.tempAltKeyMap = new HashMap<>(session.getAltKeyMap());
        this.tempCharMap   = new HashMap<>(session.getInputCharMap());

        setLayout(new BorderLayout());

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(new Color(45, 45, 48));
        JLabel title = new JLabel("Configure your keyboard interaction.");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.add(title);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Map 3270 Functions", null, create3270Panel(),
                "Assign physical keys to 3270 functions");
        tabs.addTab("2. Translate PC Characters", null, createPCPanel(),
                "Change what specific characters type");
        add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(new EmptyBorder(8, 10, 8, 10));
        statusLabel = new JLabel("\u25A0 Green border = mapped / translated.");
        statusLabel.setForeground(Color.DARK_GRAY);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton saveBtn   = new JButton("Save & Close");
        JButton cancelBtn = new JButton("Cancel");
        JButton resetBtn  = new JButton("Reset Defaults");
        resetBtn.setForeground(new Color(160, 0, 0));

        saveBtn.addActionListener(e -> {
            session.getKeyMap().clear();
            session.getKeyMap().putAll(tempKeyMap);
            session.getAltKeyMap().clear();
            session.getAltKeyMap().putAll(tempAltKeyMap);
            session.getInputCharMap().clear();
            session.getInputCharMap().putAll(tempCharMap);
            session.saveKeyMappings();
            dispose();
        });
        cancelBtn.addActionListener(e -> dispose());
        resetBtn.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Reset all mappings to defaults?",
                    "Confirm Reset", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                tempKeyMap.clear();
                tempAltKeyMap.clear();
                tempCharMap.clear();
                statusLabel.setText("Cleared. Re-open to reload defaults.");
                refreshFuncVisuals();
                refreshPCVisuals();
            }
        });

        btnPanel.add(resetBtn);
        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        footer.add(statusLabel, BorderLayout.WEST);
        footer.add(btnPanel, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        pack();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(getWidth() + 20,  screen.width  - 50),
                Math.min(getHeight() + 20, screen.height - 50));
        setLocationRelativeTo(owner);

        javax.swing.SwingUtilities.invokeLater(() -> {
            refreshFuncVisuals();
            refreshPCVisuals();
        });
    }

    // =======================================================================
    // TAB 1 — 3270 function grid
    // =======================================================================
    private JScrollPane create3270Panel() {
        panel3270 = new JPanel();
        panel3270.setLayout(new BoxLayout(panel3270, BoxLayout.Y_AXIS));
        panel3270.setBackground(new Color(220, 225, 230));
        panel3270.setBorder(new EmptyBorder(12, 14, 12, 14));

        // ── PF1–12 ──
        panel3270.add(sectionLabel("Program Function Keys — Row 1  (PF1–PF12)"));
        JPanel pfRow1 = evenRow(12);
        for (int i = 1; i <= 12; i++)
            pfRow1.add(addFuncBtn("PF" + i, PF_AIDS[i - 1], C_PF_BG, C_PF_BORDER, C_PF_FG));
        panel3270.add(pfRow1);
        panel3270.add(rowGap());

        // ── PF13–24 ──
        panel3270.add(sectionLabel("Program Function Keys — Row 2  (PF13–PF24)"));
        JPanel pfRow2 = evenRow(12);
        for (int i = 13; i <= 24; i++)
            pfRow2.add(addFuncBtn("PF" + i, PF_AIDS[i - 1], C_PF_BG, C_PF_BORDER, C_PF_FG));
        panel3270.add(pfRow2);
        panel3270.add(rowGap());

        // ── Control & Attention ──
        panel3270.add(sectionLabel("Control & Attention"));
        JPanel ctrlRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        ctrlRow.setOpaque(false);
        ctrlRow.add(addFuncBtn("Enter",   AID_ENTER,  C_ENTER_BG, C_ENTER_BORDER, C_ENTER_FG));
        ctrlRow.add(addFuncBtn("Clear",   AID_CLEAR,  C_CLEAR_BG, C_CLEAR_BORDER, C_CLEAR_FG));
        ctrlRow.add(addFuncBtn("PA1",     AID_PA1,    C_PA_BG,    C_PA_BORDER,    C_PA_FG));
        ctrlRow.add(addFuncBtn("PA2",     AID_PA2,    C_PA_BG,    C_PA_BORDER,    C_PA_FG));
        ctrlRow.add(addFuncBtn("PA3",     AID_PA3,    C_PA_BG,    C_PA_BORDER,    C_PA_FG));
        ctrlRow.add(addFuncBtn("Attn",    AID_ATTN,   C_ATTN_BG,  C_ATTN_BORDER,  C_ATTN_FG));
        ctrlRow.add(addFuncBtn("SysReq",  AID_SYSREQ, C_ATTN_BG,  C_ATTN_BORDER,  C_ATTN_FG));
        ctrlRow.add(addFuncBtn("Reset",   0,          C_NAV_BG,   C_NAV_BORDER,   C_NAV_FG));
        panel3270.add(ctrlRow);
        panel3270.add(rowGap());

        // ── Editing ──
        panel3270.add(sectionLabel("Editing"));
        JPanel editRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        editRow.setOpaque(false);
        editRow.add(addFuncBtn("Insert",   0, C_EDIT_BG,  C_EDIT_BORDER,  C_EDIT_FG));
        editRow.add(addFuncBtn("Delete",   0, C_EDIT_BG,  C_EDIT_BORDER,  C_EDIT_FG));
        editRow.add(addFuncBtn("EraseEOF", 0, C_EDIT_BG,  C_EDIT_BORDER,  C_EDIT_FG));
        editRow.add(addFuncBtn("DUP",      0, C_FIELD_BG, C_FIELD_BORDER, C_FIELD_FG));
        editRow.add(addFuncBtn("FM",       0, C_FIELD_BG, C_FIELD_BORDER, C_FIELD_FG));
        panel3270.add(editRow);
        panel3270.add(rowGap());

        // ── Navigation ──
        panel3270.add(sectionLabel("Navigation"));
        JPanel navRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        navRow.setOpaque(false);
        navRow.add(addFuncBtn("Tab",     0,         C_NAV_BG, C_NAV_BORDER, C_NAV_FG));
        navRow.add(addFuncBtn("BackTab", 0,         C_NAV_BG, C_NAV_BORDER, C_NAV_FG));
        navRow.add(addFuncBtn("Newline", AID_ENTER, C_ENTER_BG, C_ENTER_BORDER, C_ENTER_FG));
        panel3270.add(navRow);

        panel3270.add(Box.createVerticalStrut(8));
        JLabel hint = new JLabel(
            "<html><i>Click any key to assign a physical keystroke. " +
            "Green outline = custom mapping active. \u2014 = using system default.</i></html>");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(new Color(90, 90, 90));
        panel3270.add(hint);

        return new JScrollPane(panel3270);
    }

    private JButton addFuncBtn(String label, int aidCode,
                               Color bg, Color border, Color fg) {
        JButton btn = makeStyledBtn(label, bg, border, fg, KW, KH);
        btn.putClientProperty("funcLabel", label);
        btn.putClientProperty("aidCode",   aidCode);
        btn.addActionListener(e -> {
            KeyCaptureDialog cap = new KeyCaptureDialog(
                    this, "Press physical key for  \u2039" + label + "\u203A", false);
            cap.setVisible(true);
            if (cap.cleared) {
                removeFuncMapping(label, aidCode);
                refreshFuncVisuals();
                statusLabel.setText("Cleared mapping for " + label);
            } else if (cap.capturedKeyCode != -1) {
                KeyMapping km = buildFuncMapping(label, aidCode);
                tempKeyMap.put(cap.capturedKeyCode, km);
                refreshFuncVisuals();
                statusLabel.setText(label + " \u2192 " + KeyEvent.getKeyText(cap.capturedKeyCode));
            }
        });
        funcButtons.add(new FuncButton(btn, label, aidCode));
        return btn;
    }

    private KeyMapping buildFuncMapping(String label, int aidCode) {
        switch (label) {
            case "Reset":    return new KeyMapping(0, "RESET");
            case "EraseEOF": return new KeyMapping(0, "EraseEOF");
            case "Insert":   return new KeyMapping(0, "INSERT");
            case "Delete":   return new KeyMapping(0, "DELETE");
            case "BackTab":  return new KeyMapping(0, "BACKTAB");
            case "Tab":      return new KeyMapping(0, "TAB");
            case "Newline":  return new KeyMapping(AID_ENTER, "NEWLINE");
            case "DUP":      return new KeyMapping(0, "DUP");
            case "FM":       return new KeyMapping(0, "FM");
            default:         return new KeyMapping(aidCode, label);
        }
    }

    private void removeFuncMapping(String label, int aidCode) {
        String desc = buildFuncMapping(label, aidCode).description;
        tempKeyMap.entrySet().removeIf(en -> {
            KeyMapping km = en.getValue();
            if (desc != null && desc.equalsIgnoreCase(km.description)) return true;
            if (km.aid != null && km.aid == aidCode && aidCode != 0) return true;
            return false;
        });
    }

    private void refreshFuncVisuals() {
        for (FuncButton fb : funcButtons) {
            String label = fb.label;
            int aidCode  = fb.aidCode;
            String mappedTo = null;

            String expectedDesc = buildFuncMapping(label, aidCode).description;
            for (Map.Entry<Integer, KeyMapping> en : tempKeyMap.entrySet()) {
                KeyMapping km = en.getValue();
                boolean byDesc = expectedDesc != null &&
                        expectedDesc.equalsIgnoreCase(km.description);
                boolean byAid  = km.aid != null && km.aid == aidCode && aidCode != 0;
                if (byDesc || byAid) {
                    mappedTo = KeyEvent.getKeyText(en.getKey());
                    break;
                }
            }

            boolean mapped = mappedTo != null;
            String top = label;
            String sub = mapped ? mappedTo : "\u2014";
            applyFuncStyle(fb.btn, top, sub, mapped);
        }
    }

    private void applyFuncStyle(JButton btn, String top, String sub, boolean mapped) {
        btn.setText("<html><center><b>" + top + "</b><br><small>"
                + (mapped ? "<font color='#004020'>" + sub + "</font>" : "<font color='#777'>" + sub + "</font>")
                + "</small></center></html>");
        if (mapped) {
            btn.setBorder(BorderFactory.createLineBorder(C_MAPPED, 3));
        } else {
            if (defaultBorder != null) btn.setBorder(defaultBorder);
        }
    }

    // =======================================================================
    // TAB 2 — PC character translation with colours
    // =======================================================================
    private JScrollPane createPCPanel() {
        panelPC = new JPanel();
        panelPC.setLayout(new BoxLayout(panelPC, BoxLayout.Y_AXIS));
        panelPC.setBackground(new Color(230, 232, 238));
        panelPC.setBorder(new EmptyBorder(12, 14, 10, 14));

        // ── Inline translate bar ──
        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));
        bar.setBackground(new Color(200, 205, 214));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(170, 178, 192)),
                new EmptyBorder(6, 10, 6, 10)));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        bar.add(new JLabel("When I type: "));
        tfFrom = new JTextField(3);
        tfFrom.setFont(new Font("Monospaced", Font.BOLD, 15));
        tfFrom.setMaximumSize(new Dimension(42, 30));
        bar.add(tfFrom);

        bar.add(Box.createHorizontalStrut(6));
        bar.add(new JLabel("\u2192  send instead: "));
        tfTo = new JTextField(3);
        tfTo.setFont(new Font("Monospaced", Font.BOLD, 15));
        tfTo.setMaximumSize(new Dimension(42, 30));
        bar.add(tfTo);

        // Symbol picker with guiding labels
        bar.add(Box.createHorizontalStrut(4));
        JLabel orPickLabel = new JLabel("or click here \u2192");
        orPickLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        orPickLabel.setForeground(new Color(80, 80, 90));
        bar.add(orPickLabel);

        JButton pickBtn = new JButton("Pick Symbol\u2026");
        pickBtn.setToolTipText("Choose a character not on your keyboard (e.g. \u00AC \u00A2 \u00A6)");
        pickBtn.setMargin(new Insets(2, 6, 2, 6));
        pickBtn.addActionListener(e -> {
            SpecialCharPalette palette = new SpecialCharPalette(this);
            palette.setVisible(true);
            String picked = palette.getSelected();
            if (picked != null && !picked.isEmpty()) {
                tfTo.setText(picked);
            }
        });
        bar.add(pickBtn);

        JLabel thenLabel = new JLabel("\u2192 then");
        thenLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        thenLabel.setForeground(new Color(80, 80, 90));
        bar.add(Box.createHorizontalStrut(4));
        bar.add(thenLabel);

        bar.add(Box.createHorizontalStrut(6));
        JButton applyBtn = new JButton("Apply");
        applyBtn.addActionListener(e -> applyInlineTranslation());
        bar.add(applyBtn);

        bar.add(Box.createHorizontalStrut(4));
        JButton clearBarBtn = new JButton("Clear");
        clearBarBtn.setForeground(new Color(160, 0, 0));
        clearBarBtn.addActionListener(e -> clearInlineTranslation());
        bar.add(clearBarBtn);

        panelPC.add(bar);
        panelPC.add(rowGap());

        // ── Shift / Alt toggles ──
        JPanel toggleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        toggleRow.setOpaque(false);

        JToggleButton shiftToggle = new JToggleButton("\u21E7 Shift");
        styleToggleBtn(shiftToggle, C_SHIFT_BG, C_SHIFT_BORDER, C_SHIFT_FG);
        shiftToggle.addActionListener(e -> {
            shiftPCActive = shiftToggle.isSelected();
            refreshPCVisuals();
        });
        toggleRow.add(shiftToggle);

        JToggleButton altToggle = new JToggleButton("Alt / \u2325");
        styleToggleBtn(altToggle, C_EDIT_BG, C_EDIT_BORDER, C_EDIT_FG);
        altToggle.addActionListener(e -> {
            altPCActive = altToggle.isSelected();
            refreshPCVisuals();
        });
        toggleRow.add(altToggle);

        JLabel toggleHint = new JLabel(
                "  <html><i>Toggle to map shifted or Alt+key combinations.</i></html>");
        toggleHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        toggleHint.setForeground(new Color(90, 90, 90));
        toggleRow.add(toggleHint);
        panelPC.add(toggleRow);
        panelPC.add(rowGap());

        // ── Keyboard rows ──
        panelPC.add(sectionLabel("Number Row"));
        String[] r1n = { "`","1","2","3","4","5","6","7","8","9","0","-","=" };
        String[] r1s = { "~","!","@","#","$","%","^","&","*","(",")","+","_" };
        Color[] r1bg = {
            C_SYMBOL_BG, C_DIGIT_BG, C_DIGIT_BG, C_DIGIT_BG, C_DIGIT_BG,
            C_DIGIT_BG,  C_DIGIT_BG, C_DIGIT_BG, C_DIGIT_BG, C_DIGIT_BG,
            C_DIGIT_BG,  C_SYMBOL_BG, C_SYMBOL_BG
        };
        Color[] r1bo = {
            C_SYMBOL_BORDER, C_DIGIT_BORDER, C_DIGIT_BORDER, C_DIGIT_BORDER, C_DIGIT_BORDER,
            C_DIGIT_BORDER,  C_DIGIT_BORDER, C_DIGIT_BORDER, C_DIGIT_BORDER, C_DIGIT_BORDER,
            C_DIGIT_BORDER,  C_SYMBOL_BORDER, C_SYMBOL_BORDER
        };
        Color[] r1fg = {
            C_SYMBOL_FG, C_DIGIT_FG, C_DIGIT_FG, C_DIGIT_FG, C_DIGIT_FG,
            C_DIGIT_FG,  C_DIGIT_FG, C_DIGIT_FG, C_DIGIT_FG, C_DIGIT_FG,
            C_DIGIT_FG,  C_SYMBOL_FG, C_SYMBOL_FG
        };
        panelPC.add(pcRow(r1n, r1s, r1bg, r1bo, r1fg));
        panelPC.add(rowGap());

        panelPC.add(sectionLabel("Top Letter Row"));
        String[] r2n = { "q","w","e","r","t","y","u","i","o","p","[","]","\\" };
        String[] r2s = { "Q","W","E","R","T","Y","U","I","O","P","{","}","|" };
        Color[] r2bg = { C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,
                         C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,
                         C_SYMBOL_BG,C_SYMBOL_BG,C_SYMBOL_BG };
        Color[] r2bo = { C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,
                         C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,
                         C_SYMBOL_BORDER,C_SYMBOL_BORDER,C_SYMBOL_BORDER };
        Color[] r2fg = { C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,
                         C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,
                         C_SYMBOL_FG,C_SYMBOL_FG,C_SYMBOL_FG };
        panelPC.add(pcRow(r2n, r2s, r2bg, r2bo, r2fg));
        panelPC.add(rowGap());

        panelPC.add(sectionLabel("Home Row"));
        String[] r3n = { "a","s","d","f","g","h","j","k","l",";","'" };
        String[] r3s = { "A","S","D","F","G","H","J","K","L",":","\"" };
        Color[] r3bg = { C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,
                         C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,
                         C_SYMBOL_BG,C_SYMBOL_BG };
        Color[] r3bo = { C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,
                         C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,
                         C_SYMBOL_BORDER,C_SYMBOL_BORDER };
        Color[] r3fg = { C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,
                         C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,
                         C_SYMBOL_FG,C_SYMBOL_FG };
        panelPC.add(pcRow(r3n, r3s, r3bg, r3bo, r3fg));
        panelPC.add(rowGap());

        panelPC.add(sectionLabel("Bottom Row"));
        String[] r4n = { "z","x","c","v","b","n","m",",",".","/","Space" };
        String[] r4s = { "Z","X","C","V","B","N","M","<",">","?","Space" };
        Color[] r4bg = { C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,C_LETTER_BG,
                         C_LETTER_BG,C_LETTER_BG,C_SYMBOL_BG,C_SYMBOL_BG,C_SYMBOL_BG,C_LETTER_BG };
        Color[] r4bo = { C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,C_LETTER_BORDER,
                         C_LETTER_BORDER,C_LETTER_BORDER,C_SYMBOL_BORDER,C_SYMBOL_BORDER,C_SYMBOL_BORDER,C_LETTER_BORDER };
        Color[] r4fg = { C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,C_LETTER_FG,
                         C_LETTER_FG,C_LETTER_FG,C_SYMBOL_FG,C_SYMBOL_FG,C_SYMBOL_FG,C_LETTER_FG };
        panelPC.add(pcRow(r4n, r4s, r4bg, r4bo, r4fg));

        panelPC.add(Box.createVerticalStrut(8));
        JLabel hint2 = new JLabel(
            "<html><i>Alt mappings are stored separately — toggle Alt above to view/edit them. " +
            "Ctrl and \u2318 are reserved for emulator shortcuts.</i></html>");
        hint2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint2.setForeground(new Color(90, 90, 90));
        panelPC.add(hint2);

        return new JScrollPane(panelPC);
    }

    private JPanel pcRow(String[] normal, String[] shifted,
                         Color[] bg, Color[] border, Color[] fg) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        row.setOpaque(false);
        for (int i = 0; i < normal.length; i++) {
            final String n = normal[i];
            final String s = shifted[i];
            int btnW = "Space".equals(n) ? KW * 3 : KW;
            JButton btn = makeStyledBtn(n, bg[i], border[i], fg[i], btnW, KH);
            btn.putClientProperty("normal",  n);
            btn.putClientProperty("shifted", s);
            btn.addActionListener(e -> handlePCKeyClick(btn));
            pcButtons.add(new PCCharButton(btn, n, s, bg[i], border[i], fg[i]));
            row.add(btn);
        }
        return row;
    }

    private void handlePCKeyClick(JButton btn) {
        String src = shiftPCActive
                ? (String) btn.getClientProperty("shifted")
                : (String) btn.getClientProperty("normal");
        // Populate the inline bar for quick editing
        tfFrom.setText("Space".equals(src) ? " " : src);
        tfTo.setText("");
        tfFrom.requestFocusInWindow();
    }

    private void applyInlineTranslation() {
        String fromStr = tfFrom.getText();
        String toStr   = tfTo.getText();
        if (fromStr.isEmpty() || toStr.isEmpty()) {
            statusLabel.setText("Fill in both fields first.");
            return;
        }
        char from = fromStr.charAt(0);
        char to   = toStr.charAt(0);
        if (altPCActive) {
            // Alt layer: map into altKeyMap as a character mapping.
            // We find the VK_ code for 'from' and store a char KeyMapping.
            int vk = KeyEvent.getExtendedKeyCodeForChar(from);
            if (vk != KeyEvent.VK_UNDEFINED) {
                tempAltKeyMap.put(vk, new KeyMapping(to, "Char: " + to));
                statusLabel.setText("Alt+" + from + " \u2192 " + to);
            } else {
                statusLabel.setText("Cannot map Alt+" + from + " — unknown key code.");
                return;
            }
        } else {
            tempCharMap.put(from, to);
            statusLabel.setText(from + " \u2192 " + to);
        }
        refreshPCVisuals();
    }

    private void clearInlineTranslation() {
        String fromStr = tfFrom.getText();
        if (fromStr.isEmpty()) { statusLabel.setText("Enter the character to clear first."); return; }
        char from = fromStr.charAt(0);
        if (altPCActive) {
            int vk = KeyEvent.getExtendedKeyCodeForChar(from);
            if (vk != KeyEvent.VK_UNDEFINED) tempAltKeyMap.remove(vk);
        } else {
            tempCharMap.remove(from);
        }
        tfTo.setText("");
        statusLabel.setText("Cleared translation for '" + from + "'");
        refreshPCVisuals();
    }

    private void refreshPCVisuals() {
        for (PCCharButton pcb : pcButtons) {
            String src = shiftPCActive ? pcb.shifted : pcb.normal;
            char c = "Space".equals(src) ? ' ' : src.charAt(0);

            boolean mapped;
            String display;
            if (altPCActive) {
                int vk = KeyEvent.getExtendedKeyCodeForChar(c);
                KeyMapping km = (vk != KeyEvent.VK_UNDEFINED) ? tempAltKeyMap.get(vk) : null;
                mapped  = km != null;
                display = mapped ? (src + " \u2192 " + km.character) : src;
            } else {
                mapped  = tempCharMap.containsKey(c);
                display = mapped ? (src + " \u2192 " + tempCharMap.get(c)) : src;
            }

            pcb.btn.setText("<html><center>" + display + "</center></html>");
            if (mapped) {
                pcb.btn.setBorder(BorderFactory.createLineBorder(C_MAPPED, 3));
            } else {
                pcb.btn.setBorder(BorderFactory.createLineBorder(pcb.borderColor, 2));
            }
        }
    }

    // =======================================================================
    // Helpers
    // =======================================================================
    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(new Color(80, 80, 90));
        lbl.setBorder(new EmptyBorder(0, 2, 3, 0));
        return lbl;
    }

    private javax.swing.JComponent rowGap() {
        return (javax.swing.JComponent) Box.createVerticalStrut(10);
    }

    private JPanel evenRow(int cols) {
        JPanel p = new JPanel(new GridLayout(1, cols, 5, 0));
        p.setOpaque(false);
        return p;
    }

    private JButton makeStyledBtn(String label, Color bg, Color border, Color fg, int w, int h) {
        JButton btn = new JButton(label);
        btn.setPreferredSize(new Dimension(w, h));
        btn.setMinimumSize(new Dimension(w, h));
        btn.setMaximumSize(new Dimension(w, h));
        btn.setFont(new Font("SansSerif", Font.BOLD, 10));
        btn.setOpaque(true);                // required on macOS — without this the LAF ignores setBackground()
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setMargin(new Insets(2, 2, 2, 2));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(border, 2));
        if (!stylesCaptured) { defaultBorder = btn.getBorder(); defaultBg = bg; stylesCaptured = true; }
        return btn;
    }

    private void styleToggleBtn(JToggleButton tb, Color bg, Color border, Color fg) {
        tb.setFont(new Font("SansSerif", Font.BOLD, 11));
        tb.setBackground(bg);
        tb.setForeground(fg);
        tb.setFocusPainted(false);
        tb.setBorder(BorderFactory.createLineBorder(border, 2));
    }

    // =======================================================================
    // Inner value holders
    // =======================================================================
    private static class FuncButton {
        final JButton btn;
        final String  label;
        final int     aidCode;
        FuncButton(JButton b, String l, int a) { btn = b; label = l; aidCode = a; }
    }

    private static class PCCharButton {
        final JButton btn;
        final String  normal;
        final String  shifted;
        final Color   borderColor;
        PCCharButton(JButton b, String n, String s, Color bg, Color border, Color fg) {
            btn = b; normal = n; shifted = s; borderColor = border;
        }
    }

    // =======================================================================
    // Key Capture Dialog (unchanged logic, cleaned up)
    // =======================================================================
    static class KeyCaptureDialog extends JDialog {
        int     capturedKeyCode = -1;
        boolean cleared         = false;

        KeyCaptureDialog(Dialog owner, String prompt, boolean charMode) {
            super(owner, "Press Key", true);
            setLayout(new BorderLayout());
            setSize(420, 180);
            setLocationRelativeTo(owner);

            JLabel lbl = new JLabel(
                    "<html><center>" + prompt + "</center></html>", SwingConstants.CENTER);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
            add(lbl, BorderLayout.CENTER);

            JLabel note = new JLabel(
                    "<html><center><small><i>Note: Ctrl and \u2318 are reserved — map Alt / \u2325 instead.</i></small></center></html>",
                    SwingConstants.CENTER);
            note.setForeground(new Color(100, 100, 100));
            add(note, BorderLayout.NORTH);

            JPanel bottom = new JPanel(new FlowLayout());
            JButton cancel   = new JButton("Cancel");
            JButton clearBtn = new JButton("Clear Assignment");
            clearBtn.setForeground(Color.RED);
            cancel.addActionListener(e -> dispose());
            clearBtn.addActionListener(e -> { cleared = true; dispose(); });
            bottom.add(cancel);
            bottom.add(clearBtn);
            add(bottom, BorderLayout.SOUTH);

            addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) {
                    int code = e.getKeyCode();
                    // Silently block Ctrl and Meta — tell the user instead
                    if (e.isControlDown() || e.isMetaDown()) {
                        lbl.setText(
                            "<html><center><font color='red'>Ctrl / \u2318 cannot be used here.</font><br>" +
                            prompt + "</center></html>");
                        return;
                    }
                    if (code != KeyEvent.VK_SHIFT && code != KeyEvent.VK_ALT) {
                        capturedKeyCode = code;
                        dispose();
                    }
                }
            });
            setFocusable(true);
        }
    }

    // =======================================================================
    // Special Character Palette (kept for future use from SpecialCharPalette)
    // =======================================================================
    static class SpecialCharPalette extends JDialog {
        private String selectedChar = null;
        private static final String[] SYMBOLS = {
            "¬","¢","¦","|","\\","[","]","{","}","μ","ß",
            "!","@","#","$","%","^","&","*","(",")",
            "_","+","-","=","<",">","?","/","~","`"
        };
        private static final String[] DESCS = {
            "Not Sign","Cent","Broken Bar","Solid Pipe","Backslash",
            "Left Bracket","Right Bracket","Left Brace","Right Brace","Mu","Eszett",
            "Exclamation","At","Hash","Dollar","Percent","Caret","Ampersand","Star",
            "L-Paren","R-Paren","Underscore","Plus","Minus","Equals",
            "Less","Greater","Question","Slash","Tilde","Backtick"
        };

        SpecialCharPalette(Dialog owner) {
            super(owner, "Select Character", true);
            setLayout(new BorderLayout());
            setSize(560, 420);
            setLocationRelativeTo(owner);

            JLabel lbl = new JLabel("Select a symbol or enter a Hex code:", SwingConstants.CENTER);
            lbl.setBorder(new EmptyBorder(10, 10, 6, 10));
            add(lbl, BorderLayout.NORTH);

            JPanel grid = new JPanel(new GridLayout(0, 4, 5, 5));
            grid.setBorder(new EmptyBorder(8, 10, 8, 10));
            for (int i = 0; i < SYMBOLS.length; i++) {
                final String s = SYMBOLS[i];
                JButton btn = new JButton(s);
                btn.setFont(new Font("Monospaced", Font.BOLD, 16));
                btn.setToolTipText(DESCS[i]);
                btn.addActionListener(e -> { selectedChar = s; dispose(); });
                grid.add(btn);
            }
            JButton hexBtn = new JButton("Hex\nCode\u2026");
            hexBtn.setFont(new Font("SansSerif", Font.PLAIN, 10));
            hexBtn.setBackground(new Color(230, 240, 255));
            hexBtn.addActionListener(e -> {
                String input = JOptionPane.showInputDialog(this,
                        "Enter 4-digit Hex Code (e.g. 00AC):", "Hex Input", JOptionPane.PLAIN_MESSAGE);
                if (input != null && !input.trim().isEmpty()) {
                    try {
                        int cp = Integer.parseInt(
                                input.trim().replaceAll("(?i)(0x|u\\+)", ""), 16);
                        selectedChar = String.valueOf((char) cp);
                        dispose();
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Invalid Hex Code.", "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            grid.add(hexBtn);

            add(new JScrollPane(grid), BorderLayout.CENTER);
            JButton cancel = new JButton("Cancel");
            cancel.addActionListener(e -> dispose());
            add(cancel, BorderLayout.SOUTH);
        }

        String getSelected() { return selectedChar; }
    }
}
