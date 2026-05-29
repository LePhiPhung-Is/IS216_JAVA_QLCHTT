package src.view;

import src.model.TaiKhoan; // Nhúng Model TaiKhoan vào

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import src.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class NV_Kho_UI extends JFrame {

    // ================= MÀU GIAO DIỆN =================
    private final Color SIDEBAR_BG = new Color(5, 5, 5);
    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final Color TEXT_LIGHT = new Color(209, 209, 209);
    private final Color HOVER_BG = new Color(26, 26, 26);
    private final Color DIVIDER_COLOR = new Color(51, 51, 51);

    // ================= CARD LAYOUT =================
    private CardLayout cardLayout;
    private JPanel content;
    
    // BIẾN LƯU TRỮ TÀI KHOẢN ĐANG ĐĂNG NHẬP
    private TaiKhoan currentUser;

    // ===== TRUYỀN TÀI KHOẢN VÀO CONSTRUCTOR =====
    public NV_Kho_UI(TaiKhoan tk) {
        
        this.currentUser = tk; // Nhận dữ liệu từ LoginUI truyền sang

        setTitle("Nhân viên Quản lý kho");
        setUndecorated(true); 
        setExtendedState(JFrame.MAXIMIZED_BOTH); 

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= SIDEBAR =================
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(280, 700));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, HOVER_BG));

        // ================= LOGO =================
        JLabel brandLabel = new JLabel("BEAUTY SHOP", SwingConstants.CENTER);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brandLabel.setForeground(BRAND_GOLD);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandLabel.setBorder(new EmptyBorder(30, 20, 30, 20));

        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setBackground(SIDEBAR_BG);
        brandPanel.add(brandLabel, BorderLayout.CENTER);
        brandPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER_COLOR));
        brandPanel.setMaximumSize(new Dimension(280, 100));

        // ================= USER PANEL (TÍCH HỢP DATA + ẢNH) =================
        // Trích xuất thông tin, nếu null thì để mặc định tránh lỗi
        String tenHienThi = (currentUser != null && currentUser.getTenNV() != null) ? currentUser.getTenNV() : "Nhân viên Kho";
        String chucVuHienThi = (currentUser != null && currentUser.getChucVu() != null) ? currentUser.getChucVu() : "Quản lý kho hàng";
        String maNVHienThi = (currentUser != null && currentUser.getMaNV() != null) ? currentUser.getMaNV() : "Chưa có mã";

        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBackground(SIDEBAR_BG);
        userPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER_COLOR),
                new EmptyBorder(25, 20, 25, 20)
        ));

        // ===== XỬ LÝ ẢNH AVATAR/LOGO =====
        JLabel avatar = new JLabel("", SwingConstants.CENTER); // Đã fix lỗi constructor JLabel(int)
        avatar.setPreferredSize(new Dimension(80, 80));
        avatar.setMaximumSize(new Dimension(80, 80));
        avatar.setOpaque(true);
        avatar.setBackground(BRAND_GOLD);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatar.setBorder(BorderFactory.createLineBorder(BRAND_GOLD, 2)); // Viền vàng đồng

        try {
            // ĐIỀN ĐƯỜNG DẪN ẢNH CỦA BẠN VÀO ĐÂY (VD: "src/assets/logo.png")
            String imagePath = "src/assets/logo.png"; // <-- Thay đổi đường dẫn này
            
            ImageIcon originalIcon = new ImageIcon(imagePath);
            Image img = originalIcon.getImage();
            
            // Ép kích thước ảnh vừa chuẩn 80x80 cho đẹp
            Image scaledImg = img.getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            avatar.setIcon(new ImageIcon(scaledImg));
        } catch (Exception e) {
            System.out.println("Không tìm thấy ảnh Avatar!");
            avatar.setText("?"); // Nếu lỗi đường dẫn, hiện dấu ?
            avatar.setForeground(Color.WHITE);
            avatar.setFont(new Font("Segoe UI", Font.BOLD, 35));
        }

        JLabel nameLabel = new JLabel(tenHienThi);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setBorder(new EmptyBorder(15, 0, 2, 0));

        // ===== LABEL MÃ NHÂN VIÊN MỚI THÊM =====
        JLabel idLabel = new JLabel("Mã NV: " + maNVHienThi);
        idLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12)); 
        idLabel.setForeground(BRAND_GOLD); 
        idLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        idLabel.setBorder(new EmptyBorder(0, 0, 5, 0));

        JLabel roleLabel = new JLabel(chucVuHienThi);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roleLabel.setForeground(new Color(160, 160, 160));
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        userPanel.add(avatar);
        userPanel.add(nameLabel);
        userPanel.add(idLabel); // THÊM LABEL MÃ NV
        userPanel.add(roleLabel);

        // ================= MENU PANEL =================
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        // Các chức năng bám sát Use Case và Sequence Diagram
        menuPanel.add(createMenuItem("LẬP PHIẾU NHẬP KHO", "nhapkho"));
        menuPanel.add(createMenuItem("KIỂM KÊ KHO", "kiemke"));
        menuPanel.add(createMenuItem("THỐNG KÊ HÀNG TỒN", "thongke"));

        // ===== Divider =====
        JPanel divider = new JPanel();
        divider.setBackground(DIVIDER_COLOR);
        divider.setMaximumSize(new Dimension(230, 1));

        JPanel dividerContainer = new JPanel();
        dividerContainer.setBackground(SIDEBAR_BG);
        dividerContainer.setBorder(new EmptyBorder(20, 0, 20, 0));
        dividerContainer.add(divider);

        menuPanel.add(dividerContainer);
        menuPanel.add(createMenuItem("ĐĂNG XUẤT", "logout"));

        sidebar.add(brandPanel);
        sidebar.add(userPanel);
        sidebar.add(menuPanel);
        sidebar.add(Box.createVerticalGlue());

        // ================= CONTENT PANELS =================
        cardLayout = new CardLayout();
        content = new JPanel(cardLayout);
        content.setBackground(MAIN_BG);

        // Sử dụng class tách rời của bạn
        try {
            content.add(new LapPhieuNhapKho(), "nhapkho"); 
        } catch (Exception e) {
            content.add(createPhieuNhapKhoPanel(), "nhapkho"); // Dự phòng nếu class chưa tạo
        }
        
        content.add(createKiemKeKhoPanel(), "kiemke");
        
        try {
            content.add(new ThongKeHangTon(tk), "thongke");
        } catch (Exception e) {
            content.add(createThongKePanel(), "thongke"); // Dự phòng
        }
        
        content.add(createPage("ĐĂNG XUẤT"), "logout");

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    // ================= MENU ITEM =================
    private JPanel createMenuItem(String text, String cardName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SIDEBAR_BG);
        panel.setMaximumSize(new Dimension(280, 50));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(TEXT_LIGHT);
        label.setBorder(new EmptyBorder(10, 25, 10, 20));

        panel.add(label, BorderLayout.CENTER);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setBackground(HOVER_BG);
                label.setForeground(BRAND_GOLD);
                panel.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, BRAND_GOLD));
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                panel.setBackground(SIDEBAR_BG);
                label.setForeground(TEXT_LIGHT);
                panel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
                setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (cardName.equals("logout")) {
                    int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc chắn muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        new LoginUI().setVisible(true);
                        dispose(); // Đóng cửa sổ hiện tại
                    }
                } else {
                    cardLayout.show(content, cardName);
                }
            }
        });

        return panel;
    }

    // ================= TRANG TRỐNG MẶC ĐỊNH =================
    private JPanel createPage(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);
        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));
        label.setForeground(Color.GRAY);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    // ================= UI: LẬP PHIẾU NHẬP KHO =================
    private JPanel createPhieuNhapKhoPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(MAIN_BG);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("LẬP PHIẾU NHẬP KHO");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 15));
        formPanel.setBackground(MAIN_BG);
        
        formPanel.add(new JLabel("Chọn Nhà Cung Cấp:"));
        formPanel.add(new JComboBox<>(new String[]{" "}));
        
        formPanel.add(new JLabel("Chọn Sản Phẩm:"));
        formPanel.add(new JComboBox<>(new String[]{"  "}));
        
        formPanel.add(new JLabel("Số Lượng Nhập:"));
        formPanel.add(new JTextField());
        
        formPanel.add(new JLabel("Đơn Giá Nhập (VNĐ):"));
        formPanel.add(new JTextField());

        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.setBackground(MAIN_BG);
        centerContainer.add(formPanel, BorderLayout.NORTH);
        
        String[] columns = {"Sản Phẩm", "Số Lượng", "Đơn Giá", "Thành Tiền"};
        JTable table = new JTable(new DefaultTableModel(columns, 0));
        JScrollPane scrollPane = new JScrollPane(table);
        centerContainer.add(scrollPane, BorderLayout.CENTER);

        panel.add(centerContainer, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(MAIN_BG);
        JButton btnAdd = new JButton("Thêm vào danh sách");
        JButton btnSave = new JButton("Hoàn tất lập phiếu");
        btnSave.setBackground(BRAND_GOLD);
        btnSave.setForeground(Color.BLACK);
        
        bottomPanel.add(btnAdd);
        bottomPanel.add(btnSave);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ================= UI: KIỂM KÊ KHO =================
    private JPanel createKiemKeKhoPanel() {
    JPanel panel = new JPanel(new BorderLayout(20, 20));
    panel.setBackground(MAIN_BG);
    panel.setBorder(new EmptyBorder(20, 30, 20, 30));

    JLabel title = new JLabel("KIỂM KÊ KHO");
    title.setFont(new Font("Segoe UI", Font.BOLD, 24));
    panel.add(title, BorderLayout.NORTH);

    String[] columns = {
        "Mã SP", 
        "Tên Sản Phẩm", 
        "Tồn Hệ Thống", 
        "Tồn Thực Tế", 
        "Chênh Lệch", 
        "Lý Do"
    };

    DefaultTableModel model = new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            // Chỉ cho sửa cột Tồn Thực Tế và Lý Do
            return column == 3 || column == 5;
        }
    };

    JTable table = new JTable(model);
    table.setRowHeight(28);
    JScrollPane scrollPane = new JScrollPane(table);
    panel.add(scrollPane, BorderLayout.CENTER);

    JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    bottomPanel.setBackground(MAIN_BG);

    JButton btnLoad = new JButton("Tải dữ liệu kho");
    JButton btnCalc = new JButton("Tính chênh lệch");
    JButton btnSave = new JButton("Xác nhận kiểm kê");

    btnLoad.setBackground(BRAND_GOLD);
    btnLoad.setForeground(Color.BLACK);

    btnCalc.setBackground(new Color(52, 152, 219));
    btnCalc.setForeground(Color.BLACK);

    btnSave.setBackground(new Color(46, 204, 113));
    btnSave.setForeground(Color.BLACK);

    bottomPanel.add(btnLoad);
    bottomPanel.add(btnCalc);
    bottomPanel.add(btnSave);
    panel.add(bottomPanel, BorderLayout.SOUTH);

    // Load dữ liệu sản phẩm từ bảng SANPHAM
    btnLoad.addActionListener(e -> {
        loadDuLieuKiemKe(model);
    });

    // Tính chênh lệch giữa tồn thực tế và tồn hệ thống
    btnCalc.addActionListener(e -> {
        tinhChenhLechKiemKe(model);
    });

    // Cập nhật lại tồn kho theo số lượng thực tế
    btnSave.addActionListener(e -> {
        xacNhanKiemKe(model);
    });

    // Tự load dữ liệu khi mở tab kiểm kê
    loadDuLieuKiemKe(model);

    return panel;
}
private void loadDuLieuKiemKe(DefaultTableModel model) {
    model.setRowCount(0);

    String sql = """
        SELECT MaSP, TenSP, SoLuongTon
        FROM SANPHAM
        ORDER BY MaSP
    """;

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            int tonHeThong = rs.getInt("SoLuongTon");

            model.addRow(new Object[]{
                rs.getString("MaSP"),
                rs.getString("TenSP"),
                tonHeThong,
                tonHeThong,   // mặc định tồn thực tế = tồn hệ thống
                0,
                ""
            });
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Lỗi tải dữ liệu kiểm kê kho: " + e.getMessage(),
            "Lỗi",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
private void tinhChenhLechKiemKe(DefaultTableModel model) {
    try {
        for (int i = 0; i < model.getRowCount(); i++) {
            int tonHeThong = Integer.parseInt(model.getValueAt(i, 2).toString());
            int tonThucTe = Integer.parseInt(model.getValueAt(i, 3).toString());

            int chenhLech = tonThucTe - tonHeThong;
            model.setValueAt(chenhLech, i, 4);

            if (chenhLech > 0 && model.getValueAt(i, 5).toString().trim().isEmpty()) {
                model.setValueAt("Dư hàng khi kiểm kê", i, 5);
            } else if (chenhLech < 0 && model.getValueAt(i, 5).toString().trim().isEmpty()) {
                model.setValueAt("Thiếu hàng khi kiểm kê", i, 5);
            } else if (chenhLech == 0) {
                model.setValueAt("", i, 5);
            }
        }

        JOptionPane.showMessageDialog(this, "Đã tính chênh lệch kiểm kê!");

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
            this,
            "Tồn thực tế phải là số nguyên!",
            "Lỗi nhập liệu",
            JOptionPane.WARNING_MESSAGE
        );
    }
}
private void xacNhanKiemKe(DefaultTableModel model) {
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Chưa có dữ liệu kiểm kê!");
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
        this,
        "Xác nhận cập nhật tồn kho theo số lượng thực tế?",
        "Xác nhận kiểm kê",
        JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String sql = """
        UPDATE SANPHAM
        SET SoLuongTon = ?
        WHERE MaSP = ?
    """;

    Connection conn = null;

    try {
        conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false);

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < model.getRowCount(); i++) {
                String maSP = model.getValueAt(i, 0).toString();
                int tonThucTe = Integer.parseInt(model.getValueAt(i, 3).toString());

                if (tonThucTe < 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Tồn thực tế không được âm ở sản phẩm: " + maSP,
                        "Lỗi",
                        JOptionPane.WARNING_MESSAGE
                    );
                    conn.rollback();
                    return;
                }

                ps.setInt(1, tonThucTe);
                ps.setString(2, maSP);
                ps.addBatch();
            }

            ps.executeBatch();
        }

        conn.commit();

        JOptionPane.showMessageDialog(this, "Xác nhận kiểm kê và cập nhật tồn kho thành công!");

        // Load lại để thấy tồn hệ thống mới
        loadDuLieuKiemKe(model);

    } catch (Exception e) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        e.printStackTrace();
        JOptionPane.showMessageDialog(
            this,
            "Lỗi xác nhận kiểm kê: " + e.getMessage(),
            "Lỗi",
            JOptionPane.ERROR_MESSAGE
        );

    } finally {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

    // ================= UI: THỐNG KÊ HÀNG TỒN =================
    private JPanel createThongKePanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(MAIN_BG);
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(MAIN_BG);
        JLabel title = new JLabel("THỐNG KÊ HÀNG TỒN KHO");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        topPanel.add(title);
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBackground(MAIN_BG);
        filterPanel.add(new JLabel("Tiêu chí lọc:"));
        filterPanel.add(new JComboBox<>(new String[]{"Tất cả sản phẩm", "Sắp hết hàng (< 10)", "Tồn nhiều (> 50)"}));
        JButton btnThongKe = new JButton("Thống Kê");
        filterPanel.add(btnThongKe);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(MAIN_BG);
        headerPanel.add(topPanel, BorderLayout.NORTH);
        headerPanel.add(filterPanel, BorderLayout.SOUTH);
        
        panel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = {"Mã SP", "Tên Sản Phẩm", "Phân Loại", "Size", "Số Lượng Tồn"};
        JTable table = new JTable(new DefaultTableModel(columns, 0));
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
}
 
    