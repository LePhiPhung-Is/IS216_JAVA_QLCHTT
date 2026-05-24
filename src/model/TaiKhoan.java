package src.model;

public class TaiKhoan {
    // ==========================================
    // 1. THÔNG TIN GỐC CỦA TÀI KHOẢN
    // ==========================================
    private String tenDangNhap;
    private String matKhau;
    private String quyen;
    private int trangThai;
    private String email;

    // ==========================================
    // 2. THÔNG TIN KHÁCH HÀNG (Lấy từ lệnh JOIN)
    // ==========================================
    private String maKH;
    private String tenKH;

    // ==========================================
    // 3. THÔNG TIN NHÂN VIÊN (Lấy từ lệnh JOIN)
    // ==========================================
    private String maNV;
    private String tenNV;
    private String chucVu;

    // ==========================================
    // CONSTRUCTORS
    // ==========================================
    public TaiKhoan() {}

    public TaiKhoan(String tenDangNhap, String matKhau, String quyen, int trangThai, String email) {
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.quyen = quyen;
        this.trangThai = trangThai;
        this.email = email;
    }

    // ==========================================
    // GETTERS & SETTERS CHUẨN
    // ==========================================
    
    // --- Tài Khoản ---
    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }

    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }

    public String getQuyen() { return quyen; }
    public void setQuyen(String quyen) { this.quyen = quyen; }

    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    // --- Khách Hàng ---
    public String getMaKH() { return maKH; }
    public void setMaKH(String maKH) { this.maKH = maKH; }
    
    public String getTenKH() { return tenKH; }
    public void setTenKH(String tenKH) { this.tenKH = tenKH; }

    // --- Nhân Viên ---
    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getTenNV() { return tenNV; }
    public void setTenNV(String tenNV) { this.tenNV = tenNV; }

    public String getChucVu() { return chucVu; }
    public void setChucVu(String chucVu) { this.chucVu = chucVu; }
}