package src.view;

import src.model.TaiKhoan; // Nhúng Model TaiKhoan vào

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class QuanLyUI extends JFrame {

    // ================= MÀU GIAO DIỆN =================
    private final Color SIDEBAR_BG = new Color(5, 5, 5);
    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final Color TEXT_LIGHT = new Color(209, 209, 209);
    private final Color HOVER_BG = new Color(26, 26, 26);
    private final Color DIVIDER_COLOR = new Color(51, 51, 51);

    // ĐƯA KHUNG CONTENT LÊN ĐÂY ĐỂ CÁC HÀM KHÁC GỌI ĐƯỢC
    private JPanel content; 
    
    // BIẾN LƯU TRỮ TÀI KHOẢN ĐANG ĐĂNG NHẬP
    private TaiKhoan currentUser; 

    // ===== TRUYỀN TÀI KHOẢN VÀO CONSTRUCTOR =====
    public QuanLyUI(TaiKhoan tk) {
        this.currentUser = tk; // Nhận dữ liệu từ LoginUI truyền sang

        setTitle("Dashboard - Quản Lý Cửa Hàng");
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

        brandPanel.setBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, DIVIDER_COLOR
                )
        );

        brandPanel.setMaximumSize(new Dimension(280, 100));

        // ================= USER PANEL (TÍCH HỢP DATA + ẢNH) =================
        // Trích xuất thông tin, nếu null thì để mặc định tránh lỗi
        String tenHienThi = (currentUser != null && currentUser.getTenNV() != null) ? currentUser.getTenNV() : "Quản lý 1";
        String chucVuHienThi = (currentUser != null && currentUser.getChucVu() != null) ? currentUser.getChucVu() : "Quản lý";
        String maNVHienThi = (currentUser != null && currentUser.getMaNV() != null) ? currentUser.getMaNV() : "Chưa có mã";

        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBackground(SIDEBAR_BG);

        userPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, DIVIDER_COLOR
                        ),
                        new EmptyBorder(25, 20, 25, 20)
                )
        );

        // ===== XỬ LÝ ẢNH AVATAR/LOGO =====
        JLabel avatar = new JLabel("", SwingConstants.CENTER); 
        avatar.setPreferredSize(new Dimension(80, 80));
        avatar.setMaximumSize(new Dimension(80, 80));
        avatar.setMinimumSize(new Dimension(80, 80));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatar.setBorder(BorderFactory.createLineBorder(BRAND_GOLD, 2));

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
        userPanel.add(idLabel); // THÊM LABEL MÃ NV VÀO KHUNG
        userPanel.add(roleLabel);

        // ================= MENU PANEL =================
        JPanel menuPanel = new JPanel();

        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        // ===== Menu =====
        menuPanel.add(createMenuItem("QUẢN LÝ NHÂN VIÊN"));
        menuPanel.add(createMenuItem("QUẢN LÝ NHÀ CUNG CẤP"));
        menuPanel.add(createMenuItem("QUẢN LÝ KHUYẾN MÃI"));
        menuPanel.add(createMenuItem("THỐNG KÊ DOANH THU"));
        menuPanel.add(createMenuItem("THỐNG KÊ HÀNG TỒN"));

        // ===== Divider =====
        JPanel divider = new JPanel();

        divider.setBackground(DIVIDER_COLOR);
        divider.setMaximumSize(new Dimension(230, 1));

        JPanel dividerContainer = new JPanel();

        dividerContainer.setBackground(SIDEBAR_BG);
        dividerContainer.setBorder(new EmptyBorder(20, 0, 20, 0));
        dividerContainer.add(divider);

        menuPanel.add(dividerContainer);

        // ===== Nút Đăng Xuất =====
        JPanel pnlDangXuat = createMenuItem("ĐĂNG XUẤT");
        
        // Thêm sự kiện Click cho nút Đăng xuất
        pnlDangXuat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int xacNhan = JOptionPane.showConfirmDialog(
                        QuanLyUI.this, 
                        "Bạn có chắc chắn muốn đăng xuất khỏi hệ thống không?", 
                        "Xác nhận đăng xuất", 
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (xacNhan == JOptionPane.YES_OPTION) {
                    QuanLyUI.this.dispose(); 
                    // Mở lại trang đăng nhập (Đảm bảo form Login đã được định nghĩa)
                    new LoginUI().setVisible(true);
                }
            }
        });
        
        menuPanel.add(pnlDangXuat);

        // ===== Add Sidebar =====
        sidebar.add(brandPanel);
        sidebar.add(userPanel);
        sidebar.add(menuPanel);
        sidebar.add(Box.createVerticalGlue());

        // ================= KHỞI TẠO KHUNG CONTENT CHÍNH =================
        content = new JPanel();
        content.setBackground(MAIN_BG);
        content.setLayout(new BorderLayout());

        // Hiển thị màn hình Welcome mặc định lúc mới mở
        showWelcomeScreen();

        // ================= ADD FRAME =================
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    // ================= HÀM CHUYỂN TRANG (SWITCH PANEL) =================
    private void showPanel(String tenMenu) {
        content.removeAll();
        JPanel newPanel = null;

        try {
            switch (tenMenu) {
                case "QUẢN LÝ NHÂN VIÊN":
                    newPanel = new QuanLyNhanVienUI(); 
                    break;
                case "QUẢN LÝ NHÀ CUNG CẤP":
                    newPanel = new QuanLyNhaCungCap(); 
                    break;
                case "QUẢN LÝ KHUYẾN MÃI":
                    newPanel = new QuanLyKhuyenMai();
                    break;
                case "THỐNG KÊ DOANH THU":
                    newPanel = new ThongKeDoanhThu(currentUser); 
                    break;
                case "THỐNG KÊ HÀNG TỒN":
                    // SỬA LỖI: Truyền trực tiếp đối tượng currentUser vào giống ThongKeDoanhThu
                    newPanel = new ThongKeHangTon(currentUser); 
                    break;
            }
        } catch (Exception ex) {
            System.out.println("Tính năng chưa được hoàn thiện hoặc panel chưa tạo.");
            ex.printStackTrace();
        }

        if (newPanel != null) {
            content.add(newPanel, BorderLayout.CENTER);
        } else if (!tenMenu.equals("ĐĂNG XUẤT")) {
            JLabel lblBaoLoi = new JLabel("Tính năng " + tenMenu + " đang được phát triển...", SwingConstants.CENTER);
            lblBaoLoi.setFont(new Font("Segoe UI", Font.BOLD, 20));
            content.add(lblBaoLoi, BorderLayout.CENTER);
        }

        content.revalidate();
        content.repaint();
    }

    // ================= MÀN HÌNH WELCOME =================
    private void showWelcomeScreen() {
        JLabel welcome = new JLabel("WELCOME ADMIN", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcome.setForeground(Color.GRAY);
        content.add(welcome, BorderLayout.CENTER);
    }

    // ================= MENU ITEM =================
    private JPanel createMenuItem(String text) {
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
            public void mouseClicked(MouseEvent e) {
                showPanel(text);
            }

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
        });

        return panel;
    }
}