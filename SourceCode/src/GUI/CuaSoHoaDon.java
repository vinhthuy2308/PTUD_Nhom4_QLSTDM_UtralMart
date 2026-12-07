package GUI;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.Toolkit;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

final class CuaSoHoaDon {
    private CuaSoHoaDon() { }

    static void datCoHopThoai(JDialog hop, Component cha, int rong, int cao, boolean bocNoiDung) {
        Rectangle vung = vungLamViec(cha == null ? hop : cha);
        Component noiDung = hop.getContentPane();
        Dimension can = noiDung.getPreferredSize();
        if (bocNoiDung) {
            JScrollPane cuon = cuonNoiDung(noiDung, Math.min(can.width, 415), 0);
            cuon.setPreferredSize(new Dimension(can.width + 2, can.height + 2));
            hop.setContentPane(cuon);
        }
        hop.getRootPane().putClientProperty("ultramart.kichThuocRieng", Boolean.TRUE);
        hop.setResizable(true);
        hop.pack();
        int rongMo = Math.max(rong, hop.getWidth());
        int caoMo = Math.max(cao, hop.getHeight());
        gioiHanTrongManHinh(hop, cha, vung, rongMo, caoMo);
    }

    static Rectangle vungLamViec(Component cha) {
        GraphicsConfiguration manHinh = cha == null ? null : cha.getGraphicsConfiguration();
        if (manHinh == null)
            manHinh = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                    .getDefaultConfiguration();
        Rectangle vung = manHinh.getBounds();
        Insets le = Toolkit.getDefaultToolkit().getScreenInsets(manHinh);
        return new Rectangle(vung.x + le.left, vung.y + le.top,
                vung.width - le.left - le.right, vung.height - le.top - le.bottom);
    }

    static void gioiHanTrongManHinh(java.awt.Window hop, Component cha, Rectangle vung, int rong, int cao) {
        hop.setSize(Math.min(rong, vung.width), Math.min(cao, vung.height));
        hop.setLocationRelativeTo(cha);
        hop.setLocation(Math.max(vung.x, Math.min(hop.getX(), vung.x + vung.width - hop.getWidth())),
                Math.max(vung.y, Math.min(hop.getY(), vung.y + vung.height - hop.getHeight())));
    }

    static JScrollPane cuonNoiDung(Component noiDung, int rongToiThieu, int caoToiThieu) {
        var cuon = new JScrollPane(new TrangCuon(noiDung, rongToiThieu, caoToiThieu));
        cuon.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        cuon.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        cuon.setBorder(null);
        cuon.getVerticalScrollBar().setUnitIncrement(20);
        cuon.getHorizontalScrollBar().setUnitIncrement(20);
        return cuon;
    }

    static JPanel luoiCoGian(int soCot, int khoangCach, int nguongXepDoc) {
        JPanel panel = new JPanel(new GridLayout(1, soCot, khoangCach, khoangCach));
        panel.setOpaque(false);
        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                GridLayout luoi = (GridLayout) panel.getLayout();
                int hang = panel.getWidth() < nguongXepDoc ? soCot : 1;
                if (hang != luoi.getRows()) {
                    luoi.setRows(hang);
                    luoi.setColumns(hang == 1 ? soCot : 1);
                    panel.revalidate();
                }
            }
        });
        return panel;
    }

    private static final class TrangCuon extends JPanel implements Scrollable {
        private final Dimension coToiThieu;

        TrangCuon(Component noiDung, int rong, int cao) {
            super(new BorderLayout());
            coToiThieu = new Dimension(rong, cao);
            add(noiDung, BorderLayout.CENTER);
        }

        @Override public Dimension getPreferredSize() {
            Dimension coNoiDung = super.getPreferredSize();
            return new Dimension(coToiThieu.width, Math.max(coToiThieu.height, coNoiDung.height));
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle vung, int truc, int chieu) { return 20; }
        @Override public int getScrollableBlockIncrement(Rectangle vung, int truc, int chieu) {
            return Math.max(20, (truc == SwingConstants.VERTICAL ? vung.height : vung.width) - 20);
        }
        @Override public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof JViewport khung && khung.getWidth() >= coToiThieu.width;
        }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport khung && khung.getHeight() >= getPreferredSize().height;
        }
    }
}
