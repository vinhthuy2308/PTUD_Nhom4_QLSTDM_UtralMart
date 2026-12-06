package GUI;

import Controller.DoiTraController;
import Entity.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Danh sách đổi trả và popup ba bước. Tương thích UI tổng đang dùng. */
public class DoiTraUI extends JPanel {
    static final Color BG = new Color(247,248,250), INK = new Color(35,45,52);
    static final Color MUTED = new Color(104,116,125), GREEN = new Color(43,122,76);
    static final Color PALE = new Color(230,244,234), LINE = new Color(224,230,234);
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
    final NumberFormat money = dinhDangTien();
    final DoiTraController controller;
    final NhanVien employee;
    private final JTextField search = field(23), from = field(9), to = field(9);
    private final Timer historyFilterTimer = new Timer(300, e -> loadHistoryIfValid());
    private static final String HISTORY_HINT = "Nhập mã phiếu, mã hóa đơn, SĐT hoặc chọn ngày để tra cứu.";
    private final JLabel notice = label(HISTORY_HINT, 13, MUTED);
    private final DefaultTableModel historyModel = readOnly(
            "Mã phiếu", "Hóa đơn", "Khách hàng", "Hình thức", "Ngày lập", "Thanh toán");
    private final JTable historyTable = table(historyModel);
    private List<HistoryRow> history = new ArrayList<>();
    private static final Map<Window, Boolean> BUSY = new IdentityHashMap<>();

