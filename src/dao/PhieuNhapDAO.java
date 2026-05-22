package src.dao;

import src.database.DatabaseConnection;
import javax.swing.JTable;
import javax.swing.JOptionPane;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.SQLException;

/**
 * Lớp xử lý dữ liệu Phiêu Nhập Kho - BEAUTY SHOP
 * Sinh viên thực hiện: ĐOÀN XUÂN CHIẾN
 */
public class PhieuNhapDAO {

    /**
     * Hàm thực hiện lưu đồng thời Phiếu nhập cha và danh sách chi tiết sản phẩm nhập
     * @param maNV Mã nhân viên đang đăng nhập lập phiếu
     * @param maNCC Mã nhà cung cấp được chọn từ giao diện
     * @param tongTien Tổng tiền của toàn bộ hóa đơn nhập
     * @param ghiChu Ghi chú phiếu nhập
     * @param tableChiTiet JTable chứa danh sách các sản phẩm chuẩn bị nhập kho trên giao diện
     * @return true nếu lưu thành công toàn bộ, false nếu xảy ra bất kỳ lỗi nào (sẽ hủy toàn bộ dữ liệu tạm)
     */
    public boolean luuPhieuNhap(String maNV, String maNCC, double tongTien, String ghiChu, JTable tableChiTiet) {
        Connection conn = null;
        CallableStatement csPhieu = null;
        CallableStatement csChiTiet = null;
        
        try {
            // 1. Lấy kết nối từ cơ sở dữ liệu
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(null, "Không thể kết nối đến cơ sở dữ liệu!", "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            // TẮT TỰ ĐỘNG COMMIT để kích hoạt cơ chế Transaction (Quản lý chuỗi lệnh an toàn)
            conn.setAutoCommit(false); 
            
            // 2. Gọi Procedure thêm phiếu nhập cha để Oracle tự sinh mã PN bằng Sequence
            String sqlPhieu = "{call SP_THEM_PHIEUNHAP(?, ?, ?, ?, ?)}";
            csPhieu = conn.prepareCall(sqlPhieu);
            csPhieu.setString(1, maNV);
            csPhieu.setString(2, maNCC);
            csPhieu.setDouble(3, tongTien);
            csPhieu.setString(4, ghiChu);
            
            // Đăng ký tham số OUT thứ 5 để nhận lại mã Phiếu Nhập (Ví dụ: 'PN01') vừa tạo ngầm định trong DB
            csPhieu.registerOutParameter(5, java.sql.Types.VARCHAR); 
            
            // Thực thi chèn bảng cha
            csPhieu.execute();
            String maPhieuNhapMoi = csPhieu.getString(5); // Lấy mã PN vừa sinh ra
            
            // 3. Chuẩn bị câu lệnh gọi Procedure chèn bảng con Chi Tiết Phiếu Nhập
            String sqlChiTiet = "{call SP_THEM_CT_PHIEUNHAP(?, ?, ?, ?)}";
            csChiTiet = conn.prepareCall(sqlChiTiet);
            
            int rowCount = tableChiTiet.getRowCount();
            if (rowCount == 0) {
                throw new Exception("Danh sách sản phẩm nhập kho đang trống! Không thể hoàn tất phiếu.");
            }
            
            // Duyệt từng dòng của bảng giao diện JTable để nạp vào hệ thống
            for (int i = 0; i < rowCount; i++) {
                /* * LƯU Ý QUAN TRỌNG: Bạn cần đối chiếu chỉ số cột (0, 1, 2, 3...) dưới đây 
                 * sao cho khớp chính xác với thứ tự các cột trên JTable giao diện lập phiếu của bạn.
                 */
                String maSP = tableChiTiet.getValueAt(i, 0).toString(); // Giả định cột 0 là Mã sản phẩm
                int soLuong = Integer.parseInt(tableChiTiet.getValueAt(i, 1).toString()); // Cột 1 là Số lượng
                double donGia = Double.parseDouble(tableChiTiet.getValueAt(i, 2).toString()); // Cột 2 là Đơn giá nhập
                
                // Truyền tham số vào Procedure bảng con
                csChiTiet.setString(1, maPhieuNhapMoi); // Dùng lại mã phiếu cha vừa lấy ở bước 2
                csChiTiet.setString(2, maSP);
                csChiTiet.setInt(3, soLuong);
                csChiTiet.setDouble(4, donGia);
                
                // Gom lệnh vào hệ thống Batch (Hàng đợi gửi một lần lên Oracle cho tối ưu hiệu năng)
                csChiTiet.addBatch(); 
            }
            
            // Thực thi chèn hàng loạt dữ liệu chi tiết và cập nhật tăng số lượng tồn kho (bên trong Proc đã viết sẵn)
            csChiTiet.executeBatch(); 
            
            // Nếu chạy đến dòng này không gặp bất kỳ lỗi nào -> Xác nhận ghi nhận dữ liệu vĩnh viễn vào DB
            conn.commit(); 
            JOptionPane.showMessageDialog(null, "Đã lập phiếu nhập kho " + maPhieuNhapMoi + " thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return true;
            
        } catch (Exception e) {
            // Cơ chế an toàn tối cao: Nếu có bất kỳ lỗi nào xảy ra (Sai mã SP, mất kết nối...), hủy bỏ toàn bộ tiến trình
            if (conn != null) {
                try { 
                    conn.rollback(); 
                } catch (SQLException ex) { 
                    ex.printStackTrace(); 
                }
            }
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi hệ thống khi lưu phiếu: " + e.getMessage(), "Lỗi lập phiếu", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            // Đóng kín toàn bộ cổng kết nối sau khi xử lý xong nhằm tránh rò rỉ bộ nhớ (Memory Leak)
            try {
                if (csPhieu != null) csPhieu.close();
                if (csChiTiet != null) csChiTiet.close();
                if (conn != null) conn.close();
            } catch (SQLException e) { 
                e.printStackTrace(); 
            }
        }
    }
}