package src.dao;

import src.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhaCungCapDAO {

    // 1. Lấy danh sách NCC
    public List<Object[]> getAllNhaCungCap() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM NHACUNGCAP";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MANCC"), rs.getString("TENNCC"), 
                    rs.getString("DIACHI"), rs.getString("SDT"), rs.getString("EMAIL")
                });
            }
        } catch (SQLException e) { 
            e.printStackTrace(); 
        }
        return list;
    }

    // 2. Thêm NCC bằng Procedure SP_THEM_NHACUNGCAP
    public boolean themNhaCungCap(String ten, String diaChi, String sdt, String email) throws Exception {
        String sql = "{call SP_THEM_NHACUNGCAP(?, ?, ?, ?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, ten);
            cs.setString(2, diaChi);
            cs.setString(3, sdt);
            cs.setString(4, email);
            cs.execute();
            return true;
        } catch (SQLException e) {
            // DAO chỉ ném lỗi nguyên gốc lên, để View tự lọc!
            throw new Exception(e.getMessage());
        }
    }

    // 3. Xóa NCC bằng Procedure SP_XOA_NHACUNGCAP
    public boolean xoaNhaCungCap(String maNCC) throws Exception {
        String sql = "{call SP_XOA_NHACUNGCAP(?)}";
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, maNCC);
            cs.execute();
            return true;
        } catch (SQLException e) {
             // DAO chỉ ném lỗi nguyên gốc lên
            throw new Exception(e.getMessage());
        }
    }
}
