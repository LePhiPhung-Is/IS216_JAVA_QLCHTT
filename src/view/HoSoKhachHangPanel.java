package src.view;

import src.dao.DiaChiDAO;
import src.database.DatabaseConnection;
import src.model.DiaChi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class HoSoKhachHangPanel extends JPanel {

    private final Color MAIN_BG = new Color(244, 247, 246);
    private final Color BRAND_GOLD = new Color(212, 175, 55);

    private String currentMaKH;

    // Các thành phần UI cho Sổ địa chỉ
    private DefaultTableModel diaChiModel;
    private JTable tblDiaChi;
    private DiaChiDAO diaChiDAO;

    // Các thành phần UI cho Hồ sơ
    private JTextField txtTenKH, txtSdtKH;
    private JPasswordField txtMatKhauCu, txtMatKhauMoi, txtXacNhanMK;

    public HoSoKhachHangPanel(String maKH) {
        this.currentMaKH = maKH;
        this.diaChiDAO = new DiaChiDAO();
        initUI();
        loadThongTinCaNhan();
    }

    // Dành cho test độc lập
    public HoSoKhachHangPanel() {
        this.currentMaKH = "KH1779215156839";
        this.diaChiDAO = new DiaChiDAO();
        initUI();
        loadThongTinCaNhan();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("👤 QUẢN LÝ HỒ SƠ & ĐỊA CHỈ", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(5, 5, 5));
        add(lblTitle, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(Color.WHITE);

        tabbedPane.addTab(" Thông Tin & Bảo Mật", createThongTinPanel());
        tabbedPane.addTab(" Sổ Địa Chỉ Giao Hàng", createSoDiaChiPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ========================================================
    // TAB 1: PANEL THÔNG TIN CÁ NHÂN & ĐỔI MẬT KHẨU
    // ========================================================
    private JPanel createThongTinPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(MAIN_BG);
        panel.setBorder(new EmptyBorder(20, 50, 20, 50));

        JPanel pnlForm = new JPanel(new GridLayout(6, 2, 15, 25));
        pnlForm.setBackground(MAIN_BG);

        // Các field nhập liệu
        txtTenKH = new JTextField();
        txtSdtKH = new JTextField();
        txtMatKhauCu = new JPasswordField();
        txtMatKhauMoi = new JPasswordField();
        txtXacNhanMK = new JPasswordField();

        // Cột trái: Form thông tin cá nhân
        JPanel pnlTrai = new JPanel(new BorderLayout());
        pnlTrai.setBackground(MAIN_BG);
        pnlTrai.setBorder(BorderFactory.createTitledBorder("Cập Nhật Thông Tin"));
        JPanel pnlFormTrai = new JPanel(new GridLayout(3, 2, 10, 20));
        pnlFormTrai.setBackground(MAIN_BG);
        pnlFormTrai.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        pnlFormTrai.add(new JLabel("Họ và Tên:")); pnlFormTrai.add(txtTenKH);
        pnlFormTrai.add(new JLabel("Số Điện Thoại:")); pnlFormTrai.add(txtSdtKH);
        
        JButton btnLuuThongTin = new JButton("LƯU THÔNG TIN");
        btnLuuThongTin.setBackground(Color.BLACK);
        btnLuuThongTin.setForeground(Color.BLACK);
        btnLuuThongTin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLuuThongTin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLuuThongTin.addActionListener(e -> capNhatThongTinCaNhan());
        
        pnlFormTrai.add(new JLabel("")); pnlFormTrai.add(btnLuuThongTin);
        pnlTrai.add(pnlFormTrai, BorderLayout.NORTH);

        // Cột phải: Form đổi mật khẩu
        JPanel pnlPhai = new JPanel(new BorderLayout());
        pnlPhai.setBackground(MAIN_BG);
        pnlPhai.setBorder(BorderFactory.createTitledBorder("Đổi Mật Khẩu"));
        JPanel pnlFormPhai = new JPanel(new GridLayout(4, 2, 10, 20));
        pnlFormPhai.setBackground(MAIN_BG);
        pnlFormPhai.setBorder(new EmptyBorder(20, 20, 20, 20));

        pnlFormPhai.add(new JLabel("Mật khẩu hiện tại:")); pnlFormPhai.add(txtMatKhauCu);
        pnlFormPhai.add(new JLabel("Mật khẩu mới:")); pnlFormPhai.add(txtMatKhauMoi);
        pnlFormPhai.add(new JLabel("Xác nhận MK mới:")); pnlFormPhai.add(txtXacNhanMK);

        JButton btnDoiMK = new JButton("ĐỔI MẬT KHẨU");
        btnDoiMK.setBackground(new Color(220, 230, 230));
        btnDoiMK.setForeground(Color.BLACK);
        btnDoiMK.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDoiMK.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDoiMK.addActionListener(e -> doiMatKhau());
        
        pnlFormPhai.add(new JLabel("")); pnlFormPhai.add(btnDoiMK);
        pnlPhai.add(pnlFormPhai, BorderLayout.NORTH);

        JPanel pnlCenter = new JPanel(new GridLayout(1, 2, 30, 0));
        pnlCenter.setBackground(MAIN_BG);
        pnlCenter.add(pnlTrai);
        pnlCenter.add(pnlPhai);

        panel.add(pnlCenter, BorderLayout.CENTER);
        return panel;
    }

    // ========================================================
    // TAB 2: PANEL QUẢN LÝ SỔ ĐỊA CHỈ
    // ========================================================
    private JPanel createSoDiaChiPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(MAIN_BG);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Bảng danh sách địa chỉ
        String[] cols = {"Mã ĐC", "Người Nhận", "Số Điện Thoại", "Chi Tiết", "Phường/Xã", "Tỉnh/Thành"};
        diaChiModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tblDiaChi = new JTable(diaChiModel);
        tblDiaChi.setRowHeight(30);
        tblDiaChi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(tblDiaChi);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Form thêm địa chỉ mới
        JPanel pnlThemDC = new JPanel(new BorderLayout(10, 10));
        pnlThemDC.setBackground(Color.WHITE);
        pnlThemDC.setBorder(BorderFactory.createTitledBorder("Thêm địa chỉ nhận hàng mới"));

        JPanel pnlInput = new JPanel(new GridLayout(3, 4, 10, 15));
        pnlInput.setBackground(Color.WHITE);
        pnlInput.setBorder(new EmptyBorder(15, 15, 15, 15));

        JTextField txtTen = new JTextField();
        JTextField txtSDT = new JTextField();
        JTextField txtTinh = new JTextField();
        JTextField txtPhuong = new JTextField();
        JTextField txtChiTiet = new JTextField();

        pnlInput.add(new JLabel("Người nhận:")); pnlInput.add(txtTen);
        pnlInput.add(new JLabel("Số điện thoại:")); pnlInput.add(txtSDT);
        pnlInput.add(new JLabel("Tỉnh / Thành:")); pnlInput.add(txtTinh);
        pnlInput.add(new JLabel("Phường / Xã:")); pnlInput.add(txtPhuong);
        pnlInput.add(new JLabel("Địa chỉ cụ thể:")); pnlInput.add(txtChiTiet);

        JButton btnThem = new JButton("THÊM ĐỊA CHỈ NÀY");
        btnThem.setBackground(Color.BLACK);
        btnThem.setForeground(Color.WHITE);
        btnThem.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnThem.addActionListener(e -> {
            if(txtTen.getText().isEmpty() || txtSDT.getText().isEmpty() || txtTinh.getText().isEmpty() || txtPhuong.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin địa chỉ!");
                return;
            }
            String maDC = "DC" + System.currentTimeMillis();
            DiaChi dc = new DiaChi(maDC, currentMaKH, txtTen.getText(), txtSDT.getText(), txtTinh.getText(), txtPhuong.getText(), txtChiTiet.getText());
            if (diaChiDAO.themDiaChi(dc)) {
                JOptionPane.showMessageDialog(this, "Đã thêm địa chỉ thành công!");
                txtTen.setText(""); txtSDT.setText(""); txtTinh.setText(""); txtPhuong.setText(""); txtChiTiet.setText("");
                loadDanhSachDiaChi();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm địa chỉ thất bại!");
            }
        });

        JButton btnXoa = new JButton("XÓA ĐỊA CHỈ ĐANG CHỌN");
        btnXoa.setBackground(new Color(220, 53, 69));
        btnXoa.setForeground(Color.WHITE);
        btnXoa.addActionListener(e -> {
            int row = tblDiaChi.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 địa chỉ trên bảng để xóa!");
                return;
            }
            String maDC = tblDiaChi.getValueAt(row, 0).toString();
            if (JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn xóa địa chỉ này?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if(diaChiDAO.xoaDiaChi(maDC)) {
                    loadDanhSachDiaChi();
                    JOptionPane.showMessageDialog(this, "Đã xóa!");
                }
            }
        });

        pnlInput.add(btnThem);
        pnlInput.add(btnXoa);
        
        pnlThemDC.add(pnlInput, BorderLayout.CENTER);
        panel.add(pnlThemDC, BorderLayout.SOUTH);

        loadDanhSachDiaChi();
        return panel;
    }

    // ========================================================
    // CÁC HÀM XỬ LÝ DATABASE CHO PROFILE (KHÁCH HÀNG)
    // ========================================================
    
    // Tải thông tin KH lên ô nhập (Lưu ý thay đổi tên cột TenKH, SDT cho khớp CSDL của bạn)
    private void loadThongTinCaNhan() {
        String sql = "SELECT TenKH, SDT FROM KHACHHANG WHERE MaKH = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currentMaKH);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                txtTenKH.setText(rs.getString("TenKH")); // Thay "TenKH" nếu DB của bạn đặt tên khác
                txtSdtKH.setText(rs.getString("SDT"));   // Thay "SDT" nếu DB của bạn đặt tên khác
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void capNhatThongTinCaNhan() {
        String ten = txtTenKH.getText().trim();
        String sdt = txtSdtKH.getText().trim();
        if(ten.isEmpty() || sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ tên và SĐT không được để trống!");
            return;
        }
        
        String sql = "UPDATE KHACHHANG SET TenKH = ?, SDT = ? WHERE MaKH = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ten);
            ps.setString(2, sdt);
            ps.setString(3, currentMaKH);
            if(ps.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this, "Cập nhật hồ sơ thành công!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật CSDL!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doiMatKhau() {
        String mkCu = new String(txtMatKhauCu.getPassword());
        String mkMoi = new String(txtMatKhauMoi.getPassword());
        String mkXacNhan = new String(txtXacNhanMK.getPassword());

        if (mkCu.isEmpty() || mkMoi.isEmpty() || mkXacNhan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ các trường mật khẩu!");
            return;
        }
        if (!mkMoi.equals(mkXacNhan)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!");
            return;
        }

        // Kiểm tra MK cũ và Cập nhật (Lưu ý cột MatKhau)
        String sqlCheck = "SELECT 1 FROM KHACHHANG WHERE MaKH = ? AND MatKhau = ?";
        String sqlUpdate = "UPDATE KHACHHANG SET MatKhau = ? WHERE MaKH = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
            
            psCheck.setString(1, currentMaKH);
            psCheck.setString(2, mkCu);
            
            if (psCheck.executeQuery().next()) {
                // Pass cũ đúng, tiến hành cập nhật
                PreparedStatement psUpd = conn.prepareStatement(sqlUpdate);
                psUpd.setString(1, mkMoi);
                psUpd.setString(2, currentMaKH);
                if (psUpd.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!");
                    txtMatKhauCu.setText(""); txtMatKhauMoi.setText(""); txtXacNhanMK.setText("");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Mật khẩu hiện tại không đúng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ========================================================
    // HÀM XỬ LÝ DATABASE CHO ĐỊA CHỈ
    // ========================================================
    public void loadDanhSachDiaChi() {
        diaChiModel.setRowCount(0);
        List<DiaChi> list = diaChiDAO.layDanhSachDiaChi(currentMaKH);
        for (DiaChi dc : list) {
            diaChiModel.addRow(new Object[]{
                dc.getMaDC(), dc.getTenNguoiNhan(), dc.getSdtNguoiNhan(), 
                dc.getDiaChiChiTiet(), dc.getPhuongXa(), dc.getTinhThanh()
            });
        }
    }
}