package src.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class KhachHang_UI extends JFrame {

    private final Color SIDEBAR_BG = new Color(5, 5, 5);
    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);
    private final Color TEXT_LIGHT = new Color(209, 209, 209);
    private final Color HOVER_BG = new Color(26, 26, 26);
    private final Color DIVIDER_COLOR = new Color(51, 51, 51);

    private CardLayout cardLayout;
    private JPanel content;

    // Lưu trữ thông tin đăng nhập
    private String currentMaKH; 
    private String currentTenKH;

    // constructor nhận dữ liệu từ LoginUI
    public KhachHang_UI(String maKH, String tenKH) {
        this.currentMaKH = maKH;
        this.currentTenKH = tenKH;

        setTitle("Khách Hàng - Beauty Shop");
        setSize(1250, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // =====================================================
        // SIDEBAR
        // =====================================================
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(280, 700));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, HOVER_BG));

        JLabel brandLabel = new JLabel("BEAUTY SHOP", SwingConstants.CENTER);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brandLabel.setForeground(BRAND_GOLD);
        brandLabel.setBorder(new EmptyBorder(30, 20, 30, 20));

        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setBackground(SIDEBAR_BG);
        brandPanel.add(brandLabel, BorderLayout.CENTER);
        brandPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER_COLOR));
        brandPanel.setMaximumSize(new Dimension(280, 100));

        // =====================================================
        // USER PANEL (ĐÃ CẬP NHẬT TÊN THẬT & LOGO)
        // =====================================================
        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setBackground(SIDEBAR_BG);
        userPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER_COLOR), new EmptyBorder(25, 20, 25, 20)));

        // Xử lý lấy chữ cái đầu tiên của tên làm dự phòng nếu ảnh lỗi
        String chuCaiDau = "U"; // Mặc định là U (User)
        if (currentTenKH != null && !currentTenKH.trim().isEmpty()) {
            String[] words = currentTenKH.trim().split("\\s+");
            chuCaiDau = words[words.length - 1].substring(0, 1).toUpperCase();
        }

        // ===== XỬ LÝ ẢNH AVATAR/LOGO =====
        JLabel avatar = new JLabel("", SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(80, 80)); 
        avatar.setMaximumSize(new Dimension(80, 80));
        avatar.setOpaque(true); 
        avatar.setBackground(BRAND_GOLD); 
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatar.setBorder(BorderFactory.createLineBorder(BRAND_GOLD, 2));

        try {
            // ĐIỀN ĐƯỜNG DẪN ẢNH CỦA BẠN VÀO ĐÂY (VD: "src/assets/logo.png")
            String imagePath = "src/assets/logo.png"; // <-- Đổi lại đúng đường dẫn ảnh của bạn nhé
            
            ImageIcon originalIcon = new ImageIcon(imagePath);
            Image img = originalIcon.getImage();
            
            // Ép kích thước ảnh vừa chuẩn 80x80
            Image scaledImg = img.getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            avatar.setIcon(new ImageIcon(scaledImg));
        } catch (Exception e) {
            System.out.println("Không tìm thấy ảnh Avatar Khách hàng, chuyển sang dùng chữ cái!");
            avatar.setText(chuCaiDau); // Dùng chữ cái dự phòng
            avatar.setForeground(Color.WHITE);
            avatar.setFont(new Font("Segoe UI", Font.BOLD, 35));
        }

        // Hiển thị tên thật lấy từ DB
        JLabel nameLabel = new JLabel(currentTenKH);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16)); 
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT); 
        nameLabel.setBorder(new EmptyBorder(15, 0, 5, 0));

        JLabel pointLabel = new JLabel("Khách Hàng Thành Viên");
        pointLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13)); 
        pointLabel.setForeground(new Color(46, 204, 113));
        pointLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        userPanel.add(avatar); 
        userPanel.add(nameLabel); 
        userPanel.add(pointLabel);

        // =====================================================
        // MENU PANEL
        // =====================================================
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        menuPanel.add(createMenuItem("ĐẶT HÀNG / GIỎ HÀNG", "order"));
        menuPanel.add(createMenuItem("LỊCH SỬ & HỦY ĐƠN", "history"));
        menuPanel.add(createMenuItem("ĐỀ XUẤT CHO BẠN", "recommend"));
        menuPanel.add(createMenuItem("CẬP NHẬT HỒ SƠ", "profile"));
        menuPanel.add(createMenuItem("HƯỚNG DẪN SỬ DỤNG", "chatbox"));

        JPanel dividerContainer = new JPanel();
        dividerContainer.setBackground(SIDEBAR_BG); 
        dividerContainer.setBorder(new EmptyBorder(20, 0, 20, 0));
        JPanel divider = new JPanel(); 
        divider.setBackground(DIVIDER_COLOR); 
        divider.setMaximumSize(new Dimension(230, 1));
        dividerContainer.add(divider); 
        menuPanel.add(dividerContainer);

        menuPanel.add(createMenuItem("ĐĂNG XUẤT", "logout"));

        sidebar.add(brandPanel); 
        sidebar.add(userPanel); 
        sidebar.add(menuPanel);
        sidebar.add(Box.createVerticalGlue());

        // =====================================================
        // CONTENT AREA 
        // =====================================================
        cardLayout = new CardLayout();
        content = new JPanel(cardLayout);
        content.setBackground(MAIN_BG);

        // Nạp lần đầu (Bọc try-catch phòng khi bạn chưa tạo xong các class này)
        try {
            content.add(new MuaSamPanel(currentMaKH), "order");
            content.add(new DonHangCuaToiPanel(currentMaKH), "history");
            content.add(new DeXuatPanel(currentMaKH), "recommend");
            content.add(new HoSoKhachHangPanel(currentMaKH), "profile");
        } catch (Exception e) {
            System.out.println("Một số Panel Khách Hàng chưa được tạo.");
        }

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        // Mặc định load vào giao diện Đề xuất
        cardLayout.show(content, "recommend");
    }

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
            @Override public void mouseEntered(MouseEvent e) {
                panel.setBackground(HOVER_BG); label.setForeground(BRAND_GOLD);
                panel.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, BRAND_GOLD));
                setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            @Override public void mouseExited(MouseEvent e) {
                panel.setBackground(SIDEBAR_BG); label.setForeground(TEXT_LIGHT);
                panel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
                setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
            
            @Override public void mouseClicked(MouseEvent e) {
                if (cardName.equals("logout")) {
    if (JOptionPane.showConfirmDialog(null, "Bạn có muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
        dispose(); 
        new src.view.LoginUI().setVisible(true);
    }
} else if (cardName.equals("chatbox")) {
    ChatBoxHuongDan chat = new ChatBoxHuongDan(KhachHang_UI.this);
    chat.setVisible(true);
} else {
                    // CƠ CHẾ REFRESH REAL-TIME: TẠO MỚI PANEL KHI CLICK MENU ĐỂ CẬP NHẬT DỮ LIỆU
                    try {
                        switch (cardName) {
                            case "order": 
                                content.add(new MuaSamPanel(currentMaKH), "order"); 
                                break;
                            case "history": 
                                content.add(new DonHangCuaToiPanel(currentMaKH), "history"); 
                                break;
                            case "recommend": 
                                content.add(new DeXuatPanel(currentMaKH), "recommend"); 
                                break;
                            case "profile": 
                                content.add(new HoSoKhachHangPanel(currentMaKH), "profile"); 
                                break;
                        }
                    } catch (Exception ex) {
                        System.out.println("Lỗi khi load Panel: " + cardName);
                    }
                    cardLayout.show(content, cardName);
                }
            }
        });
        return panel;
    }
}