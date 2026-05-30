package src.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.DecimalFormat;
/**
 * Chức năng: Lập phiếu nhập kho - BEAUTY SHOP
 * Sinh viên thực hiện: ĐOÀN XUÂN CHIẾN - MSSV: 24520217
 */
public class LapPhieuNhapKho extends JPanel {
    private JComboBox<String> cbNCC, cbSanPham;
    private JTextField txtSoLuong, txtDonGia, txtTongTienPhieu;
    private JTable tableDetails, tablePhieuNhap;
private DefaultTableModel modelDetails, modelPhieuNhap;
    private JButton btnAddToList, btnDeleteFromList, btnComplete;

    // Màu sắc đồng bộ với UI chung của Chiến
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final Color MAIN_BG = new Color(244, 247, 246);

    

    public LapPhieuNhapKho() {
        setLayout(new BorderLayout(20, 20));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(20, 30, 20, 30));

        initComponents();
        loadNCCData();
        loadProductData();
        loadPhieuNhapGanDay();
        
    }
private String formatMoney(double value) {
    return new DecimalFormat("#,###").format(value);
}

private double parseMoney(String text) {
    return Double.parseDouble(text.replace(",", "").replace(" VNĐ", "").trim());
}
    private void initComponents() {
        // --- Header ---
        JLabel title = new JLabel("LẬP PHIẾU NHẬP KHO");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        // --- Form nhập liệu ---
        JPanel pnlInput = new JPanel(new GridLayout(2, 4, 15, 15));
        pnlInput.setBackground(MAIN_BG);
        pnlInput.setBorder(new TitledBorder(BorderFactory.createLineBorder(BRAND_GOLD), "Thông tin hàng nhập"));

        pnlInput.add(new JLabel("Nhà Cung Cấp:"));
        cbNCC = new JComboBox<>();
        pnlInput.add(cbNCC);

        pnlInput.add(new JLabel("Sản Phẩm:"));
        cbSanPham = new JComboBox<>();
        pnlInput.add(cbSanPham);

        pnlInput.add(new JLabel("Số Lượng:"));
        txtSoLuong = new JTextField();
        pnlInput.add(txtSoLuong);

        pnlInput.add(new JLabel("Đơn Giá Nhập:"));
        txtDonGia = new JTextField();
        pnlInput.add(txtDonGia);

        // --- Bảng danh sách sản phẩm chờ nhập ---
        String[] columns = {"Mã SP", "Tên Sản Phẩm", "Số Lượng", "Đơn Giá", "Thành Tiền"};
        modelDetails = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableDetails = new JTable(modelDetails);
        tableDetails.setRowHeight(30);
        
        JPanel pnlCenter = new JPanel(new BorderLayout(0, 15));
        pnlCenter.setBackground(MAIN_BG);
        pnlCenter.add(pnlInput, BorderLayout.NORTH);

// Bảng chi tiết phiếu đang lập
JPanel pnlDangLap = new JPanel(new BorderLayout());
pnlDangLap.setBackground(MAIN_BG);
pnlDangLap.setBorder(new TitledBorder(
        BorderFactory.createLineBorder(BRAND_GOLD),
        "Danh sách sản phẩm trong phiếu đang lập"
));
pnlDangLap.add(new JScrollPane(tableDetails), BorderLayout.CENTER);

// Bảng phiếu nhập đã lập
String[] colsPN = {"Mã PN", "Mã NV", "Mã NCC", "Ngày nhập", "Tổng tiền", "Ghi chú"};
modelPhieuNhap = new DefaultTableModel(colsPN, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};
tablePhieuNhap = new JTable(modelPhieuNhap);
tablePhieuNhap.setRowHeight(28);

JPanel pnlDaLap = new JPanel(new BorderLayout());
pnlDaLap.setBackground(MAIN_BG);
pnlDaLap.setBorder(new TitledBorder(
        BorderFactory.createLineBorder(BRAND_GOLD),
        "Danh sách phiếu nhập đã lập"
));
pnlDaLap.add(new JScrollPane(tablePhieuNhap), BorderLayout.CENTER);

// Chia đôi màn hình: trên là phiếu đang lập, dưới là phiếu đã lập
JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pnlDangLap, pnlDaLap);
splitPane.setDividerLocation(260);
splitPane.setResizeWeight(0.55);

