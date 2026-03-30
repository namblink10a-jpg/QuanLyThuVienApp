package com.example.appquanlysach;

public class ThanhVienItem {

    public final int id;
    public final String tenTV;
    public final String maSV;
    public final String soDT;
    public final boolean placeholder;

    public ThanhVienItem(int id, String tenTV, String maSV, String soDT, boolean placeholder) {
        this.id = id;
        this.tenTV = tenTV != null ? tenTV : "";
        this.maSV = maSV != null ? maSV : "";
        this.soDT = soDT != null ? soDT : "";
        this.placeholder = placeholder;
    }
}
