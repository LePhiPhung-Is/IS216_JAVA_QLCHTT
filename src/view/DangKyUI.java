package src.view;

import src.dao.TaiKhoanDAO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DangKyUI extends JFrame {

    private float opacityLevel = 0f; // Dùng cho hiệu ứng chuyển động mịn

    public DangKyUI() {
        setTitle("Beauty Shop - Đăng Ký");
        setUndecorated(true); // Loại bỏ thanh điều hướng Windows
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Ép tràn màn hình full screen
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setOpacity(0f); // Khởi tạo ban đầu tàng hình để tạo hiệu ứng mượt

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = screenSize.width;
        int height = screenSize.height;

        // ===== Ảnh Nền Hình Nền =====
        ImageIcon icon = new ImageIcon("src/assets/background.png");
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        JLabel background = new JLabel(new ImageIcon(img));
        background.setBounds(0, 0, width, height);
        background.setLayout(null);
        add(background);

        // ===== Khung Panel Trung Tâm =====
        int panelW = 400;
        int panelH = 600; 
        int panelX = (width - panelW) / 2;
        int panelY = (height - panelH) / 2;

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBounds(panelX, panelY, panelW, panelH);
        panel.setBackground(new Color(0, 0, 0, 200)); // Nền đen mờ xuyên thấu
        panel.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 1));
        background.add(panel);

        // ===== Tiêu đề bảng =====
        JLabel lblTitle = new JLabel("ĐĂNG KÝ TÀI KHOẢN", SwingConstants.CENTER);
        lblTitle.setForeground(new Color(255, 215, 0)); // Chữ vàng gold
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setBounds(0, 20, panelW, 30);
        panel.add(lblTitle);

        // ===== Các Ô Nhập Liệu Đầu Vào =====
        addLabelAndField(panel, "Tên tài khoản (Username):", 70);
        JTextField txtUser = addField(panel, 95);
        
        addLabelAndField(panel, "Họ và Tên khách hàng:", 135);
        JTextField txtTen = addField(panel, 160);
        
        addLabelAndField(panel, "Số điện thoại liên hệ:", 200);
        JTextField txtSdt = addField(panel, 225);

        addLabelAndField(panel, "Địa chỉ thư điện tử (Email):", 265);
        JTextField txtEmail = addField(panel, 290);

        addLabelAndField(panel, "Mật khẩu bảo mật:", 330);
        JPasswordField txtPass = addPassField(panel, 355);

        addLabelAndField(panel, "Xác nhận lại mật khẩu:", 395);
        JPasswordField txtConfirm = addPassField(panel, 420);

        // ===== NÚT HÀNH ĐỘNG ĐĂNG KÝ =====
        JButton btnRegister = new JButton("ĐĂNG KÝ");
        btnRegister.setBounds(40, 485, 140, 40);
        btnRegister.setBackground(new Color(50, 50, 50));
        btnRegister.setForeground(Color.BLACK);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRegister.setFocusPainted(false);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(btnRegister);

        // ===== NÚT HÀNH ĐỘNG QUAY LẠI =====
        JButton btnBack = new JButton("QUAY LẠI");
        btnBack.setBounds(220, 485, 140, 40);
        btnBack.setBackground(new Color(150, 40, 40)); // Đỏ sậm nhạt
        btnBack.setForeground(Color.BLACK);
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(btnBack);

        // ========================================================
        // LOGIC SỰ KIỆN CHO CÁC NÚT BẤM
        // ========================================================
        
        // Sự kiện Đăng ký
        btnRegister.addActionListener(e -> {
            try {
                if (txtUser.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty() || txtSdt.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ các trường thông tin bắt buộc!");
                    return;
                }

                String pass = new String(txtPass.getPassword());
                String confirm = new String(txtConfirm.getPassword());
                if (pass.isEmpty() || confirm.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu đầy đủ!");
                    return;
                }
                if (!pass.equals(confirm)) {
                    JOptionPane.showMessageDialog(this, "Mật khẩu nhập lại không trùng khớp! Hãy kiểm tra lại.");
                    return;
                }

                boolean success = new TaiKhoanDAO().dangKyFull(
                    txtUser.getText().trim(), pass, 
                    txtTen.getText().trim(), txtSdt.getText().trim(), txtEmail.getText().trim()
                );

                if (success) {
                    JOptionPane.showMessageDialog(this, "Chúc mừng! Bạn đã mở tài khoản thành công.");
                    
                    // Bật form Đăng nhập thật rõ ràng 100%, chặn lỗi vô hình
                    LoginUI login = new LoginUI();
                    login.setOpacity(1f);
                    login.setVisible(true);
                    this.dispose(); 
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi logic: " + ex.getMessage());
            }
        });

        // Sự kiện Quay lại trang Đăng nhập
        btnBack.addActionListener(e -> {
            LoginUI login = new LoginUI();
            login.setOpacity(1f); // Tránh hiện tượng form bị mờ tàng hình
            login.setVisible(true);
            this.dispose(); // Hủy giải phóng form hiện tại
        });

        // Nút Hover hiệu ứng đổi màu nhẹ cho Đăng ký
        btnRegister.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnRegister.setBackground(new Color(80, 80, 80)); }
            public void mouseExited(MouseEvent e) { btnRegister.setBackground(new Color(50, 50, 50)); }
        });

        // Nút Hover đổi màu cho Quay lại
        btnBack.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnBack.setBackground(new Color(200, 50, 50)); }
            public void mouseExited(MouseEvent e) { btnBack.setBackground(new Color(150, 40, 40)); }
        });

        // ===== Tạo chuyển động Fade-in mượt mà lúc xuất hiện =====
        Timer timer = new Timer(15, e -> {
            opacityLevel += 0.05f;
            if (opacityLevel >= 1f) {
                opacityLevel = 1f;
                ((Timer) e.getSource()).stop();
            }
            setOpacity(opacityLevel);
        });
        timer.start();
    }

    // Các hàm helper hỗ trợ dựng giao diện nhanh định dạng gọn gàng
    private void addLabelAndField(JPanel p, String text, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setBounds(40, y, 300, 20);
        p.add(lbl);
    }
    
    private JTextField addField(JPanel p, int y) {
        JTextField f = new JTextField();
        f.setBounds(40, y, 320, 30);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        p.add(f);
        return f;
    }

    private JPasswordField addPassField(JPanel p, int y) {
        JPasswordField f = new JPasswordField();
        f.setBounds(40, y, 320, 30);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        p.add(f);
        return f;
    }
}