pnlCenter.add(splitPane, BorderLayout.CENTER);
add(pnlCenter, BorderLayout.CENTER);

        // --- Bottom: Tổng tiền & Nút bấm ---
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(MAIN_BG);

        JPanel pnlTotal = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlTotal.setBackground(MAIN_BG);
        pnlTotal.add(new JLabel("Tổng tiền phiếu: "));
        txtTongTienPhieu = new JTextField("0", 15);
        txtTongTienPhieu.setEditable(false);
        txtTongTienPhieu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pnlTotal.add(txtTongTienPhieu);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        pnlButtons.setBackground(MAIN_BG);
        
        btnAddToList = new JButton("Thêm sản phẩm");
        
        // --- NÚT XÓA SẢN PHẨM ---
        btnDeleteFromList = new JButton("Xóa SP khỏi phiếu");
        btnDeleteFromList.setBackground(new Color(220, 53, 69)); // Màu đỏ cảnh báo
        btnDeleteFromList.setForeground(Color.BLACK);
        btnDeleteFromList.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        btnComplete = new JButton("Xác nhận nhập kho");
        btnComplete.setBackground(BRAND_GOLD);
        btnComplete.setForeground(Color.BLACK);
        btnComplete.setFont(new Font("Segoe UI", Font.BOLD, 13));

        pnlButtons.add(btnAddToList);
        pnlButtons.add(btnDeleteFromList); // Thêm nút xóa vào giao diện
        pnlButtons.add(btnComplete);

        pnlFooter.add(pnlTotal, BorderLayout.WEST);
        pnlFooter.add(pnlButtons, BorderLayout.EAST);
        add(pnlFooter, BorderLayout.SOUTH);

        // --- Sự kiện ---
        btnAddToList.addActionListener(e -> addRowToTable());
        
        // Sự kiện Xóa SP
        btnDeleteFromList.addActionListener(e -> {
            int selectedRow = tableDetails.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm trong bảng để xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String tenSP = modelDetails.getValueAt(selectedRow, 1).toString();
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Bạn có chắc chắn muốn bỏ [" + tenSP + "] ra khỏi phiếu nhập kho không?", 
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
                    
            if (confirm == JOptionPane.YES_OPTION) {
                modelDetails.removeRow(selectedRow); // Xóa dòng khỏi bảng
                updateTotal(); // Cập nhật lại tổng tiền
            }
        });
        
        btnComplete.addActionListener(e -> saveToDatabase());
    }

    private void loadNCCData() {
        try (Connection conn = src.database.DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MANCC || ' - ' || TENNCC as NCC FROM NHACUNGCAP")) {
            cbNCC.removeAllItems();
            while (rs.next()) cbNCC.addItem(rs.getString("NCC"));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadProductData() {
        try (Connection conn = src.database.DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MASP || ' - ' || TENSP as SP FROM SANPHAM")) {
            cbSanPham.removeAllItems();
            while (rs.next()) cbSanPham.addItem(rs.getString("SP"));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void addRowToTable() {
        try {
            if (txtSoLuong.getText().isEmpty() || txtDonGia.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Số lượng và Đơn giá!");
                return;
            }
            String spInfo = cbSanPham.getSelectedItem().toString();
            String maSP = spInfo.split(" - ")[0];
            String tenSP = spInfo.split(" - ")[1];
            int sl = Integer.parseInt(txtSoLuong.getText());
            double gia = Double.parseDouble(txtDonGia.getText());
            double thanhTien = sl * gia;

            // Kiểm tra xem sản phẩm đã có trong bảng chưa, nếu có thì cộng dồn số lượng
            boolean daTonTai = false;
            for (int i = 0; i < modelDetails.getRowCount(); i++) {
                if (modelDetails.getValueAt(i, 0).toString().equals(maSP)) {
                    int slCu = Integer.parseInt(modelDetails.getValueAt(i, 2).toString());
                    int slMoi = slCu + sl;
                    modelDetails.setValueAt(slMoi, i, 2); // Cập nhật số lượng
                    modelDetails.setValueAt(gia, i, 3); // Cập nhật đơn giá mới nhất
                    modelDetails.setValueAt(slMoi * gia, i, 4); // Cập nhật thành tiền
                    daTonTai = true;
                    break;
                }
            }

            if (!daTonTai) {
                modelDetails.addRow(new Object[]{maSP, tenSP, sl, gia, thanhTien});
            }
            
            updateTotal();
            
            txtSoLuong.setText("");
            txtDonGia.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng và Đơn giá phải là số!");
        }
    }

    private void updateTotal() {
    double total = 0;
    for (int i = 0; i < modelDetails.getRowCount(); i++) {
        total += parseMoney(modelDetails.getValueAt(i, 4).toString());
    }
    txtTongTienPhieu.setText(formatMoney(total));
}

    private void saveToDatabase() {
        // 1. Kiểm tra danh sách chờ nhập kho trên giao diện
        if (tableDetails.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Danh sách chờ nhập kho đang trống!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Thu thập thông tin từ giao diện
        String selectedNCC = cbNCC.getSelectedItem().toString();
        String maNCC = selectedNCC.split(" - ")[0].trim();
        
        String maNV = "NV01"; 
        
        String ghiChu = "Nhập kho sản phẩm từ giao diện ứng dụng";
        double total = parseMoney(txtTongTienPhieu.getText());

        // 3. Khởi tạo đối tượng DAO
        src.dao.PhieuNhapDAO phieuNhapDAO = new src.dao.PhieuNhapDAO();
        
        boolean thongQua = phieuNhapDAO.luuPhieuNhap(maNV, maNCC, total, ghiChu, tableDetails);

        // 4. Nếu thành công, Reset UI
        if (thongQua) {
    modelDetails.setRowCount(0); 
    txtTongTienPhieu.setText("0"); 
    txtSoLuong.setText("");
    txtDonGia.setText("");

    loadPhieuNhapGanDay();

    JOptionPane.showMessageDialog(this, "Lập phiếu nhập kho thành công! Phiếu đã được lưu và hiển thị ở bảng bên dưới.");
}
    }
    private void loadPhieuNhapGanDay() {
    if (modelPhieuNhap == null) return;

    modelPhieuNhap.setRowCount(0);

    String sql = """
        SELECT MaPN, MaNV, MaNCC, NgayNhap, TongTien, GhiChu
        FROM PHIEUNHAP
        ORDER BY NgayNhap DESC, MaPN DESC
    """;

    try (Connection conn = src.database.DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            modelPhieuNhap.addRow(new Object[]{
                    rs.getString("MaPN"),
                    rs.getString("MaNV"),
                    rs.getString("MaNCC"),
                    rs.getTimestamp("NgayNhap"),
                    formatMoney(rs.getDouble("TongTien")),
                    rs.getString("GhiChu")
            });
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
                this,
                "Lỗi tải danh sách phiếu nhập: " + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
}