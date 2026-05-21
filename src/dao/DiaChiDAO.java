package src.dao;

import src.database.DatabaseConnection;
import src.model.DiaChi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DiaChiDAO {

    // Lấy danh sách địa chỉ theo Mã Khách Hàng
    public List<DiaChi> layDanhSachDiaChi(String maKH) {
        List<DiaChi> list = new ArrayList<>();
        String sql = "SELECT * FROM DIACHI WHERE MaKH = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DiaChi(
                        rs.getString("MaDC"),
                        rs.getString("MaKH"),
                        rs.getString("TenNguoiNhan"),
                        rs.getString("SDTNguoiNhan"),
                        rs.getString("TinhThanh"),
                        rs.getString("PhuongXa"),
                        rs.getString("DiaChiChiTiet")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Thêm địa chỉ mới
    public boolean themDiaChi(DiaChi dc) {
        String sql = "INSERT INTO DIACHI (MaDC, MaKH, TenNguoiNhan, SDTNguoiNhan, TinhThanh, PhuongXa, DiaChiChiTiet) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dc.getMaDC());
            ps.setString(2, dc.getMaKH());
            ps.setString(3, dc.getTenNguoiNhan());
            ps.setString(4, dc.getSdtNguoiNhan());
            ps.setString(5, dc.getTinhThanh());
            ps.setString(6, dc.getPhuongXa());
            ps.setString(7, dc.getDiaChiChiTiet());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa địa chỉ
    public boolean xoaDiaChi(String maDC) {
        String sql = "DELETE FROM DIACHI WHERE MaDC = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDC);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}