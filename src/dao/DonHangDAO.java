package src.dao;

import src.database.DatabaseConnection;
import src.model.ChiTietDonHang;
import src.model.DonHang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class DonHangDAO {

    // ==========================================================
    // 1. HÀM TẠO ĐƠN HÀNG MUA TRỰC TIẾP TẠI QUẦY (OFFLINE)
    // ==========================================================
    public boolean taoDonHangTaiQuay(DonHang dh, List<ChiTietDonHang> dsCTDH) {
        Connection con = null;
        PreparedStatement psDH = null;
        PreparedStatement psCT = null;

        try {
            con = DatabaseConnection.getConnection();
            con.setAutoCommit(false); 

            String sqlDH = "INSERT INTO DONHANG (MADH, MAKH, MANV, MAKM, LOAIDON, NGAYDAT, TRANGTHAI, TONGTIEN, HINHTHUCTHANHTOAN, DIEMTHUONG, DIEMSUDUNG, GHICHU) " +
                           "VALUES (?, ?, ?, ?, 'OFFLINE', SYSDATE, 'Đã hoàn thành', ?, ?, ?, ?, ?)";
            
            psDH = con.prepareStatement(sqlDH);
            
            psDH.setString(1, dh.getMaDH());
            
            if (dh.getMaKH() == null || dh.getMaKH().trim().isEmpty()) {
                psDH.setNull(2, java.sql.Types.VARCHAR);
            } else {
                psDH.setString(2, dh.getMaKH());
            }
            
            psDH.setString(3, dh.getMaNV());
            
            if (dh.getMaGiamGia() == null || dh.getMaGiamGia().trim().isEmpty()) {
                psDH.setNull(4, java.sql.Types.VARCHAR);
            } else {
                psDH.setString(4, dh.getMaGiamGia());
            }
            
            psDH.setDouble(5, dh.getTongTien());
            psDH.setString(6, dh.getHinhThucThanhToan());
            psDH.setInt(7, dh.getDiemThuong());
            psDH.setInt(8, dh.getDiemSuDung());
            psDH.setString(9, dh.getGhiChu());
            
            psDH.executeUpdate();

            String sqlCT = "INSERT INTO CHITIET_DONHANG (MADH, MASP, SOLUONG, DONGIA) VALUES (?, ?, ?, ?)";
            psCT = con.prepareStatement(sqlCT);
            for (ChiTietDonHang ct : dsCTDH) {
                psCT.setString(1, ct.getMaDH());
                psCT.setString(2, ct.getMaSP());
                psCT.setInt(3, ct.getSoLuong());
                psCT.setDouble(4, ct.getDonGia());
                psCT.addBatch();
            }
            psCT.executeBatch();
            
            // Cập nhật điểm cho Khách hàng
            if (dh.getMaKH() != null && !dh.getMaKH().trim().isEmpty()) {
                String sqlUpdateDiem = "UPDATE KHACHHANG SET DiemTichLuy = DiemTichLuy + ? - ? WHERE MaKH = ?";
                try (PreparedStatement psDiem = con.prepareStatement(sqlUpdateDiem)) {
                    psDiem.setInt(1, dh.getDiemThuong());
                    psDiem.setInt(2, dh.getDiemSuDung());
                    psDiem.setString(3, dh.getMaKH());
                    psDiem.executeUpdate();
                } catch (Exception exDiem) {
                    System.err.println("Lỗi cập nhật điểm: " + exDiem.getMessage());
                }
            }

            // [MỚI THÊM] - TRỪ LƯỢT DÙNG KHUYẾN MÃI NẾU CÓ DÙNG MÃ
            if (dh.getMaGiamGia() != null && !dh.getMaGiamGia().trim().isEmpty()) {
                String sqlUpdateKM = "UPDATE KHUYENMAI SET SoLuotDung = SoLuotDung - 1 WHERE MaKM = ?";
                try (PreparedStatement psKM = con.prepareStatement(sqlUpdateKM)) {
                    psKM.setString(1, dh.getMaGiamGia());
                    psKM.executeUpdate();
                } catch (Exception exKM) {
                    System.err.println("Lỗi cập nhật lượt dùng Khuyến Mãi: " + exKM.getMessage());
                }
            }

            con.commit();
            return true;

        } catch (Exception e) {
            if (con != null) try { con.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            e.printStackTrace();
            System.err.println("LỖI SQL CHI TIẾT (OFFLINE): " + e.getMessage());
            return false;
        } finally {
            try {
                if (psDH != null) psDH.close();
                if (psCT != null) psCT.close();
                if (con != null) con.close();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ==========================================================
    // 2. HÀM TẠO ĐƠN HÀNG ĐẶT QUA APP (ONLINE)
    // ==========================================================
    public boolean taoDonHangOnline(DonHang dh, List<ChiTietDonHang> listCTDH) {
        Connection con = null;
        PreparedStatement psDH = null;
        PreparedStatement psCT = null;

        try {
            con = DatabaseConnection.getConnection();
            con.setAutoCommit(false); 

            String sqlDH = "INSERT INTO DONHANG (MADH, MAKH, MANV, MADC, MAKM, LOAIDON, NGAYDAT, TRANGTHAI, TONGTIEN, PHISHIP, HINHTHUCTHANHTOAN, DIEMTHUONG, DIEMSUDUNG, GHICHU) " +
                           "VALUES (?, ?, ?, ?, ?, 'ONLINE', SYSDATE, ?, ?, ?, ?, ?, ?, ?)";
            
            psDH = con.prepareStatement(sqlDH);
            
            psDH.setString(1, dh.getMaDH());
            
            if (dh.getMaKH() == null || dh.getMaKH().trim().isEmpty()) {
                psDH.setNull(2, java.sql.Types.VARCHAR);
            } else {
                psDH.setString(2, dh.getMaKH());
            }
            
            psDH.setNull(3, java.sql.Types.VARCHAR);
            
            if (dh.getMaDC() == null || dh.getMaDC().trim().isEmpty()) {
                psDH.setNull(4, java.sql.Types.VARCHAR);
            } else {
                psDH.setString(4, dh.getMaDC());
            }
            
            if (dh.getMaGiamGia() == null || dh.getMaGiamGia().trim().isEmpty()) {
                psDH.setNull(5, java.sql.Types.VARCHAR);
            } else {
                psDH.setString(5, dh.getMaGiamGia());
            }
            
            psDH.setString(6, dh.getTrangThai() != null ? dh.getTrangThai() : "Chờ xác nhận");
            psDH.setDouble(7, dh.getTongTien());
            psDH.setDouble(8, dh.getPhiShip());
            psDH.setString(9, dh.getHinhThucThanhToan());
            psDH.setInt(10, dh.getDiemThuong());
            psDH.setInt(11, dh.getDiemSuDung());
            psDH.setString(12, dh.getGhiChu());
            
            psDH.executeUpdate();

            String sqlCT = "INSERT INTO CHITIET_DONHANG (MADH, MASP, SOLUONG, DONGIA) VALUES (?, ?, ?, ?)";
            psCT = con.prepareStatement(sqlCT);
            for (ChiTietDonHang ct : listCTDH) {
                psCT.setString(1, ct.getMaDH());
                psCT.setString(2, ct.getMaSP());
                psCT.setInt(3, ct.getSoLuong());
                psCT.setDouble(4, ct.getDonGia());
                psCT.addBatch();
            }
            psCT.executeBatch();
            
            if (dh.getMaKH() != null && !dh.getMaKH().trim().isEmpty()) {
                String sqlUpdateDiem = "UPDATE KHACHHANG SET DiemTichLuy = DiemTichLuy + ? - ? WHERE MaKH = ?";
                try (PreparedStatement psDiem = con.prepareStatement(sqlUpdateDiem)) {
                    psDiem.setInt(1, dh.getDiemThuong());
                    psDiem.setInt(2, dh.getDiemSuDung());
                    psDiem.setString(3, dh.getMaKH());
                    psDiem.executeUpdate();
                } catch (Exception exDiem) {
                    System.err.println("Lỗi cập nhật điểm: " + exDiem.getMessage());
                }
            }

            // [MỚI THÊM] - TRỪ LƯỢT DÙNG KHUYẾN MÃI NẾU CÓ DÙNG MÃ (CHO ĐƠN ONLINE)
            if (dh.getMaGiamGia() != null && !dh.getMaGiamGia().trim().isEmpty()) {
                String sqlUpdateKM = "UPDATE KHUYENMAI SET SoLuotDung = SoLuotDung - 1 WHERE MaKM = ?";
                try (PreparedStatement psKM = con.prepareStatement(sqlUpdateKM)) {
                    psKM.setString(1, dh.getMaGiamGia());
                    psKM.executeUpdate();
                } catch (Exception exKM) {
                    System.err.println("Lỗi cập nhật lượt dùng Khuyến Mãi: " + exKM.getMessage());
                }
            }

            con.commit();
            return true;

        } catch (Exception e) {
            if (con != null) try { con.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            e.printStackTrace();
            System.err.println("LỖI SQL CHI TIẾT (ONLINE): " + e.getMessage());
            return false;
        } finally {
            try {
                if (psDH != null) psDH.close();
                if (psCT != null) psCT.close();
                if (con != null) con.close();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }
}