package src.dao;

import src.database.DatabaseConnection;
import src.model.TaiKhoan;
import src.database.PasswordUtil;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TaiKhoanDAO {

    // ========================================================
    // 1. ĐĂNG KÝ FULL BẰNG TRANSACTION + TÍCH HỢP FUNCTION ORACLE
    // ========================================================
    public boolean dangKyFull(String username, String rawPassword, String tenKH, String sdt, String email) {
        String sqlTaiKhoan = "INSERT INTO TAIKHOAN (TenDangNhap, MatKhau, Quyen, TrangThai, Email) VALUES (?, ?, 'KH', 1, ?)";
        
        // ĐÃ SỬA: Gọi trực tiếp Function FN_TAOMAKHACHHANG() vào phần VALUE
        String sqlKhachHang = "INSERT INTO KHACHHANG (MaKH, TenKH, SDT, Email, TenDangNhap, DiemTichLuy) VALUES (FN_TAOMAKHACHHANG(), ?, ?, ?, ?, 0)";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            
            // Chặn đứng lỗi sập màn hình do đứt kết nối Database
            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(null, "Kết nối Database thất bại. Vui lòng bật Oracle DB!", "Lỗi Kết Nối", javax.swing.JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            // TẮT AUTO COMMIT ĐỂ KÍCH HOẠT TRANSACTION
            conn.setAutoCommit(false); 
            
            // Bước A: Tạo tài khoản đăng nhập trước
            try (PreparedStatement psTK = conn.prepareStatement(sqlTaiKhoan)) {
                psTK.setString(1, username);
                psTK.setString(2, PasswordUtil.hashSHA256(rawPassword)); // Băm bảo mật SHA-256
                psTK.setString(3, email);
                psTK.executeUpdate();
            }
            
            // Bước B: Thêm thông tin vào bảng KHACHHANG (Mã KH tự sinh dưới DB qua Function)
            try (PreparedStatement psKH = conn.prepareStatement(sqlKhachHang)) {
                // ĐÃ SỬA: Đếm lại thứ tự index từ 1 đến 4
                psKH.setString(1, tenKH);
                psKH.setString(2, sdt);
                psKH.setString(3, email);
                psKH.setString(4, username);
                psKH.executeUpdate();
            }
            
            // KHÔNG CÓ LỖI -> CHỐT DỮ LIỆU LÊN Ổ CỨNG DB
            conn.commit(); 
            return true;
            
        } catch (SQLException e) {
            // CÓ LỖI XẢY RA -> HỦY BỎ TOÀN BỘ (ROLLBACK) TRÁNH RÁC DATABASE
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            
            String errorMsg = cleanErrorMessage(e.getMessage());
            if (errorMsg.contains("UNIQUE") || errorMsg.contains("PRIMARY")) {
                errorMsg = "Tên đăng nhập, Email hoặc Số điện thoại này đã tồn tại trong hệ thống!";
            }
            javax.swing.JOptionPane.showMessageDialog(null, errorMsg, "Lỗi Đăng Ký", javax.swing.JOptionPane.ERROR_MESSAGE);
            return false;
            
        } finally {
            // TRẢ LẠI TRẠNG THÁI VÀ ĐÓNG KẾT NỐI
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    // Đăng ký qua Stored Procedure cũ của bạn
    public boolean dangKy(TaiKhoan tk) {
        String sql = "{call SP_DANGKY_TAIKHOAN(?, ?, ?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            
            cstmt.setString(1, tk.getTenDangNhap());
            String hashedPassword = PasswordUtil.hashSHA256(tk.getMatKhau());
            cstmt.setString(2, hashedPassword);
            cstmt.setString(3, tk.getQuyen()); 
            cstmt.setString(4, tk.getEmail());
            
            cstmt.execute();
            return true; 
        } catch (SQLException e) {
            String errorMsg = cleanErrorMessage(e.getMessage());
            javax.swing.JOptionPane.showMessageDialog(null, errorMsg, "Lỗi Đăng Ký", javax.swing.JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // Làm sạch thông báo lỗi hệ thống Oracle
    private String cleanErrorMessage(String rawMessage) {
        if (rawMessage == null) return "Kết nối cơ sở dữ liệu thất bại!";
        if (rawMessage.contains("ORA-")) {
            String[] parts = rawMessage.split("\n")[0].split(":", 3);
            if (parts.length >= 3) {
                return parts[2].trim();
            }
        }
        return rawMessage;
    }

    // Kiểm tra trùng khớp tài khoản và email khi quên mật khẩu
    public boolean kiemTraEmailTaiKhoan(String username, String email) {
        String sql = "SELECT 1 FROM TAIKHOAN WHERE TENDANGNHAP = ? AND EMAIL = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
             
            ps.setString(1, username);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); 
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Đặt lại mật khẩu mới
    public boolean datLaiMatKhau(String username, String newPassword) {
        String sql = "UPDATE TAIKHOAN SET MATKHAU = ? WHERE TENDANGNHAP = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hashSHA256(newPassword)); 
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ========================================================
    // 2. HÀM KIỂM TRA ĐĂNG NHẬP (LỆNH JOIN HOÀN CHỈNH)
    // ========================================================
    // ========================================================
    // 2. HÀM KIỂM TRA ĐĂNG NHẬP (LỆNH JOIN HOÀN CHỈNH CHO CẢ KH VÀ NV)
    // ========================================================
    public TaiKhoan checkLogin(String username, String password) {
        TaiKhoan tk = null;
        // Dùng 2 LEFT JOIN để quét cả bảng KHACHHANG và NHANVIEN
        String sql = "SELECT tk.TenDangNhap, tk.MatKhau, tk.Quyen, tk.TrangThai, tk.Email, " +
                     "kh.MaKH, kh.TenKH, " +
                     "nv.MaNV, nv.TenNV, nv.ChucVu " +
                     "FROM TAIKHOAN tk " +
                     "LEFT JOIN KHACHHANG kh ON tk.TenDangNhap = kh.TenDangNhap " +
                     "LEFT JOIN NHANVIEN nv ON tk.TenDangNhap = nv.TenDangNhap " +
                     "WHERE tk.TenDangNhap = ? AND tk.MatKhau = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
             
            ps.setString(1, username);
            String hashedPassword = PasswordUtil.hashSHA256(password);
            ps.setString(2, hashedPassword);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tk = new TaiKhoan();
                    tk.setTenDangNhap(rs.getString("TenDangNhap"));
                    tk.setMatKhau(rs.getString("MatKhau"));
                    tk.setQuyen(rs.getString("Quyen"));
                    tk.setTrangThai(rs.getInt("TrangThai"));
                    tk.setEmail(rs.getString("Email"));
                    
                    // Dữ liệu Khách hàng (Sẽ có giá trị nếu Quyen = 'KH', ngược lại là null)
                    tk.setMaKH(rs.getString("MaKH")); 
                    tk.setTenKH(rs.getString("TenKH"));

                    // Dữ liệu Nhân viên (Sẽ có giá trị nếu Quyen = 'QL', 'NVKHO', 'NVBH')
                    tk.setMaNV(rs.getString("MaNV"));
                    tk.setTenNV(rs.getString("TenNV"));
                    tk.setChucVu(rs.getString("ChucVu"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tk;
    }
}