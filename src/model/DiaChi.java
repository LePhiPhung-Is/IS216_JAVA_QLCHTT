package src.model;

public class DiaChi {
    private String maDC;
    private String maKH;
    private String tenNguoiNhan;
    private String sdtNguoiNhan;
    private String tinhThanh;
    private String phuongXa;
    private String diaChiChiTiet;

    public DiaChi() {}

    public DiaChi(String maDC, String maKH, String tenNguoiNhan, String sdtNguoiNhan, String tinhThanh, String phuongXa, String diaChiChiTiet) {
        this.maDC = maDC;
        this.maKH = maKH;
        this.tenNguoiNhan = tenNguoiNhan;
        this.sdtNguoiNhan = sdtNguoiNhan;
        this.tinhThanh = tinhThanh;
        this.phuongXa = phuongXa;
        this.diaChiChiTiet = diaChiChiTiet;
    }

    // --- GETTERS & SETTERS ---
    public String getMaDC() { return maDC; }
    public void setMaDC(String maDC) { this.maDC = maDC; }
    public String getMaKH() { return maKH; }
    public void setMaKH(String maKH) { this.maKH = maKH; }
    public String getTenNguoiNhan() { return tenNguoiNhan; }
    public void setTenNguoiNhan(String tenNguoiNhan) { this.tenNguoiNhan = tenNguoiNhan; }
    public String getSdtNguoiNhan() { return sdtNguoiNhan; }
    public void setSdtNguoiNhan(String sdtNguoiNhan) { this.sdtNguoiNhan = sdtNguoiNhan; }
    public String getTinhThanh() { return tinhThanh; }
    public void setTinhThanh(String tinhThanh) { this.tinhThanh = tinhThanh; }
    public String getPhuongXa() { return phuongXa; }
    public void setPhuongXa(String phuongXa) { this.phuongXa = phuongXa; }
    public String getDiaChiChiTiet() { return diaChiChiTiet; }
    public void setDiaChiChiTiet(String diaChiChiTiet) { this.diaChiChiTiet = diaChiChiTiet; }

    // Dùng để hiển thị đẹp trong JComboBox lúc thanh toán
    @Override
    public String toString() {
        return tenNguoiNhan + " - " + sdtNguoiNhan + " (" + diaChiChiTiet + ", " + phuongXa + ", " + tinhThanh + ")";
    }
}