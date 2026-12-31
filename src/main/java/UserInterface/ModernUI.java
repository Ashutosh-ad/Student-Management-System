package UserInterface;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

final class ModernUI {
    static final Color BG = Color.decode("#F3F5FA"), WHITE = Color.WHITE,
        INK = Color.decode("#14213D"), MUTED = Color.decode("#64748B"),
        NAV = Color.decode("#101B35"), ACCENT = Color.decode("#4F46E5"),
        BORDER = Color.decode("#DCE2ED");
    private ModernUI() {}
    static Font font(int size, int style) { return new Font("Segoe UI", style, size); }
    static JLabel label(String text, int size, int style, Color c) {
        JLabel l = new JLabel(text); l.setFont(font(size, style)); l.setForeground(c); return l;
    }
    static JPanel panel(LayoutManager layout, Color bg) {
        JPanel p = new JPanel(layout); p.setBackground(bg); return p;
    }
    static JPanel stack(Color bg) {
        JPanel p = panel(new BorderLayout(), bg); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); return p;
    }
    static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            protected void paintComponent(Graphics g) {
                Graphics2D a = (Graphics2D)g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                a.setColor(WHITE); a.fillRoundRect(0,0,getWidth()-1,getHeight()-1,22,22);
                a.setColor(BORDER); a.drawRoundRect(0,0,getWidth()-1,getHeight()-1,22,22); a.dispose();
            }
        };
        p.setOpaque(false); p.setBorder(new EmptyBorder(22,24,22,24)); return p;
    }
    static JButton button(String text, Color bg, Color fg) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D a = (Graphics2D)g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getClientProperty("campus.bg") instanceof Color ? (Color)getClientProperty("campus.bg") : bg;
                Color c = !isEnabled() ? Color.decode("#CBD5E1") : getModel().isPressed() ? base.darker() : getModel().isRollover() ? base.brighter() : base;
                a.setColor(c); a.fillRoundRect(0,0,getWidth(),getHeight(),12,12); a.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false); b.setOpaque(false); b.setForeground(fg);
        b.setBorder(new EmptyBorder(11,16,11,16)); b.setFont(font(14,Font.BOLD));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
    static void field(JTextField f) {
        f.setFont(font(15,Font.PLAIN)); f.setForeground(INK); f.setBackground(WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),new EmptyBorder(10,12,10,12)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
    }
    static void table(JTable t) {
        t.setFont(font(14,Font.PLAIN)); t.setRowHeight(42); t.setShowVerticalLines(false);
        t.setGridColor(BORDER); t.setSelectionBackground(Color.decode("#E0E7FF")); t.setSelectionForeground(INK);
        t.setFillsViewportHeight(true); t.setBackground(WHITE); t.setForeground(INK);
        JTableHeader h=t.getTableHeader(); h.setFont(font(13,Font.BOLD)); h.setBackground(Color.decode("#E9EDF5")); h.setForeground(INK);
        h.setReorderingAllowed(false); h.setPreferredSize(new Dimension(0,40));
    }
    static void add(JPanel p, JComponent c, int gap) { c.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(c); if(gap>0)p.add(Box.createVerticalStrut(gap)); }
    static JScrollPane scroll(Component c) { JScrollPane s=new JScrollPane(c); s.setBorder(BorderFactory.createEmptyBorder()); s.getViewport().setBackground(BG); return s; }
}