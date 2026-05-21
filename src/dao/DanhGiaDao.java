package src.dao;

import src.database.DatabaseConnection;
import src.model.DanhGia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DanhGiaDAO {
    
    // Thêm đánh giá mới
    public boolean themDanhGia(DanhGia dg) {
        String sql = "INSERT INTO DANHGIA (MaDG, MaKH, MaSP, SoSao, NoiDung, NgayDanhGia) VALUES (?, ?, ?, ?, ?, SYSDATE)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, dg.getMaDG());
            ps.setString(2, dg.getMaKH());
            ps.setString(3, dg.getMaSP());
            ps.setInt(4, dg.getSoSao());
            ps.setString(5, dg.getNoiDung());
            
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Kiểm tra khách hàng đã đánh giá sản phẩm này chưa
    public boolean daDanhGiaChua(String maKH, String maSP) {
        String sql = "SELECT 1 FROM DANHGIA WHERE MaKH = ? AND MaSP = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
             
             ps.setString(1, maKH);
             ps.setString(2, maSP);
             try (ResultSet rs = ps.executeQuery()) {
                 return rs.next(); // Nếu có kết quả trả về true
             }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}