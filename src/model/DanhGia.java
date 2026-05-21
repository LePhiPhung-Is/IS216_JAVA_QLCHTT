package src.model;

import java.util.Date;

public class DanhGia {
    private String maDG;
    private String maKH;
    private String maSP;
    private int soSao;
    private String noiDung;
    private Date ngayDanhGia;

    // Constructor đầy đủ tham số
    public DanhGia(String maDG, String maKH, String maSP, int soSao, String noiDung, Date ngayDanhGia) {
        this.maDG = maDG;
        this.maKH = maKH;
        this.maSP = maSP;
        this.soSao = soSao;
        this.noiDung = noiDung;
        this.ngayDanhGia = ngayDanhGia;
    }

    // Constructor rỗng
    public DanhGia() {
    }

    // ==========================================
    // GETTER & SETTER
    // ==========================================

    public String getMaDG() {
        return maDG;
    }

    public void setMaDG(String maDG) {
        this.maDG = maDG;
    }

    public String getMaKH() {
        return maKH;
    }

    public void setMaKH(String maKH) {
        this.maKH = maKH;
    }

    public String getMaSP() {
        return maSP;
    }

    public void setMaSP(String maSP) {
        this.maSP = maSP;
    }

    public int getSoSao() {
        return soSao;
    }

    public void setSoSao(int soSao) {
        this.soSao = soSao;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public Date getNgayDanhGia() {
        return ngayDanhGia;
    }

    public void setNgayDanhGia(Date ngayDanhGia) {
        this.ngayDanhGia = ngayDanhGia;
    }
}