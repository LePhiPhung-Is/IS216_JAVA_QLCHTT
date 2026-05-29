package src.view;

import src.database.DatabaseConnection;
import src.model.TaiKhoan; // Thêm import model TaiKhoan

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Thống kê hàng tồn - BEAUTY SHOP
 * Sinh viên thực hiện: ĐOÀN XUÂN CHIẾN - MSSV: 24520217
 */
public class ThongKeHangTon extends JPanel {
    
    // Thêm biến lưu trữ tài khoản
    private TaiKhoan tkDangNhap; 
    
    private JComboBox<String> cbDanhMuc;
    private JButton btnThongKe, btnXuatBaoCao;
    private JTable tableKetQua;
    private DefaultTableModel model;
private JLabel lblTongSoLuong;

private static final int NGUONG_CANH_BAO = 5;
private final Color BRAND_GOLD = new Color(212, 175, 55);

    // Cập nhật Constructor nhận vào đối tượng TaiKhoan
    public ThongKeHangTon(TaiKhoan tk) {
        this.tkDangNhap = tk;
        
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(244, 247, 246));
        initComponents();
        
        // Nạp danh mục từ DB ngay khi khởi tạo
        loadComboBox(); 
        // Chạy thống kê mặc định lần đầu
        queryStockNow(); 
    }

    private void initComponents() {
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlHeader.setOpaque(false);

        pnlHeader.add(new JLabel("Lọc theo danh mục:"));
        
        // Khởi tạo ComboBox rỗng, dữ liệu sẽ được load từ DB
        cbDanhMuc = new JComboBox<>();
        cbDanhMuc.setPreferredSize(new Dimension(180, 30));
        pnlHeader.add(cbDanhMuc);

        btnThongKe = new JButton("Cập nhật dữ liệu");
        btnThongKe.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnThongKe.setBackground(Color.BLACK);
        btnThongKe.setForeground(Color.WHITE);
        btnThongKe.setPreferredSize(new Dimension(150, 30));
        btnThongKe.setFocusPainted(false);
        btnThongKe.setBorderPainted(false);
        pnlHeader.add(btnThongKe);

        btnXuatBaoCao = new JButton("Xuất báo cáo");
        btnXuatBaoCao.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnXuatBaoCao.setBackground(BRAND_GOLD);
        btnXuatBaoCao.setForeground(Color.BLACK); 
        btnXuatBaoCao.setPreferredSize(new Dimension(120, 30));
        btnXuatBaoCao.setFocusPainted(false);
        btnXuatBaoCao.setBorderPainted(false);
        pnlHeader.add(btnXuatBaoCao);

        add(pnlHeader, BorderLayout.NORTH);

        String[] columns = {"STT", "Mã Sản Phẩm", "Tên Sản Phẩm", "Số Lượng Tồn Kho", "Cảnh Báo"};
        model = new DefaultTableModel(columns, 0) {
            @Override 
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tableKetQua = new JTable(model);
tableKetQua.setRowHeight(35);
tableKetQua.setFont(new Font("Segoe UI", Font.PLAIN, 14));

// Tô màu đỏ cho sản phẩm sắp hết hàng
tableKetQua.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        Component c = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        int modelRow = table.convertRowIndexToModel(row);

        try {
            // Cột 3 là "Số Lượng Tồn Kho"
            int soLuongTon = Integer.parseInt(
                    table.getModel().getValueAt(modelRow, 3).toString()
            );

            if (!isSelected) {
                if (soLuongTon == 0) {
                    c.setBackground(new Color(255, 120, 120)); // hết hàng
                    c.setForeground(Color.BLACK);
                } else if (soLuongTon <= NGUONG_CANH_BAO) {
                    c.setBackground(new Color(255, 210, 210)); // sắp hết hàng
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
            }
        } catch (Exception ex) {
            if (!isSelected) {
                c.setBackground(Color.WHITE);
                c.setForeground(Color.BLACK);
            }
        }

        return c;
    }
});

