package GUI;

import Controller.UuDaiController;
import DTO.DuLieuUuDai;
import DTO.PhuongAnUuDai;
import Entity.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Chỉ chọn phương án đã được Controller xác thực; không thực hiện SQL. */
public final class ChonUuDaiDialog extends JDialog {
    private final UuDaiController controller;
    private final HoaDon hoaDon;
    private final DuLieuUuDai duLieu;
    private final Map<String, JComboBox<UuDai>> theoSanPham = new LinkedHashMap<>();
    private final JComboBox<UuDai> theoHoaDon = new JComboBox<>();
    private final JLabel tong = new JLabel(" ");
    private boolean dangVe;
    private PhuongAnUuDai ketQua;

    public ChonUuDaiDialog(Component cha, UuDaiController controller, HoaDon hoaDon,
            DuLieuUuDai duLieu, PhuongAnUuDai hienTai) {
        super(SwingUtilities.getWindowAncestor(cha), "Chọn ưu đãi đủ điều kiện", Dialog.ModalityType.APPLICATION_MODAL);
        this.controller = controller; this.hoaDon = hoaDon; this.duLieu = duLieu;
        JPanel goc = new JPanel(new BorderLayout(0, 14));
        goc.setBorder(new EmptyBorder(16, 18, 12, 18));
        goc.setBackground(new Color(247, 248, 250));
        JLabel title = new JLabel("Chọn ưu đãi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        goc.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(8, 10, 8, 10));
        List<String> lyDoBiAn = new ArrayList<>();
        LocalDateTime lucKiemTra = LocalDateTime.now();
        int row = 0;
        them(form, row++, "Theo sản phẩm", new JLabel("Chọn ưu đãi cho từng dòng hàng"));
        for (ChiTietHoaDon d : hoaDon.getDsChiTiet()) {
            JComboBox<UuDai> box = new JComboBox<>();
            box.addItem(null);
            String ten = d.getSanPham().getTenSP();
            String maSP = d.getSanPham().getMaSP();
            List<UuDai> cungPhamVi = duLieu.danhSach().stream()
                    .filter(u -> u.getPhamVi() != PhamViUuDai.HOA_DON && u.chuaSanPham(d.getSanPham()))
                    .sorted(Comparator.comparing(UuDai::getMaUD)).toList();
            if (cungPhamVi.isEmpty()) {
                lyDoBiAn.add(maSP + ": Chưa có ưu đãi theo sản phẩm hoặc danh mục được gán cho mã này.");
            }
            for (UuDai u : cungPhamVi) {
                String lyDo = controller.lyDo(u, hoaDon, duLieu, lucKiemTra);
                if (lyDo == null && u.tinhTienGiamSanPham(d.tinhThanhTien(), d.getSoLuong()).signum() <= 0)
                    lyDo = "Mức giảm của dòng này bằng 0 đồng.";
                if (lyDo == null) box.addItem(u);
                else lyDoBiAn.add(maSP + " · " + u.getMaUD() + " · " + u.getTenUD() + ": " + lyDo);
            }
            JLabel tomTat = new JLabel(ten == null || ten.isBlank() ? maSP : ten + " · " + maSP);
            tomTat.setToolTipText(tomTat.getText());
            if (box.getItemCount() <= 1) {
                JLabel khongCo = new JLabel("Chưa có ưu đãi đủ điều kiện");
                khongCo.setForeground(new Color(89, 104, 125));
                them(form, row++, "Sản phẩm", taoDongUuDai(tomTat, khongCo));
                continue;
            }
            box.setRenderer(renderer(d));
            them(form, row++, (box.getItemCount() - 1) + " ưu đãi", taoDongUuDai(tomTat, box));
            theoSanPham.put(maSP, box);
            if (hienTai != null) chonMa(box, hienTai.maTheoSanPham().get(d.getSanPham().getMaSP()));
            box.addActionListener(e -> capNhatHoaDon());
        }
        if (hoaDon.getDsChiTiet().isEmpty())
            them(form, row++, "", new JLabel("Giỏ hàng chưa có ưu đãi theo sản phẩm."));
        theoHoaDon.setRenderer(renderer(null));
        them(form, row++, "Toàn hóa đơn", theoHoaDon);
        them(form, row, "", new JLabel("Chỉ hiện ưu đãi đủ điều kiện và có thể kết hợp."));

        JScrollPane cuon = new JScrollPane(form);
        cuon.setBorder(null);
        cuon.getVerticalScrollBar().setUnitIncrement(32);
        cuon.getHorizontalScrollBar().setUnitIncrement(30);
        JPanel duoi = new JPanel(new BorderLayout(0, 10));
        duoi.setOpaque(false);
        tong.setOpaque(true);
        tong.setBackground(new Color(255, 243, 201));
        tong.setBorder(new EmptyBorder(9, 12, 9, 12));
        duoi.add(tong, BorderLayout.NORTH);
        JButton apDung = new JButton("Áp dụng"), totNhat = new JButton("Chọn tốt nhất"), huy = new JButton("Hủy");
        GiaoDienChung.apDungNutVang(apDung);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        if (!lyDoBiAn.isEmpty()) {
            JButton xemLyDo = new JButton("Vì sao thiếu ưu đãi?");
            xemLyDo.addActionListener(e -> hienLyDoBiAn(lyDoBiAn));
            buttons.add(xemLyDo);
        }
        buttons.add(huy);
        buttons.add(totNhat);
        buttons.add(apDung);
        duoi.add(buttons, BorderLayout.SOUTH);
        goc.add(cuon, BorderLayout.CENTER);
        goc.add(duoi, BorderLayout.SOUTH);
        huy.addActionListener(e->dispose());
        apDung.addActionListener(e->{try{ketQua=controller.chonThuCong(hoaDon,duLieu,maSanPham(),ma(theoHoaDon),LocalDateTime.now());dispose();}
            catch(Exception ex){bao(ex);}});
        totNhat.addActionListener(e->{totNhat.setEnabled(false);apDung.setEnabled(false);
            HoaDon banSao=controller.saoChepGio(hoaDon);
            new SwingWorker<PhuongAnUuDai,Void>(){
                protected PhuongAnUuDai doInBackground(){return controller.timTotNhat(banSao,duLieu,LocalDateTime.now());}
                protected void done(){try{ketQua=get();dispose();}catch(Exception ex){bao(ex);totNhat.setEnabled(true);apDung.setEnabled(true);}}
            }.execute();
        });
        theoHoaDon.addActionListener(e->capNhatTong());
        capNhatHoaDon();if(hienTai!=null)chonMa(theoHoaDon,hienTai.maTheoHoaDon());capNhatTong();
        phongChu(form);
        phongChu(duoi);
        Dimension can = form.getPreferredSize();
        cuon.setPreferredSize(new Dimension(Math.max(can.width + 4, 570), can.height + 4));
        setContentPane(goc);
        CuaSoHoaDon.datCoHopThoai(this, cha, 0, 0, false);
        getRootPane().registerKeyboardAction(e->dispose(),KeyStroke.getKeyStroke("ESCAPE"),JComponent.WHEN_IN_FOCUSED_WINDOW);
    }
    public PhuongAnUuDai getKetQua(){return ketQua;}

    private void hienLyDoBiAn(List<String> lyDoBiAn) {
        JTextArea thongTin = new JTextArea(String.join("\n\n", lyDoBiAn), 8, 42);
        thongTin.setEditable(false);
        thongTin.setLineWrap(true);
        thongTin.setWrapStyleWord(true);
        thongTin.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(thongTin), "Điều kiện ưu đãi theo sản phẩm",
                JOptionPane.INFORMATION_MESSAGE);
    }
    private Map<String,String> maSanPham(){Map<String,String> m=new LinkedHashMap<>();theoSanPham.forEach((sp,b)->{if(ma(b)!=null)m.put(sp,ma(b));});return m;}
    private String ma(JComboBox<UuDai> b){UuDai u=(UuDai)b.getSelectedItem();return u==null?null:u.getMaUD();}
    private void chonMa(JComboBox<UuDai> b,String ma){for(int i=0;i<b.getItemCount();i++){UuDai u=b.getItemAt(i);if(Objects.equals(u==null?null:u.getMaUD(),ma)){b.setSelectedIndex(i);return;}}}
    private void capNhatHoaDon(){
        if(dangVe)return;String maCu=ma(theoHoaDon);dangVe=true;
        try{
            var pa=controller.chonThuCong(hoaDon,duLieu,maSanPham(),null,LocalDateTime.now());
            theoHoaDon.removeAllItems();theoHoaDon.addItem(null);
            for(UuDai u:duLieu.danhSach())if(u.getPhamVi()==PhamViUuDai.HOA_DON){
                if(controller.lyDo(u,hoaDon,duLieu,LocalDateTime.now())!=null)continue;
                if(!pa.theoSanPham().isEmpty()&&(!u.isChoKetHop()||pa.theoSanPham().values().stream().anyMatch(p->!p.isChoKetHop())))continue;
                theoHoaDon.addItem(u);
            }
            chonMa(theoHoaDon,maCu);
        }catch(Exception ex){tong.setText(ex.getMessage());}finally{dangVe=false;}capNhatTong();
    }
    private void capNhatTong(){if(dangVe)return;try{
        var pa=controller.chonThuCong(hoaDon,duLieu,maSanPham(),ma(theoHoaDon),LocalDateTime.now());
        tong.setText("<html>Giảm sản phẩm: " + tien(pa.giamSanPham()) + " · Giảm hóa đơn: "
                + tien(pa.giamHoaDon()) + "<br><b>Cần trả: " + tien(pa.thanhToan()) + "</b></html>");
    }catch(Exception ex){tong.setText(ex.getMessage());}}
    private ListCellRenderer<? super UuDai> renderer(ChiTietHoaDon dong){return new DefaultListCellRenderer(){
        public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean chon,boolean focus){
            JLabel c=(JLabel)super.getListCellRendererComponent(l,v,i,chon,focus);
            c.setFont(new Font("Segoe UI",chon?Font.BOLD:Font.PLAIN,17));c.setForeground(Color.BLACK);if(chon)c.setBackground(new Color(255,226,122));
            if(v==null)c.setText("Không áp dụng");else{UuDai u=(UuDai)v;
                BigDecimal giam=dong==null?u.tinhTienGiam(hoaDon.tinhCoSoUuDai(),0):u.tinhTienGiamSanPham(dong.tinhThanhTien(),dong.getSoLuong());
                c.setText(u.getMaUD()+" · "+u.getTenUD()+" · Giảm "+tien(giam));}return c;
        }};}
    private JPanel taoDongUuDai(JLabel ten, JComponent chon) {
        JPanel dong = new JPanel(new BorderLayout(0, 4));
        dong.setOpaque(false);
        dong.add(ten, BorderLayout.NORTH);
        dong.add(chon, BorderLayout.CENTER);
        return dong;
    }

    private void them(JPanel p,int row,String nhan,Component c){GridBagConstraints g=new GridBagConstraints();g.gridy=row;g.gridx=0;g.insets=new Insets(8,6,8,12);g.anchor=GridBagConstraints.WEST;p.add(new JLabel(nhan),g);g.gridx=1;g.weightx=1;g.fill=GridBagConstraints.HORIZONTAL;p.add(c,g);}
    private void phongChu(Component c){c.setFont(new Font("Segoe UI",c instanceof JButton?Font.BOLD:Font.PLAIN,17));if(c instanceof Container p)for(Component child:p.getComponents())phongChu(child);}
    private String tien(BigDecimal v){return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(v)+" VNĐ";}
    private void bao(Exception ex){Throwable e=ex instanceof java.util.concurrent.ExecutionException?ex.getCause():ex;JOptionPane.showMessageDialog(this,e.getMessage(),"Không áp dụng được",JOptionPane.WARNING_MESSAGE);}
}
