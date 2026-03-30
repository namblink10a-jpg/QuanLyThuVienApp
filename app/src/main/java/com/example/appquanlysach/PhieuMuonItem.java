package com.example.appquanlysach;

public class PhieuMuonItem {
    public final int id;
    public final int maTV;
    public final int maSach;
    public final String tenTV;
    public final String maSV;
    public final String tenSach;
    public final String ngayMuon;
    public final int traSach;
    public final String tienThue;
    public final boolean placeholder;

    public PhieuMuonItem(int id, int maTV, int maSach, String tenTV, String maSV, String tenSach, String ngayMuon, int traSach, String tienThue, boolean placeholder) {
        this.id = id;
        this.maTV = maTV;
        this.maSach = maSach;
        this.tenTV = tenTV != null ? tenTV : "";
        this.maSV = maSV != null ? maSV : "";
        this.tenSach = tenSach != null ? tenSach : "";
        this.ngayMuon = ngayMuon != null ? ngayMuon : "";
        this.traSach = traSach;
        this.tienThue = tienThue != null ? tienThue : "";
        this.placeholder = placeholder;
    }
}