add(new JScrollPane(tableKetQua), BorderLayout.CENTER);

        lblTongSoLuong = new JLabel("Tổng số lượng tồn kho: 0");
        lblTongSoLuong.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTongSoLuong.setForeground(new Color(178, 34, 34));
        lblTongSoLuong.setBorder(new EmptyBorder(10, 0, 0, 0));
        add(lblTongSoLuong, BorderLayout.SOUTH);

        btnThongKe.addActionListener(e -> queryStockNow());
        btnXuatBaoCao.addActionListener(e -> moCuaSoXemTruoc());
    }

    /**
     * TẢI DANH MỤC ĐỘNG TỪ DATABASE
     */
    private void loadComboBox() {
        cbDanhMuc.removeAllItems();
        cbDanhMuc.addItem("Tất cả");
        
        String sql = "SELECT TENDM FROM DANHMUC ORDER BY MADM ASC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                cbDanhMuc.addItem(rs.getString("TENDM"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi nạp danh mục: " + ex.getMessage());
        }
    }

    /**
     * CẬP NHẬT TRUY VẤN VỚI CẤU TRÚC BẢNG TRUNG GIAN N-N
     */
    private void queryStockNow() {
        model.setRowCount(0);
        int tong = 0;
        int stt = 1;
        String selected = (String) cbDanhMuc.getSelectedItem();

        // BUG FIX 1: Tách rõ 2 câu SQL, tránh nối chuỗi lỗi khoảng trắng
        final String sqlAll = 
            "SELECT s.MaSP, s.TenSP, s.SoLuongTon " +
            "FROM SANPHAM s " +
            "ORDER BY s.SoLuongTon DESC";

        final String sqlFiltered =
                "SELECT s.MaSP, s.TenSP, s.SoLuongTon " +
                "FROM SANPHAM s " +
                "JOIN DANHMUC d ON s.MaDM = d.MaDM " + // Nối trực tiếp, bỏ bảng trung gian đi
                "WHERE d.TenDM = ? " +           
                "ORDER BY s.SoLuongTon DESC";

        boolean isFiltered = selected != null && !selected.equals("Tất cả");
        String sql = isFiltered ? sqlFiltered : sqlAll;

        // BUG FIX 2: Gom Connection + PreparedStatement + ResultSet vào 1 try-with-resources
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
        ) {
            if (isFiltered) {
                pstmt.setString(1, selected);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int sl = rs.getInt("SoLuongTon");
                    tong += sl;
                    String canhBao;
if (sl == 0) {
    canhBao = "Hết hàng";
} else if (sl <= NGUONG_CANH_BAO) {
    canhBao = "Sắp hết hàng";
} else {
    canhBao = "Còn hàng";
}

model.addRow(new Object[]{
    stt++,
    rs.getString("MaSP"),
    rs.getString("TenSP"),
    sl,
    canhBao
});
                }
            }

            lblTongSoLuong.setText("Tổng số lượng tồn kho hiện tại: " + tong);

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật dữ liệu: " + ex.getMessage());
        }
    }

    private void moCuaSoXemTruoc() {
        JDialog dialog = new JDialog((Frame) null, "Xem trước báo cáo tồn kho", true);
        dialog.setSize(850, 650); 
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(15, 15));

        JEditorPane txtPreview = new JEditorPane();
        txtPreview.setContentType("text/html");
        txtPreview.setEditable(false);
        txtPreview.setText(generatePreviewContent());

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));

        JButton btnUpdate = new JButton("Cập nhật Preview");
        btnUpdate.setBackground(BRAND_GOLD);
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setPreferredSize(new Dimension(150, 35));
        btnUpdate.setBorderPainted(false);

        JButton btnSave = new JButton("Xác nhận Lưu (.csv)");
        btnSave.setBackground(Color.BLACK);
        btnSave.setForeground(Color.WHITE);
        btnSave.setPreferredSize(new Dimension(160, 35));
        btnSave.setBorderPainted(false);

        pnlBottom.add(btnUpdate);
        pnlBottom.add(btnSave);

        btnUpdate.addActionListener(e -> {
            txtPreview.setText(generatePreviewContent());
            txtPreview.setCaretPosition(0);
        });

        btnSave.addActionListener(e -> {
            xuatFile(generateCSVContent());
            dialog.dispose();
        });

        dialog.add(new JScrollPane(txtPreview), BorderLayout.CENTER);
        dialog.add(pnlBottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private String generatePreviewContent() {
        String ngayGioHienTai = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
        
        // Lấy tên nhân viên tự động từ tài khoản đăng nhập
        String tenNV = (tkDangNhap != null && tkDangNhap.getTenNV() != null) ? tkDangNhap.getTenNV() : "Chưa có tên";
        
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family: Arial; padding: 20px;'>");
        sb.append("<div style='text-align: center;'>");
        sb.append("<h2 style='color: #D4AF37;'>CỬA HÀNG BEAUTY SHOP</h2>");
        sb.append("<h3>BÁO CÁO TỒN KHO THỜI ĐIỂM HIỆN TẠI</h3>");
        sb.append("<p><i>Dữ liệu cập nhật lúc: ").append(ngayGioHienTai).append("</i></p></div><hr/>");
        sb.append("<table width='100%' border='1' cellspacing='0' cellpadding='8' style='border-collapse: collapse;'>");
        sb.append("<tr bgcolor='#f2f2f2'><th>STT</th><th>Mã SP</th><th>Tên Sản Phẩm</th><th>Số Lượng Tồn</th></tr>");
        for (int i = 0; i < model.getRowCount(); i++) {
            sb.append("<tr><td align='center'>").append(model.getValueAt(i, 0)).append("</td><td>")
              .append(model.getValueAt(i, 1)).append("</td><td>").append(model.getValueAt(i, 2))
              .append("</td><td align='right'>").append(model.getValueAt(i, 3)).append("</td></tr>");
        }
        sb.append("</table>");
        sb.append("<div style='text-align: right; margin-top: 30px;'>");
        sb.append("<p><b>").append(lblTongSoLuong.getText()).append("</b></p>");
        // Thay chữ cứng bằng biến Tên NV
        sb.append("<p>Người lập biểu: <b>").append(tenNV).append("</b></p></div></body></html>");
        return sb.toString();
    }

    private String generateCSVContent() {
        String ngayGio = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
        
        // Lấy tên nhân viên tự động từ tài khoản đăng nhập
        String tenNV = (tkDangNhap != null && tkDangNhap.getTenNV() != null) ? tkDangNhap.getTenNV() : "Chưa có tên";
        
        StringBuilder sb = new StringBuilder();
        sb.append("CỬA HÀNG BEAUTY SHOP\nBÁO CÁO TỒN KHO HIỆN TẠI\nThời điểm: ").append(ngayGio).append("\n\n");
        sb.append("STT,Mã SP,Tên Sản Phẩm,Số Lượng Tồn\n");
        for (int i = 0; i < model.getRowCount(); i++) {
            sb.append(model.getValueAt(i, 0)).append(",").append(model.getValueAt(i, 1)).append(",")
              .append(model.getValueAt(i, 2)).append(",").append(model.getValueAt(i, 3)).append("\n");
        }
        sb.append("\n").append(lblTongSoLuong.getText()).append("\nNgười lập biểu: ").append(tenNV).append("\n");
        return sb.toString();
    }

    private void xuatFile(String content) {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(fc.getSelectedFile().getAbsolutePath() + ".csv"), StandardCharsets.UTF_8))) {
                bw.write('\ufeff'); // BOM cho UTF-8 để Excel đọc tiếng Việt không bị lỗi font
                bw.write(content);
                JOptionPane.showMessageDialog(this, "Đã lưu báo cáo thành công!");
            } catch (Exception ex) { 
                ex.printStackTrace(); 
                JOptionPane.showMessageDialog(this, "Lỗi khi lưu file! Có thể file đang được mở bởi chương trình khác.", "Lỗi Lưu File", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}