    public DoiTraUI() { this(null); }
    public DoiTraUI(NhanVien employee) {
        this(employee, new DoiTraController());
    }
    // Constructor để kiểm thử/preview bằng controller giả, không đọc SQL.
    DoiTraUI(NhanVien employee, DoiTraController controller) {
        this.employee=employee; this.controller=controller;
        setLayout(new BorderLayout(0,18)); setBackground(BG);
        setBorder(new EmptyBorder(20,0,0,0));
        JPanel head=vertical();
        JPanel title=clear(new BorderLayout(12,0));
        JPanel words=vertical(); words.add(label("Đổi trả hàng",28,INK));
        words.add(label("Tra cứu lịch sử hoặc tạo yêu cầu đổi trả theo từng bước.",14,MUTED));
        JButton create=button("+ Tạo yêu cầu đổi trả",true);
        TaiKhoan account = employee == null ? null : employee.getTaiKhoan();
        boolean canCreate = account != null && account.isHoatDong() && employee.isDangLam()
                && (account.getVaiTro() == VaiTro.CSKH || account.getVaiTro() == VaiTro.QUAN_LY);
        create.setEnabled(canCreate);
        create.setToolTipText(canCreate ? "Mở quy trình 3 bước" : "Cần đăng nhập bằng tài khoản CSKH đang hoạt động.");
        create.addActionListener(e -> new TaoPhieuDialog().setVisible(true));
        title.add(words,BorderLayout.CENTER); title.add(create,BorderLayout.EAST);
        head.add(title); head.add(Box.createVerticalStrut(18));
        JPanel filters=clear(new BorderLayout());
        search.setToolTipText("Mã phiếu, mã hóa đơn hoặc SĐT");
        filters.add(ThanhTimKiem.tao(search, "Mã phiếu, mã hóa đơn hoặc SĐT",
                this::loadHistoryIfValid), BorderLayout.CENTER);
        JButton reset=button("Xóa lọc",false);
        JPanel dates=clear(new FlowLayout(FlowLayout.LEFT,8,4));
        dates.add(label("Từ ngày",14,INK));
        dates.add(DatePickerDialog.taoONgay(this, from, this::taiLichSuSauChonNgay));
        dates.add(label("Đến ngày",14,INK));
        dates.add(DatePickerDialog.taoONgay(this, to, this::taiLichSuSauChonNgay));
        JPanel filterFooter=clear(new BorderLayout());
        filterFooter.add(label("Ngày: dd/MM/yyyy. Để trống nếu không lọc theo ngày.",12,MUTED),BorderLayout.WEST);
        filterFooter.add(reset,BorderLayout.EAST);
        JPanel filterCard=clear(new BorderLayout(0,6));
        filterCard.setOpaque(true);filterCard.setBackground(Color.WHITE);
        filterCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),new EmptyBorder(10,12,10,12)));
        filterCard.add(filters,BorderLayout.NORTH);filterCard.add(dates,BorderLayout.CENTER);
        filterCard.add(filterFooter,BorderLayout.SOUTH);head.add(filterCard);
        historyFilterTimer.setRepeats(false);
        DocumentListener filterListener = new DocumentListener() {
            private void schedule() { historyFilterTimer.restart(); }
            public void insertUpdate(DocumentEvent e) { schedule(); }
            public void removeUpdate(DocumentEvent e) { schedule(); }
            public void changedUpdate(DocumentEvent e) { schedule(); }
        };
        search.getDocument().addDocumentListener(filterListener);
        from.getDocument().addDocumentListener(filterListener);
        to.getDocument().addDocumentListener(filterListener);
        from.addActionListener(e->loadHistoryIfValid()); to.addActionListener(e->loadHistoryIfValid());
        reset.addActionListener(e -> {
            search.setText("");
            from.setText("");
            to.setText("");
            loadHistoryIfValid();
        });
        JPanel foot=clear(new BorderLayout()); JButton details=button("Xem chi tiết",false);
        details.addActionListener(e->showSelectedHistory());
        historyTable.addMouseListener(new MouseAdapter(){@Override public void mouseClicked(MouseEvent e){
            if(e.getClickCount()==2) showSelectedHistory();
        }});
        foot.add(notice,BorderLayout.CENTER);foot.add(details,BorderLayout.EAST);
        add(head,BorderLayout.NORTH);add(scroll(historyTable),BorderLayout.CENTER);add(foot,BorderLayout.SOUTH);
    }

    private static class HistoryRow {
        PhieuDoiTra receipt; String customer;
        HistoryRow(PhieuDoiTra p,String c){receipt=p;customer=c;}
    }
    private static NumberFormat dinhDangTien() {
        NumberFormat format = NumberFormat.getCurrencyInstance(new java.util.Locale("vi", "VN"));
        if (format instanceof DecimalFormat) {
            DecimalFormat decimal = (DecimalFormat) format;
            DecimalFormatSymbols symbols = decimal.getDecimalFormatSymbols();
            symbols.setGroupingSeparator(',');
            decimal.setDecimalFormatSymbols(symbols);
        }
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(0);
        return format;
    }

    private void loadHistoryIfValid() {
        historyFilterTimer.stop();
        try {
            String q=search.getText().trim(); LocalDate a=parseDate(from), b=parseDate(to);
            if (q.isEmpty() && a == null && b == null) {
                history = Collections.emptyList();
                historyModel.setRowCount(0);
                notice.setText(HISTORY_HINT);
                return;
            }
            if (a != null && b != null && a.isAfter(b)) {
                notice.setText("Từ ngày phải trước hoặc bằng đến ngày.");
                return;
            }
            work(this,()->{
                List<PhieuDoiTra> values=controller.timKiem(q,a,b);
                Map<String,String> names=new LinkedHashMap<>();List<HistoryRow> result=new ArrayList<>();
                for(PhieuDoiTra p:values){
                    String id=maKhachHang(p.getHoaDon());String name="Khách lẻ";
                    if(id!=null){
                        if(!names.containsKey(id)){
                            KhachHang kh=controller.layKhachHang(p.getHoaDon());names.put(id,kh==null?id:kh.getHoTen());
                        }
                        name=names.get(id);
                    }
                    result.add(new HistoryRow(p,name));
                }
                return result;
            },rows->{
                history=rows;historyModel.setRowCount(0);
                for(HistoryRow r:rows){PhieuDoiTra p=r.receipt;historyModel.addRow(new Object[]{
                    p.getMaPhieu(),p.getHoaDon().getMaHD(),r.customer,controller.layLoaiDoiTra(p),
                    p.getNgayLap().format(TIME),settlement(p)});}
                notice.setText(rows.isEmpty()?"Chưa có phiếu phù hợp. Bạn có thể tạo yêu cầu mới.":rows.size()+" phiếu đổi trả");
            },ex->notice.setText("Không tải được danh sách: "+message(ex)));
        }catch(Exception ex){notice.setText(message(ex));}
    }
    private void taiLichSuSauChonNgay() {
        loadHistoryIfValid();
    }
    private String settlement(PhieuDoiTra p){
        if(p.getTongTienHoan().signum()>0)return "Hoàn "+money.format(p.getTongTienHoan());
        if(p.getTienKhachTraThem().signum()>0)return "Thu thêm "+money.format(p.getTienKhachTraThem());
        return "Không thu thêm";
    }
    private void showSelectedHistory(){
        int row=historyTable.getSelectedRow();if(row<0){notice.setText("Chọn một phiếu để xem chi tiết.");return;}
        String id=history.get(historyTable.convertRowIndexToModel(row)).receipt.getMaPhieu();
        work(this,()->controller.timTheoMa(id),p->{
            if(p==null){notice.setText("Không còn tìm thấy phiếu này. Hãy tải lại danh sách.");return;}
            showReceipt(p);
        },ex->notice.setText(message(ex)));
    }
    void showReceipt(PhieuDoiTra p){
        JDialog d=new JDialog(SwingUtilities.getWindowAncestor(this),"Chi tiết "+p.getMaPhieu(),Dialog.ModalityType.APPLICATION_MODAL);
        JPanel body=new JPanel(new BorderLayout(0,14));body.setBorder(new EmptyBorder(20,20,20,20));body.setBackground(BG);
        JTextArea meta=textArea(4,40);meta.setEditable(false);meta.setText(
                "Phiếu: "+p.getMaPhieu()+"    |    Hóa đơn: "+p.getHoaDon().getMaHD()+
                "\nNgày: "+p.getNgayLap().format(TIME)+"    |    Nhân viên: "+p.getNhanVienLap().getHoTen()+
                "\nLý do: "+p.getLyDo());
        DefaultTableModel m=readOnly("Sản phẩm","Hình thức","Số lượng","Giá trị dòng");
        for(ChiTietDoiTra ct:p.getDanhSachChiTiet())m.addRow(new Object[]{
            ct.getSanPham().getTenSP(),ct.getHinhThuc(),ct.getSoLuong(),money.format(ct.getThanhTien())});
        JLabel sum=label(settlement(p)+"    |    Phí: "+money.format(p.getPhiDoiTra()),18,GREEN);
        body.add(meta,BorderLayout.NORTH);body.add(scroll(table(m)),BorderLayout.CENTER);body.add(sum,BorderLayout.SOUTH);
        d.setContentPane(body);sizeDialog(d,920,540);d.setVisible(true);
    }

    // ================= POPUP BA BƯỚC =================
    class TaoPhieuDialog extends JDialog {
        int step=1;
        final CardLayout cards=new CardLayout();
        final JPanel pages=new JPanel(cards);
        final JLabel[] steps={label("1  Tìm hóa đơn",15,INK),label("2  Chọn hàng",15,INK),label("3  Xác nhận",15,INK)};
        final JLabel status=label(" ",13,new Color(170,60,40));
        final JButton back=button("Quay lại",false), next=button("Chọn hóa đơn",true), cancel=button("Hủy",false);
        final JTextField invoiceQuery=field(30);
        final DefaultTableModel invoicesModel=readOnly("Hóa đơn","Ngày mua","Khách hàng","Tổng tiền","Trạng thái");
        final JTable invoicesTable=table(invoicesModel);
        List<DTO.HoaDonTraCuu> invoices=new ArrayList<>();
        class InvoiceMatches {
            List<DTO.HoaDonTraCuu> values;Map<String,String> names=new LinkedHashMap<>();
        }
        HoaDon invoice;
        KhachHang customer;
        final JLabel selectedInfo=label(" ",15,INK);
        final JPanel returnCards=vertical(), replacementCards=vertical();
        final JPanel replacementSection=vertical();
        final JLabel replacementHint=label(" ",14,MUTED), quantityHint=label(" ",14,GREEN);
        final JButton addReplacement=button("+ Chọn sản phẩm thay thế",false);
        final JRadioButton refund=radio("Trả hàng, nhận tiền",true), exchange=radio("Đổi sản phẩm",false);
        final JRadioButton personal=radio("Đổi ý / nhu cầu cá nhân",true), technical=radio("Lỗi kỹ thuật",false);
        final List<ReturnRow> returns=new ArrayList<>();
        final Map<String,ReplacementRow> replacements=new LinkedHashMap<>();
        final DefaultTableModel reviewModel=readOnly("Sản phẩm","Hình thức","Số lượng","Giá trị dòng");
        final JTextArea reason=textArea(3,35);
        final JCheckBox physicalCheck=new JCheckBox("Đã kiểm tra sản phẩm, phụ kiện và điều kiện đổi trả");
        final JLabel returnMoney=label(" ",15,INK), replacementMoney=label(" ",15,INK), feeMoney=label(" ",15,INK);
        final JLabel settlementTitle=label(" ",15,GREEN), settlementValue=label(" ",28,GREEN);
        final JLabel reviewInfo=label(" ",14,MUTED);
        final JPanel successPage=vertical();
        PhieuDoiTra preview,saved;
        List<ChiTietDoiTra> draftRows;
        Map<String, List<String>> draftSerials = Map.of();
        boolean draftTechnical;

        TaoPhieuDialog(){
            super(SwingUtilities.getWindowAncestor(DoiTraUI.this),"Tạo yêu cầu đổi trả",Dialog.ModalityType.APPLICATION_MODAL);
            setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
            JPanel root=new JPanel(new BorderLayout(0,16));root.setBackground(BG);root.setBorder(new EmptyBorder(20,24,18,24));
            JPanel top=vertical();top.add(label("Tạo yêu cầu đổi trả",25,INK));top.add(Box.createVerticalStrut(14));
            JPanel stepBar=new JPanel(new GridLayout(1,3,10,0));stepBar.setOpaque(false);
            for(JLabel l:steps){l.setOpaque(true);l.setBorder(new EmptyBorder(12,14,12,14));stepBar.add(l);}top.add(stepBar);
            pages.setOpaque(false);pages.add(stepOne(),"1");pages.add(stepTwo(),"2");pages.add(stepThree(),"3");pages.add(successPage,"4");
            JPanel footer=clear(new BorderLayout(8,6));JPanel nav=clear(new FlowLayout(FlowLayout.RIGHT,8,0));
            nav.add(cancel);nav.add(back);nav.add(next);footer.add(status,BorderLayout.NORTH);footer.add(nav,BorderLayout.SOUTH);
            root.add(top,BorderLayout.NORTH);root.add(pages,BorderLayout.CENTER);root.add(footer,BorderLayout.SOUTH);setContentPane(root);
            next.addActionListener(e->nextStep());
            physicalCheck.addItemListener(e->status.setText(" "));
            reason.getDocument().addDocumentListener(new DocumentListener(){
                public void insertUpdate(DocumentEvent e){status.setText(" ");}
                public void removeUpdate(DocumentEvent e){status.setText(" ");}
                public void changedUpdate(DocumentEvent e){status.setText(" ");}
            });
            back.addActionListener(e->showStep(step-1));cancel.addActionListener(e->closeDraft());
            addWindowListener(new WindowAdapter(){@Override public void windowClosing(WindowEvent e){closeDraft();}});
            getRootPane().registerKeyboardAction(e->closeDraft(),KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),JComponent.WHEN_IN_FOCUSED_WINDOW);
            getRootPane().setDefaultButton(next);sizeDialog(this,1100,790);showStep(1);
        }
        private JPanel stepOne(){
            JPanel p=new JPanel(new BorderLayout(0,14));p.setOpaque(false);
            JPanel top=vertical();top.add(label("Tìm hóa đơn mua hàng",21,INK));
            top.add(label("Nhập mã hóa đơn hoặc SĐT của khách, rồi chọn hóa đơn trong danh sách.",14,MUTED));
            JPanel line=clear(new FlowLayout(FlowLayout.LEFT,8,10));JButton find=button("Tìm hóa đơn",true);
            invoiceQuery.setToolTipText("Ví dụ HD301020269901 hoặc số điện thoại 10 chữ số");
            line.add(invoiceQuery);line.add(find);top.add(line);
            find.addActionListener(e->findInvoices());invoiceQuery.addActionListener(e->findInvoices());
            invoicesTable.getSelectionModel().addListSelectionListener(e->{if(step==1&&!busy(this))next.setEnabled(invoicesTable.getSelectedRow()>=0);});
            invoicesTable.addMouseListener(new MouseAdapter(){@Override public void mouseClicked(MouseEvent e){if(e.getClickCount()==2&&!busy(TaoPhieuDialog.this))chooseInvoice();}});
            p.add(top,BorderLayout.NORTH);p.add(scroll(invoicesTable),BorderLayout.CENTER);
            p.add(label("Hệ thống sẽ kiểm tra điều kiện sau khi bạn chọn hóa đơn.",13,MUTED),BorderLayout.SOUTH);return p;
        }
        private JPanel stepTwo(){
            JPanel p=vertical();p.add(selectedInfo);p.add(Box.createVerticalStrut(14));
            JPanel modes=card();modes.add(label("Bạn muốn xử lý theo hình thức nào?",17,INK));
            ButtonGroup m=new ButtonGroup();m.add(refund);m.add(exchange);
            JPanel ml=clear(new FlowLayout(FlowLayout.LEFT,12,3));ml.add(refund);ml.add(exchange);modes.add(ml);
            ButtonGroup causes=new ButtonGroup();causes.add(personal);causes.add(technical);
            JPanel cl=clear(new FlowLayout(FlowLayout.LEFT,12,3));cl.add(personal);cl.add(technical);modes.add(cl);
            modes.add(label("Đổi ý: phí 10%. Lỗi kỹ thuật: đổi cùng mã, cùng số lượng trong 7 ngày.",13,MUTED));
            for(JRadioButton r:new JRadioButton[]{refund,exchange,personal,technical})r.addActionListener(e->updateMode());
            p.add(modes);p.add(Box.createVerticalStrut(14));p.add(label("Chọn hàng khách trả",19,INK));
            p.add(label("Đánh dấu sản phẩm, sau đó dùng nút − / + để chọn số lượng.",13,MUTED));p.add(Box.createVerticalStrut(8));p.add(returnCards);
            replacementSection.add(Box.createVerticalStrut(14));replacementSection.add(label("Hàng giao thay thế",19,INK));
            replacementSection.add(replacementHint);replacementSection.add(Box.createVerticalStrut(8));
            replacementSection.add(addReplacement);replacementSection.add(Box.createVerticalStrut(8));replacementSection.add(replacementCards);
            addReplacement.addActionListener(e->new ProductPicker().setVisible(true));
            p.add(replacementSection);p.add(Box.createVerticalStrut(8));
            quantityHint.setBorder(new EmptyBorder(9,0,0,0));
            JPanel wrap=new JPanel(new BorderLayout());wrap.setOpaque(false);wrap.add(scroll(p),BorderLayout.CENTER);wrap.add(quantityHint,BorderLayout.SOUTH);return wrap;
        }
        private JPanel stepThree(){
            JPanel p=new JPanel(new BorderLayout(0,12));p.setOpaque(false);
            JPanel top=vertical();top.add(label("Kiểm tra trước khi lưu",21,INK));top.add(reviewInfo);p.add(top,BorderLayout.NORTH);
            JPanel lower=vertical();JPanel totals=card();
            totals.add(returnMoney);totals.add(replacementMoney);totals.add(feeMoney);totals.add(Box.createVerticalStrut(10));
            totals.add(settlementTitle);totals.add(settlementValue);lower.add(totals);lower.add(Box.createVerticalStrut(10));
            lower.add(label("Lý do đổi trả *",15,INK));lower.add(scroll(reason));
            physicalCheck.setOpaque(false);physicalCheck.setFont(font(14,false));lower.add(physicalCheck);
            lower.add(label("Tiền được kiểm tra lại khi lưu. Nếu giá hoặc lịch sử thay đổi, hãy xem lại phiếu.",12,MUTED));
            p.add(scroll(table(reviewModel)),BorderLayout.CENTER);p.add(lower,BorderLayout.SOUTH);return p;
        }
        void showStep(int n){
            step=n;cards.show(pages,String.valueOf(n));status.setText(" ");
            for(int i=0;i<steps.length;i++){steps[i].setBackground(i+1==n?PALE:Color.WHITE);steps[i].setForeground(i+1==n?GREEN:MUTED);}
            back.setVisible(n>1&&n<4);next.setVisible(n<4);cancel.setText(n==4?"Đóng":"Hủy");
            next.setText(n==1?"Chọn hóa đơn":n==2?"Xem tiền và tiếp tục":"Xác nhận và lưu phiếu");
            next.setEnabled(n!=1||invoicesTable.getSelectedRow()>=0);
            if(n==2)updateMode();
            pages.revalidate();pages.repaint();
        }
        void nextStep(){if(step==1)chooseInvoice();else if(step==2)prepareReview();else if(step==3)saveReceipt();}
        void findInvoices(){
            String q=invoiceQuery.getText().trim();
            work(this,()->{
                InvoiceMatches data=new InvoiceMatches();data.values=controller.timHoaDonTheoTuKhoa(q);
                for(DTO.HoaDonTraCuu hd:data.values){String id=maKhachHang(hd);if(id!=null&&!data.names.containsKey(id)){
                    data.names.put(id,hd.getTenKhachHang()==null?id:hd.getTenKhachHang());
                }}return data;
            },data->{
                List<DTO.HoaDonTraCuu> rows=data.values;
                invoices=rows;invoicesModel.setRowCount(0);
                for(DTO.HoaDonTraCuu h:rows)invoicesModel.addRow(new Object[]{h.getMaHD(),h.getNgayLap()==null?"":h.getNgayLap().format(TIME),
                    maKhachHang(h)==null?"Khách lẻ":data.names.getOrDefault(maKhachHang(h),maKhachHang(h)),money.format(h.getTongTien()),h.getTrangThai()});
                if(!rows.isEmpty())invoicesTable.setRowSelectionInterval(0,0);
                next.setEnabled(!rows.isEmpty());status.setText(rows.isEmpty()?"Không tìm thấy hóa đơn. Kiểm tra mã hóa đơn hoặc SĐT.":"Tìm thấy "+rows.size()+" hóa đơn. Chọn một hóa đơn để tiếp tục.");
            },ex->status.setText(message(ex)));
        }
        class InvoiceData {
            HoaDon hd;KhachHang kh;Map<String,Integer> returned;
            Map<String,SanPham> products=new LinkedHashMap<>();
            Map<String,List<String>> serials=new LinkedHashMap<>();
        }
        void chooseInvoice(){
            int row=invoicesTable.getSelectedRow();if(row<0){status.setText("Hãy tìm và chọn một hóa đơn.");return;}
            String id=invoices.get(invoicesTable.convertRowIndexToModel(row)).getMaHD();
            work(this,()->{
                InvoiceData d=new InvoiceData();d.hd=controller.timHoaDon(id);d.kh=controller.layKhachHang(d.hd);
                d.returned=controller.laySoLuongDaTraCuaHoaDon(id);
                for(ChiTietHoaDon ct:d.hd.getDsChiTiet()){
                    SanPham sp=controller.timSanPham(ct.getSanPham().getMaSP());
                    if(sp==null)throw new IllegalArgumentException("Thiếu thông tin sản phẩm "+ct.getSanPham().getMaSP());d.products.put(ct.getSanPham().getMaSP(),sp);
                    d.serials.put(ct.getSanPham().getMaSP(), controller.laySerialsChuaTra(id, ct.getSanPham().getMaSP()));
                }return d;
            },this::applyInvoice,ex->status.setText(message(ex)));
        }
        void applyInvoice(InvoiceData d){
            invoice=d.hd;customer=d.kh;returns.clear();replacements.clear();returnCards.removeAll();replacementCards.removeAll();
            for(ChiTietHoaDon ct:invoice.getDsChiTiet()){
                int previous=d.returned.getOrDefault(ct.getSanPham().getMaSP(),0);
                ReturnRow r=new ReturnRow(ct,d.products.get(ct.getSanPham().getMaSP()),previous,d.serials.getOrDefault(ct.getSanPham().getMaSP(),List.of()));returns.add(r);returnCards.add(r.panel);returnCards.add(Box.createVerticalStrut(8));
            }
            selectedInfo.setText("Hóa đơn "+invoice.getMaHD()+"  |  "+(customer==null?"Khách lẻ":customer.getHoTen()+" · "+customer.getSoDienThoai()));
            personal.setSelected(true);refund.setSelected(true);reason.setText("");physicalCheck.setSelected(false);preview=null;showStep(2);
        }
        void updateMode(){
            if(technical.isSelected())exchange.setSelected(true);
            refund.setEnabled(!technical.isSelected());
            replacementSection.setVisible(exchange.isSelected());addReplacement.setVisible(!technical.isSelected());
            replacementCards.setVisible(!technical.isSelected());
            replacementHint.setText(technical.isSelected()?"Tự động giao cùng mã và số lượng đã chọn trả. Không thu thêm.":"Tìm bằng tên hoặc mã. Tổng số lượng nhận phải bằng số lượng trả.");
            preview=null;updateCounts();pages.revalidate();pages.repaint();
        }
        void updateCounts(){
            status.setText(" ");
            int a=returns.stream().filter(r->r.choose.isSelected()).mapToInt(r->(Integer)r.qty.getValue()).sum();
            int b=technical.isSelected()?a:replacements.values().stream().mapToInt(r->(Integer)r.qty.getValue()).sum();
            quantityHint.setText("Đã chọn trả: "+a+" sản phẩm"+(exchange.isSelected()?"   |   Hàng nhận: "+b+" sản phẩm":""));preview=null;
        }
        class ReturnRow {
            final SanPham product;final ChiTietHoaDon original;final int remaining;final List<String> soldSerials;
            final JCheckBox choose=new JCheckBox();final JSpinner qty;final JPanel panel=card();
            ReturnRow(ChiTietHoaDon ct,SanPham sp,int returned,List<String> soldSerials){
                product=sp;original=ct;remaining=Math.max(0,ct.getSoLuong()-returned);this.soldSerials=soldSerials;qty=new JSpinner(new SpinnerNumberModel(0,0,remaining,1));
                JPanel line=clear(new BorderLayout(12,0));JPanel text=vertical();
                choose.setText(sp.getTenSP());choose.setFont(font(16,true));choose.setOpaque(false);choose.setEnabled(remaining>0);
                BigDecimal actual = controller.giaThucTraMoiChiec(ct);
                text.add(choose);text.add(label(sp.getMaSP()+"  ·  Giá thực trả: "+money.format(actual)+"/SP",13,MUTED));
                text.add(label("Đã mua: "+ct.getSoLuong()+"    Đã trả: "+returned+"    Còn được trả: "+remaining,13,remaining>0?MUTED:new Color(170,60,40)));
                if (!soldSerials.isEmpty()) text.add(label("Serial còn hiệu lực: "+String.join(", ",soldSerials),12,MUTED));
                line.add(text,BorderLayout.CENTER);line.add(quantityControl(qty,remaining),BorderLayout.EAST);panel.add(line);
                panel.setMaximumSize(new Dimension(Integer.MAX_VALUE,110));
                choose.addActionListener(e->{qty.setValue(choose.isSelected()?Math.max(1,(Integer)qty.getValue()):0);updateCounts();});
                qty.addChangeListener(e->{choose.setSelected((Integer)qty.getValue()>0);updateCounts();});
            }
        }
        class ReplacementRow {
            final SanPham product;final JSpinner qty;final JPanel panel=card();
            ReplacementRow(SanPham sp,int count){
                product=sp;qty=new JSpinner(new SpinnerNumberModel(count,1,sp.getSoLuongTon(),1));
                JPanel line=clear(new BorderLayout(10,0));JPanel text=vertical();
                text.add(label(sp.getTenSP(),16,INK));text.add(label(sp.getMaSP()+"  ·  "+money.format(controller.giaBanGomVat(sp))+"/SP (gồm thuế)  ·  Tồn: "+sp.getSoLuongTon(),13,MUTED));
                JButton remove=button("Bỏ chọn",false);remove.addActionListener(e->{replacements.remove(sp.getMaSP());renderReplacements();});
                JPanel right=clear(new FlowLayout(FlowLayout.RIGHT,6,0));right.add(quantityControl(qty,sp.getSoLuongTon()));right.add(remove);
                line.add(text,BorderLayout.CENTER);line.add(right,BorderLayout.EAST);panel.add(line);qty.addChangeListener(e->updateCounts());
                panel.setMaximumSize(new Dimension(Integer.MAX_VALUE,100));
            }
        }
        void renderReplacements(){
            replacementCards.removeAll();for(ReplacementRow r:replacements.values()){replacementCards.add(r.panel);replacementCards.add(Box.createVerticalStrut(8));}
            updateCounts();replacementCards.revalidate();replacementCards.repaint();
        }
        List<ChiTietDoiTra> readRows(Map<String, List<String>> serialTheoSanPham){
            List<ChiTietDoiTra> rows=new ArrayList<>();
            for(ReturnRow r:returns)if(r.choose.isSelected()){
                try{r.qty.commitEdit();}catch(java.text.ParseException ex){throw new IllegalArgumentException("Số lượng trả phải là số nguyên hợp lệ.");}
                int n=(Integer)r.qty.getValue();if(n<=0||n>r.remaining)throw new IllegalArgumentException("Kiểm tra số lượng trả của "+r.product.getTenSP());
                ChiTietDoiTra returnLine=new ChiTietDoiTra(n,BigDecimal.ZERO,r.product,HINHTHUCDOITRA.TRA_HANG);
                if (!r.soldSerials.isEmpty()) {
                    String raw=JOptionPane.showInputDialog(this,"Nhập " + n + " serial hàng khách trả (phân cách bằng dấu phẩy/chấm phẩy):\n" + String.join(", ",r.soldSerials),"Xác nhận serial đổi trả",JOptionPane.QUESTION_MESSAGE);
                    if(raw==null)throw new IllegalArgumentException("Đã hủy nhập serial.");
                    List<String> picked=new ArrayList<>();for(String value:raw.split("[,;\\r\\n]+"))if(!value.trim().isEmpty())picked.add(value.trim());
                    if(picked.size()!=n)throw new IllegalArgumentException("Cần nhập đúng "+n+" serial cho "+r.product.getTenSP()+".");
                    serialTheoSanPham.put(r.product.getMaSP(), List.copyOf(picked));
                }
                rows.add(returnLine);
                if(technical.isSelected())rows.add(new ChiTietDoiTra(n,BigDecimal.ZERO,r.product,HINHTHUCDOITRA.DOI_HANG));
            }
            if(rows.isEmpty())throw new IllegalArgumentException("Bạn chưa chọn sản phẩm cần trả.");
            if(exchange.isSelected()&&!technical.isSelected()){
                if(replacements.isEmpty())throw new IllegalArgumentException("Chọn ít nhất một sản phẩm thay thế.");
                for(ReplacementRow r:replacements.values()){
                    try{r.qty.commitEdit();}catch(java.text.ParseException ex){throw new IllegalArgumentException("Số lượng nhận phải là số nguyên hợp lệ.");}
                    rows.add(new ChiTietDoiTra((Integer)r.qty.getValue(),BigDecimal.ZERO,r.product,HINHTHUCDOITRA.DOI_HANG));
                }
            }return rows;
        }
        void prepareReview(){
            try{
                Map<String, List<String>> serialTheoSanPham = new java.util.HashMap<>();
                List<ChiTietDoiTra> rows=readRows(serialTheoSanPham);boolean tech=technical.isSelected();
                // Chỉ dùng để tính tiền ở bản xem trước. Lưu bắt buộc lấy lý do thật từ ô nhập.
                String previewReason=reason.getText().trim().isEmpty()?"Bản xem trước, chưa nhập lý do":reason.getText().trim();
                work(this,()->controller.xemTruoc(invoice,employee,previewReason,tech,rows,serialTheoSanPham),p->{
                    draftRows=rows;draftSerials=Map.copyOf(serialTheoSanPham);draftTechnical=tech;preview=p;reviewModel.setRowCount(0);
                    for(ChiTietDoiTra ct:p.getDanhSachChiTiet())reviewModel.addRow(new Object[]{ct.getSanPham().getTenSP(),ct.getHinhThuc(),ct.getSoLuong(),money.format(ct.getThanhTien())});
                    returnMoney.setText("Giá trị hàng trả: "+money.format(p.getTongTienHangTra()));
                    replacementMoney.setText("Giá trị hàng nhận: "+money.format(p.getTongTienHangNhan()));
                    feeMoney.setText("Phí đổi trả"+(tech?" (miễn phí)":" (10%)")+": "+money.format(p.getPhiDoiTra()));
                    if(p.getTongTienHoan().signum()>0){settlementTitle.setText("HOÀN KHÁCH");settlementValue.setText(money.format(p.getTongTienHoan()));}
                    else if(p.getTienKhachTraThem().signum()>0){settlementTitle.setText("KHÁCH TRẢ THÊM");settlementValue.setText(money.format(p.getTienKhachTraThem()));}
                    else{settlementTitle.setText("KHÔNG PHÁT SINH THU / HOÀN");settlementValue.setText(money.format(BigDecimal.ZERO));}
                    reviewInfo.setText(invoice.getMaHD()+"  ·  "+(tech?"Đổi lỗi kỹ thuật":exchange.isSelected()?"Đổi hàng do nhu cầu cá nhân":"Trả hàng do nhu cầu cá nhân"));
                    physicalCheck.setSelected(false);showStep(3);
                },ex->status.setText(message(ex)));
            }catch(Exception ex){status.setText(message(ex));}
        }
        void saveReceipt(){
            String why=reason.getText().trim();
            if(why.isEmpty()){status.setText("Nhập lý do đổi trả trước khi lưu.");reason.requestFocusInWindow();return;}
            if(!physicalCheck.isSelected()){status.setText("Cần xác nhận đã kiểm tra hàng thực tế và điều kiện đổi trả.");return;}
            if(preview==null){status.setText("Hãy quay lại bước 2 để tính lại tiền.");return;}
            final PhieuDoiTra confirmedPreview=preview;
            work(this,()->controller.luuPhieuDaXem(invoice,employee,why,draftTechnical,draftRows,draftSerials,confirmedPreview),p->{
                saved=p;successPage.removeAll();successPage.setBorder(new EmptyBorder(45,28,30,28));
                successPage.add(label("Đã lưu phiếu đổi trả",27,GREEN));successPage.add(Box.createVerticalStrut(12));
                successPage.add(label("Mã phiếu: "+p.getMaPhieu(),20,INK));successPage.add(label(settlement(p),22,GREEN));
                successPage.add(Box.createVerticalStrut(12));successPage.add(label("Phiếu đã được ghi nhận. Thực hiện giao / nhận hàng và chứng từ theo quy trình.",14,MUTED));
                JPanel actions=clear(new FlowLayout(FlowLayout.LEFT,8,10));JButton view=button("Xem phiếu",false), another=button("Tạo yêu cầu mới",true);
                view.addActionListener(e->showReceipt(p));another.addActionListener(e->{dispose();new TaoPhieuDialog().setVisible(true);});actions.add(view);actions.add(another);successPage.add(actions);
                showStep(4);loadHistoryIfValid();
            },ex->status.setText("Chưa lưu được phiếu: "+message(ex)));
        }
        void closeDraft(){
            if(busy(this))return;
            if(saved==null&&invoice!=null){int result=JOptionPane.showConfirmDialog(this,"Hủy yêu cầu đang nhập? Dữ liệu chưa lưu sẽ bị bỏ.","Hủy đổi trả",JOptionPane.YES_NO_OPTION);if(result!=JOptionPane.YES_OPTION)return;}
            dispose();
        }

        class ProductPicker extends JDialog {
            final JTextField query=field(25);final JLabel hint=label("Tìm theo tên hoặc mã; chỉ chọn hàng còn tồn.",13,MUTED);
            final DefaultTableModel model=readOnly("Mã SP","Sản phẩm","Giá gồm thuế","Tồn kho");final JTable results=table(model);
            final JSpinner qty=new JSpinner(new SpinnerNumberModel(1,1,1,1));final JButton choose=button("Chọn sản phẩm",true);
            List<SanPham> products=new ArrayList<>();
            ProductPicker(){
                super(TaoPhieuDialog.this,"Chọn sản phẩm thay thế",true);
                JPanel p=new JPanel(new BorderLayout(0,12));p.setBackground(BG);p.setBorder(new EmptyBorder(18,18,18,18));
                JPanel top=vertical();JPanel searchLine=clear(new FlowLayout(FlowLayout.LEFT,8,0));JButton find=button("Tìm",false);
                searchLine.add(query);searchLine.add(find);top.add(searchLine);top.add(hint);
                JPanel footer=clear(new FlowLayout(FlowLayout.RIGHT,8,0));footer.add(label("Số lượng",14,INK));qty.setPreferredSize(new Dimension(85,34));footer.add(qty);
                JButton cancel=button("Hủy",false);footer.add(cancel);footer.add(choose);choose.setEnabled(false);
                p.add(top,BorderLayout.NORTH);p.add(scroll(results),BorderLayout.CENTER);p.add(footer,BorderLayout.SOUTH);setContentPane(p);
                find.addActionListener(e->searchProducts());query.addActionListener(e->searchProducts());cancel.addActionListener(e->dispose());
                results.getSelectionModel().addListSelectionListener(e->{
                    int r=results.getSelectedRow();boolean valid=r>=0;
                    if(valid){SanPham sp=products.get(results.convertRowIndexToModel(r));valid=sp.getPhanTramThue()!=null&&sp.getGiaBan()!=null;
                        if(valid)qty.setModel(new SpinnerNumberModel(1,1,sp.getSoLuongTon(),1));}
                    choose.setEnabled(valid);
                });
                choose.addActionListener(e->selectProduct());sizeDialog(this,900,520);
                SwingUtilities.invokeLater(this::searchProducts);
            }
            void searchProducts(){String q=query.getText().trim();work(this,()->controller.timKiemSanPham(q),rows->{
                products=rows;model.setRowCount(0);for(SanPham sp:rows)model.addRow(new Object[]{sp.getMaSP(),sp.getTenSP(),
                    sp.getGiaBan()==null||sp.getPhanTramThue()==null?"Chưa cấu hình giá/thuế":money.format(controller.giaBanGomVat(sp)),sp.getSoLuongTon()});
                choose.setEnabled(false);if(!rows.isEmpty())results.setRowSelectionInterval(0,0);
                hint.setText(rows.isEmpty()?"Không tìm thấy hàng đang bán còn tồn.":rows.size()+" kết quả (tối đa 50). Nhập cụ thể hơn nếu cần.");
            },ex->hint.setText(message(ex)));}
            void selectProduct(){
                try{
                    int row=results.getSelectedRow();if(row<0)return;qty.commitEdit();SanPham sp=products.get(results.convertRowIndexToModel(row));
                    if(sp.getGiaBan()==null||sp.getPhanTramThue()==null)throw new IllegalArgumentException("Sản phẩm chưa có cấu hình giá/thuế.");
                    int n=(Integer)qty.getValue();ReplacementRow old=replacements.get(sp.getMaSP());
                    if(old!=null)n+=(Integer)old.qty.getValue();if(n>sp.getSoLuongTon())throw new IllegalArgumentException("Tổng số lượng chọn vượt tồn kho.");
                    replacements.put(sp.getMaSP(),new ReplacementRow(sp,n));renderReplacements();dispose();
                }catch(Exception ex){hint.setText(message(ex));}
            }
        }
    }

    // ================= TIỆN ÍCH GIAO DIỆN =================
    static Font font(int size,boolean bold){return new Font("Segoe UI",bold?Font.BOLD:Font.PLAIN,size);}
    static JLabel label(String s,int size,Color color){JLabel l=new JLabel(s);l.setFont(font(size,size>=17));l.setForeground(color);l.setAlignmentX(Component.LEFT_ALIGNMENT);l.setMaximumSize(new Dimension(Integer.MAX_VALUE,l.getPreferredSize().height));return l;}
    static JTextField field(int columns){JTextField t=new JTextField(columns);t.setFont(font(14,false));t.setPreferredSize(new Dimension(t.getPreferredSize().width,36));return t;}
    static JTextArea textArea(int rows,int columns){JTextArea t=new JTextArea(rows,columns);t.setFont(font(14,false));t.setLineWrap(true);t.setWrapStyleWord(true);t.setBorder(new EmptyBorder(8,10,8,10));return t;}
    static JPanel clear(LayoutManager layout){JPanel p=new JPanel(layout);p.setOpaque(false);p.setAlignmentX(Component.LEFT_ALIGNMENT);return p;}
    static JPanel vertical(){JPanel p=clear(null);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setAlignmentX(Component.LEFT_ALIGNMENT);return p;}
    static JPanel card(){JPanel p=vertical();p.setOpaque(true);p.setBackground(Color.WHITE);p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),new EmptyBorder(12,14,12,14)));return p;}
    static JButton button(String text, boolean primary) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                Color background;
                if (!isEnabled()) {
                    background = new Color(235, 237, 240);
                } else if (getModel().isPressed()) {
                    background = primary ? new Color(235, 185, 35)
                            : new Color(225, 228, 232);
                } else if (getModel().isRollover()) {
                    background = primary ? new Color(255, 226, 122)
                            : new Color(255, 244, 202);
                } else {
                    background = primary ? new Color(255, 216, 82) : Color.WHITE;
                }

                g.setColor(background);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g.setColor(primary && isEnabled()
                        ? new Color(220, 181, 65) : LINE);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        // Paint the background here instead of relying on the Windows button theme.
        button.setFont(font(16, true));
        button.setForeground(INK);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setBorder(new EmptyBorder(11, 18, 11, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }
    static JRadioButton radio(String s,boolean selected){JRadioButton r=new JRadioButton(s,selected);r.setOpaque(false);r.setFont(font(14,false));return r;}
    static JScrollPane scroll(Component c){JScrollPane s=new JScrollPane(c);s.setBorder(BorderFactory.createLineBorder(LINE));s.getViewport().setBackground(Color.WHITE);s.getVerticalScrollBar().setUnitIncrement(18);s.setAlignmentX(Component.LEFT_ALIGNMENT);return s;}
    static DefaultTableModel readOnly(String... cols){return new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int r,int c){return false;}};}
    static JTable table(DefaultTableModel m){JTable t=new JTable(m);t.setFont(font(14,false));t.setRowHeight(44);t.setShowGrid(false);t.setIntercellSpacing(new Dimension(0,0));t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setAutoCreateRowSorter(true);t.getTableHeader().setReorderingAllowed(false);t.getTableHeader().setFont(font(14,true));t.getTableHeader().setBackground(PALE);t.getTableHeader().setPreferredSize(new Dimension(0,44));t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){@Override public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int col){super.getTableCellRendererComponent(table,value,selected,focus,row,col);setBorder(new EmptyBorder(0,9,0,9));if(!selected){setBackground(row%2==0?Color.WHITE:new Color(245,248,246));setForeground(INK);}return this;}});return t;}
    static LocalDate parseDate(JTextField f){String s=f.getText().trim();if(s.isEmpty())return null;try{return LocalDate.parse(s,DATE);}catch(Exception ex){throw new IllegalArgumentException("Nhập ngày theo dd/MM/yyyy.");}}
    static String message(Throwable ex){return ex.getMessage()==null?ex.toString():ex.getMessage();}
    static void sizeDialog(JDialog d,int w,int h){Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();d.setSize(Math.min(w,screen.width-60),Math.min(h,screen.height-90));d.setLocationRelativeTo(d.getOwner());}
    static JPanel quantityControl(JSpinner s,int max){
        JPanel p=clear(new FlowLayout(FlowLayout.RIGHT,5,0));JButton minus=button("−",false), plus=button("+",false);
        s.setFont(font(15,false));s.setPreferredSize(new Dimension(72,36));s.setEnabled(max>0);minus.setEnabled(max>0);plus.setEnabled(max>0);
        minus.addActionListener(e->{try{s.commitEdit();int n=(Integer)s.getValue();Number min=(Number)((SpinnerNumberModel)s.getModel()).getMinimum();if(n>min.intValue())s.setValue(n-1);}catch(Exception ex){Toolkit.getDefaultToolkit().beep();}});
        plus.addActionListener(e->{try{s.commitEdit();int n=(Integer)s.getValue();if(n<max)s.setValue(n+1);}catch(Exception ex){Toolkit.getDefaultToolkit().beep();}});
        p.add(minus);p.add(s);p.add(plus);return p;
    }
    static boolean busy(Component c){Window w=c instanceof Window?(Window)c:SwingUtilities.getWindowAncestor(c);return BUSY.containsKey(w);}
    static void lock(Component c,Map<Component,Boolean> states){states.put(c,c.isEnabled());c.setEnabled(false);if(c instanceof Container)for(Component child:((Container)c).getComponents())lock(child,states);}
    static <T> void work(Component owner,Callable<T> task,Consumer<T> done,Consumer<Throwable> fail){
        Window w=owner instanceof Window?(Window)owner:SwingUtilities.getWindowAncestor(owner);if(w==null||BUSY.containsKey(w))return;
        BUSY.put(w,true);Map<Component,Boolean> states=new IdentityHashMap<>();
        Container root=w instanceof RootPaneContainer?((RootPaneContainer)w).getContentPane():w;lock(root,states);
        Cursor cursor=w.getCursor();w.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        int close=w instanceof JDialog?((JDialog)w).getDefaultCloseOperation():-1;
        if(w instanceof JDialog)((JDialog)w).setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        new SwingWorker<T,Void>(){
            @Override protected T doInBackground()throws Exception{return task.call();}
            @Override protected void done(){
                states.forEach(Component::setEnabled);BUSY.remove(w);w.setCursor(cursor);
                if(w instanceof JDialog)((JDialog)w).setDefaultCloseOperation(close);
                if(!w.isDisplayable())return;
                try{done.accept(get());}catch(InterruptedException ex){Thread.currentThread().interrupt();fail.accept(ex);}
                catch(ExecutionException ex){fail.accept(ex.getCause());}catch(Exception ex){fail.accept(ex);}
            }
        }.execute();
    }
    private static String maKhachHang(DTO.HoaDonTraCuu hd) { return hd==null?null:hd.getMaKH(); }
    private static String maKhachHang(HoaDon hd) {
        return hd == null || hd.getKhachHang() == null ? null : hd.getKhachHang().getMaKH();
    }
}
