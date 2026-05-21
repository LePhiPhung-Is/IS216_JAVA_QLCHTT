package src.view;

import src.dao.SanPhamDAO;
import src.model.SanPham;
import src.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class DeXuatPanel extends JPanel {

    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final NumberFormat currencyVN = NumberFormat.getCurrencyInstance(Locale.of("vi", "VN"));

    private JPanel gridPanel;
    
    // Khai báo biến để nhận Mã KH từ KhachHang_UI truyền sang
    // Sửa thành mã KH bạn muốn test hiện có trong Database
private String currentMaKH = "KH1779215156839";

    // BỔ SUNG THAM SỐ String maKH VÀO CONSTRUCTOR
    public DeXuatPanel(String maKH) {
        this.currentMaKH = maKH; // Gán mã KH vào biến cục bộ

        setLayout(new BorderLayout(0, 20));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // ===== TIÊU ĐỀ =====
        JLabel lblTitle = new JLabel("✨ SẢN PHẨM CAO CẤP DÀNH CHO BẠN ✨", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(5, 5, 5));
        add(lblTitle, BorderLayout.NORTH);

        // ===== LƯỚI SẢN PHẨM =====
        gridPanel = new JPanel(new GridLayout(0, 4, 20, 20)); 
        gridPanel.setBackground(MAIN_BG);
        
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        
        add(scrollPane, BorderLayout.CENTER);

        loadDeXuatSanPham();
    }

    private void loadDeXuatSanPham() {
        List<SanPham> dsDeXuat = new SanPhamDAO().getSanPhamDeXuat();
        
        if (dsDeXuat.isEmpty()) {
            gridPanel.add(new JLabel("Chưa có sản phẩm nào để đề xuất..."));
            return;
        }

        for (SanPham sp : dsDeXuat) {
            gridPanel.add(createProductCard(sp));
        }
    }

    private JPanel createProductCard(SanPham sp) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                new EmptyBorder(10, 10, 10, 10)
        ));

        // 1. Phần Ảnh 
        JLabel lblAnh = new JLabel();
        lblAnh.setHorizontalAlignment(SwingConstants.CENTER);
        lblAnh.setPreferredSize(new Dimension(200, 200));
        lblAnh.setIcon(loadAndResizeImage(sp.getHinhAnh(), 200, 200));
        card.add(lblAnh, BorderLayout.NORTH);

        // 2. Phần Thông tin 
        JPanel pnlInfo = new JPanel(new GridLayout(4, 1, 0, 5));
        pnlInfo.setBackground(Color.WHITE);
        
        JLabel lblTen = new JLabel(sp.getTenSP());
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTen.setForeground(new Color(30, 30, 30));
        
        JLabel lblGia = new JLabel(currencyVN.format(sp.getGiaBan()));
        lblGia.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblGia.setForeground(new Color(220, 53, 69)); 
        
        JLabel lblChiTiet = new JLabel("Size: " + sp.getKichCo() + " | Màu: " + sp.getMauSac());
        lblChiTiet.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblChiTiet.setForeground(Color.GRAY);
        
        JLabel lblKho = new JLabel("Kho: " + sp.getSoLuongTon() + " SP");
        lblKho.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblKho.setForeground(new Color(150, 150, 150));

        pnlInfo.add(lblTen);
        pnlInfo.add(lblGia);
        pnlInfo.add(lblChiTiet);
        pnlInfo.add(lblKho);
        
        card.add(pnlInfo, BorderLayout.CENTER);

        // 3. NÚT THÊM VÀO GIỎ HÀNG
        JButton btnAddCart = new JButton("🛒 THÊM VÀO GIỎ");
        btnAddCart.setBackground(BRAND_GOLD);
        btnAddCart.setForeground(Color.BLACK);
        btnAddCart.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAddCart.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        if (sp.getSoLuongTon() <= 0) {
            btnAddCart.setText("ĐÃ HẾT HÀNG");
            btnAddCart.setEnabled(false);
            btnAddCart.setBackground(Color.LIGHT_GRAY);
        } else {
            btnAddCart.addActionListener(e -> xuLyThemVaoGioHang(sp));
        }
        
        card.add(btnAddCart, BorderLayout.SOUTH);

        return card;
    }

    private void xuLyThemVaoGioHang(SanPham sp) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // 1. Kiểm tra Giỏ Hàng
            String sqlCheckGio = "SELECT MaGH FROM GIOHANG WHERE MaKH = ?";
            PreparedStatement psCheck = conn.prepareStatement(sqlCheckGio);
            psCheck.setString(1, currentMaKH);
            ResultSet rsGio = psCheck.executeQuery();
            
            String maGH = "";
            if (rsGio.next()) {
                maGH = rsGio.getString("MaGH"); 
            } else {
                maGH = "GH" + System.currentTimeMillis(); 
                String sqlTaoGio = "INSERT INTO GIOHANG (MaGH, MaKH) VALUES (?, ?)";
                PreparedStatement psTao = conn.prepareStatement(sqlTaoGio);
                psTao.setString(1, maGH);
                psTao.setString(2, currentMaKH);
                psTao.executeUpdate();
            }

            // 2. Thêm vào Chi Tiết Giỏ
            // 2. Kiểm tra Chi Tiết Giỏ
String sqlCheckChiTiet = "SELECT SoLuong FROM CHITIET_GIOHANG WHERE MaGH = ? AND MaSP = ?";
PreparedStatement psCheckCT = conn.prepareStatement(sqlCheckChiTiet);
psCheckCT.setString(1, maGH);
psCheckCT.setString(2, sp.getMaSP());
ResultSet rsCT = psCheckCT.executeQuery();

if (rsCT.next()) {
    // SẢN PHẨM ĐÃ CÓ TRONG GIỎ -> BÁO LỖI VÀ DỪNG LẠI
    JOptionPane.showMessageDialog(this, 
        "Sản phẩm [" + sp.getTenSP() + "] đã có trong giỏ hàng!\nBạn có thể thay đổi số lượng ở tab Giỏ Hàng.", 
        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
} else {
    // CHƯA CÓ THÌ THÊM MỚI VỚI SỐ LƯỢNG 1
    String sqlInsertCT = "INSERT INTO CHITIET_GIOHANG (MaGH, MaSP, SoLuong) VALUES (?, ?, 1)";
    PreparedStatement psIns = conn.prepareStatement(sqlInsertCT);
    psIns.setString(1, maGH);
    psIns.setString(2, sp.getMaSP());
    psIns.executeUpdate();
    
    JOptionPane.showMessageDialog(this, "Đã thêm [" + sp.getTenSP() + "] vào giỏ hàng!\nHãy sang tab 'ĐẶT HÀNG' để thanh toán nhé.");
}
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi kết nối CSDL khi thêm vào giỏ hàng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ImageIcon loadAndResizeImage(String imgName, int w, int h) {
        try {
            String path = "src/assets/product_images/" + imgName;
            ImageIcon icon = new ImageIcon(path);
            if (icon.getImageLoadStatus() == MediaTracker.ERRORED) {
                return new ImageIcon(new ImageIcon("src/assets/product_images/no_image.png")
                        .getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
            }
            return new ImageIcon(icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        } catch (Exception e) {
            return null;
        }
    }
}