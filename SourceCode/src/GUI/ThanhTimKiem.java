package GUI;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

/** Dùng chung giao diện thanh tìm kiếm cho các màn hình nghiệp vụ. */
public final class ThanhTimKiem {
    private ThanhTimKiem() { }

    public static JPanel tao(JTextField field, String goiY, Runnable khiTim) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);

        field.setToolTipText(goiY);
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(330, 36));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(215, 220, 226)),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));

        JButton button = new JButton(new SearchIcon());
        button.setToolTipText("Tìm kiếm");
        button.setPreferredSize(new Dimension(40, 36));
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new LineBorder(new Color(215, 220, 226)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> khiTim.run());
        field.addActionListener(event -> khiTim.run());

        row.add(field, BorderLayout.CENTER);
        row.add(button, BorderLayout.EAST);
        row.setPreferredSize(new Dimension(380, 36));
        row.setMaximumSize(new Dimension(380, 36));
        return row;
    }

    private static final class SearchIcon implements Icon {
        @Override public int getIconWidth() { return 18; }
        @Override public int getIconHeight() { return 18; }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(x, y);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(48, 57, 66));
            g.setStroke(new BasicStroke(1.8f));
            g.drawOval(2, 2, 10, 10);
            g.drawLine(11, 11, 16, 16);
            g.dispose();
        }
    }
}
