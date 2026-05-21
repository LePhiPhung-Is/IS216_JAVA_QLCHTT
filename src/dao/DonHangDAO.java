package src.dao;

import src.database.DatabaseConnection;
import src.model.ChiTietDonHang;
import src.model.DonHang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

public class DonHangDAO {

    public boolean taoDonHangTaiQuay(DonHang dh, List<ChiTietDonHang> dsCTDH) {
        Connection con = null;
        PreparedStatement psDH = null;
        PreparedStatement psCT = null;

        try {
            con = DatabaseConnection.getConnection();
            con.setAutoCommit(false); 

            // Sử dụng đúng câu lệnh INSERT gốc của bạn
            String sqlDH = "INSERT INTO DONHANG (MADH, MAKH, MANV, MAKM, LOAIDON, NGAYDAT, TRANGTHAI, TONGTIEN, HINHTHUCTHANHTOAN, DIEMTHUONG, DIEMSUDUNG, GHICHU) " +
                           "VALUES (?, ?, ?, ?, 'OFFLINE', SYSDATE, 'Đã hoàn thành', ?, ?, ?, ?, ?)";
            
            psDH = con.prepareStatement(sqlDH);
            
            // 1. Mã Đơn Hàng
            psDH.setString(1, dh.getMaDH());
            
            // 2. Xử lý an toàn Mã Khách Hàng (Tránh lỗi Invalid column type khi giá trị null)
            if (dh.getMaKH() == null || dh.getMaKH().trim().isEmpty()) {
                psDH.setNull(2, java.sql.Types.VARCHAR);
            } else {
                psDH.setString(2, dh.getMaKH());
            }
            
            // 3. Mã Nhân Viên
            psDH.setString(3, dh.getMaNV());
            
            // 4. Xử lý an toàn Mã Khuyến Mãi (Tránh lỗi Invalid column type khi giá trị null)
            if (dh.getMaGiamGia() == null || dh.getMaGiamGia().trim().isEmpty()) {
                psDH.setNull(4, java.sql.Types.VARCHAR);
            } else {
                psDH.setString(4, dh.getMaGiamGia());
            }
            
            // Các giá trị còn lại
            psDH.setDouble(5, dh.getTongTien());
            psDH.setString(6, dh.getHinhThucThanhToan());
            psDH.setInt(7, dh.getDiemThuong());
            psDH.setInt(8, dh.getDiemSuDung());
            psDH.setString(9, dh.getGhiChu());
            
            // Thực thi thêm Đơn hàng
            psDH.executeUpdate();

            // Thực thi thêm Chi Tiết Đơn Hàng bằng Batch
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
            
            /* LƯU Ý QUAN TRỌNG: 
               Vì chúng ta dùng INSERT, nếu Database của bạn đã có TRIGGER 
               ON INSERT trên bảng CHITIETDONHANG thì DB sẽ tự động trừ Tồn Kho. 
               Bạn không cần gọi Procedure nữa. 
            */if (dh.getMaKH() != null && !dh.getMaKH().trim().isEmpty()) {
                String sqlUpdateDiem = "UPDATE KHACHHANG SET DiemTichLuy = DiemTichLuy + ? - ? WHERE MaKH = ?";
                try (PreparedStatement psDiem = con.prepareStatement(sqlUpdateDiem)) {
                    psDiem.setInt(1, dh.getDiemThuong());
                    psDiem.setInt(2, dh.getDiemSuDung());
                    psDiem.setString(3, dh.getMaKH());
                    psDiem.executeUpdate();
                } catch (Exception exDiem) {
                    System.err.println("Lỗi cập nhật điểm: " + exDiem.getMessage());
                    // Có thể throw exception nếu muốn rollback cả đơn hàng khi lỗi điểm
                    // throw exDiem; 
                }
            }

            con.commit();
            return true;

        } catch (Exception e) {
            if (con != null) try { con.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            e.printStackTrace();
            System.err.println("LỖI SQL CHI TIẾT: " + e.getMessage());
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