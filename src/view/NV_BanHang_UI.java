package src.view;

import src.model.TaiKhoan; // Nhúng Model TaiKhoan vào

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class NV_BanHang_UI extends JFrame {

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
    private JPanel sidebar;
    
    // BIẾN LƯU TRỮ TÀI KHOẢN ĐANG ĐĂNG NHẬP
    private TaiKhoan currentUser; 
    
    public NV_BanHang_UI(TaiKhoan tk) {
        // Nhận dữ liệu từ LoginUI truyền sang
        this.currentUser = tk; 

        setTitle("Nhân viên bán hàng");
        setSize(1200, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        setLayout(new BorderLayout());

        // =====================================================
        // SIDEBAR
        // =====================================================
        sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(280, 700));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, HOVER_BG));

        // =====================================================
        // LOGO
        // =====================================================
        JLabel brandLabel = new JLabel("BEAUTY SHOP", SwingConstants.CENTER);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brandLabel.setForeground(BRAND_GOLD);
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandLabel.setBorder(new EmptyBorder(30, 20, 30, 20));

        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setBackground(SIDEBAR_BG);
        brandPanel.add(brandLabel, BorderLayout.CENTER);
        brandPanel.setBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER_COLOR)
        );
        brandPanel.setMaximumSize(new Dimension(280, 100));

       // =====================================================
        // USER PANEL (ĐÃ TÍCH HỢP MÃ NV, TÊN, CHỨC VỤ & AVATAR ẢNH)
        // =====================================================
        // Trích xuất thông tin, nếu null thì để mặc định tránh lỗi
        String tenHienThi = (currentUser != null && currentUser.getTenNV() != null) ? currentUser.getTenNV() : "Chưa cập nhật";
        String chucVuHienThi = (currentUser != null && currentUser.getChucVu() != null) ? currentUser.getChucVu() : "Nhân viên bán hàng";
        
        // LẤY MÃ NHÂN VIÊN TỪ TÀI KHOẢN
        String maNVHienThi = (currentUser != null && currentUser.getMaNV() != null) ? currentUser.getMaNV() : "Chưa có mã";

        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBackground(SIDEBAR_BG);
        userPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER_COLOR),
                        new EmptyBorder(25, 20, 25, 20)
                )
        );

        // ===== XỬ LÝ ẢNH AVATAR/LOGO =====
        JLabel avatar = new JLabel("",SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(80, 80));
        avatar.setMaximumSize(new Dimension(80, 80));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatar.setBorder(BorderFactory.createLineBorder(BRAND_GOLD, 2)); // Đổi viền sang màu vàng cho đẹp

        try {
            // ĐIỀN ĐƯỜNG DẪN ẢNH CỦA BẠN VÀO ĐÂY (VD: "src/assets/image_5854a5.png")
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
        userPanel.add(idLabel); 
        userPanel.add(roleLabel);
        // =====================================================
        // MENU PANEL
        // =====================================================
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        menuPanel.add(createMenuItem("QUẢN LÝ SẢN PHẨM", "product"));
        menuPanel.add(createMenuItem("QUẢN LÝ KHÁCH HÀNG", "customer"));
        menuPanel.add(createMenuItem("QUẢN LÝ DANH MỤC", "category"));
        menuPanel.add(createMenuItem("QUẢN LÝ ĐƠN HÀNG", "order"));
        menuPanel.add(createMenuItem("XỬ LÝ ĐỔI TRẢ", "return"));

        // -----------------------------------------------------
        // THÊM CHỨC NĂNG THỐNG KÊ DOANH THU VÀO ĐÂY
        // -----------------------------------------------------
        menuPanel.add(createMenuItem(
                "THỐNG KÊ DOANH THU",
                "statistics"
        ));

        // =====================================================
        // DIVIDER
        // =====================================================
        JPanel divider = new JPanel();
        divider.setBackground(DIVIDER_COLOR);
        divider.setMaximumSize(new Dimension(230, 1));

        JPanel dividerContainer = new JPanel();
        dividerContainer.setBackground(SIDEBAR_BG);
        dividerContainer.setBorder(new EmptyBorder(20, 0, 20, 0));
        dividerContainer.add(divider);

        menuPanel.add(dividerContainer);

        // =====================================================
        // LOGOUT
        // =====================================================
        menuPanel.add(createMenuItem("ĐĂNG XUẤT", "logout"));

        sidebar.add(brandPanel);
        sidebar.add(userPanel);
        sidebar.add(menuPanel);
        sidebar.add(Box.createVerticalGlue());

        // =====================================================
        // CONTENT
        // =====================================================
        cardLayout = new CardLayout();
        content = new JPanel(cardLayout);
        content.setBackground(MAIN_BG);

        // ===== PANEL THẬT =====
        content.add(new ProductManagementPanel(), "product");
        content.add(new CategoryManagementPanel(), "category");
        content.add(new DoiTraPanel(), "return");
        content.add(new QuanLyDonHangPanel(), "order");
        content.add(new CustomerManagementPanel(), "customer");
        
        // -----------------------------------------------------
        // KHAI BÁO PANEL THỐNG KÊ MỚI VÀO CARD LAYOUT
        // -----------------------------------------------------
        content.add(new TKDT_NVBH(), "statistics");
       
      
        content.add(createPage("ĐĂNG XUẤT"), "logout");

        // =====================================================
        // ADD VÀO FRAME
        // =====================================================         
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        // ===== PANEL MẶC ĐỊNH MỞ LÊN =====
        cardLayout.show(content, "order");
    }

    // =========================================================
    // PAGE PLACEHOLDER (Trang mặc định nếu lỗi)
    // =========================================================
    private JPanel createPage(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(MAIN_BG);
        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));
        label.setForeground(Color.GRAY);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================
    // MENU ITEM VÀ SỰ KIỆN CHUYỂN TRANG
    // =========================================================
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

        // =====================================================
        // MOUSE EVENT
        // =====================================================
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
                // ===== LOGOUT =====
                if (cardName.equals("logout")) {
                    int confirm = JOptionPane.showConfirmDialog(
                            null,
                            "Bạn có muốn đăng xuất?",
                            "Xác nhận",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (confirm == JOptionPane.YES_OPTION) {
                        dispose(); // Đóng màn hình hiện tại
                        JOptionPane.showMessageDialog(null, "Đăng xuất thành công!");
                        // Mở lại màn hình Login (Đảm bảo bạn đã có class LoginUI)
                        try {
                            new LoginUI().setVisible(true); 
                        } catch (Exception ex) {
                            System.out.println("Chưa có form LoginUI");
                        }
                    }

                } else {
                    // ===== CHIẾN THUẬT REFRESH DỮ LIỆU =====
                    switch (cardName) {
                        case "product":
                            content.add(new ProductManagementPanel(), "product");
                            break;
                        case "customer":
                            content.add(new CustomerManagementPanel(), "customer");
                            break;
                        case "category":
                            content.add(new CategoryManagementPanel(), "category");
                            break;
                        case "order":
                            content.add(new QuanLyDonHangPanel(), "order");
                            break;
                        case "revenue":
                        content.add(new ThongKeDoanhThu(), "revenue");
                        break;
                        case "return":
                            content.add(new DoiTraPanel(), "return");
                            break;
                        // -----------------------------------------------------
                        // THÊM SWITCH CASE CHO CHỨC NĂNG THỐNG KÊ (Để tự động refresh dữ liệu mới nhất)
                        // -----------------------------------------------------
                        case "statistics":
                            content.add(new TKDT_NVBH(), "statistics");
                            break;
                    }

                    cardLayout.show(content, cardName);
                }
            }
        });

        return panel;
    }
}