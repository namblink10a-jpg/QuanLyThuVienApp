package com.example.appquanlysach;

/** Một dòng dữ liệu sách cho ListView (tên + giá trong CSDL). */
public class SachItem {

    public final int maSach;
    public final String tenSach;
    public final String giaThue;
    public final int soLuongTong;
    public final int soLuongConLai;
    public final boolean placeholder;
    public String maTT;

    public SachItem(int maSach, String tenSach, String giaThue, int soLuongTong, int soLuongConLai, boolean placeholder) {
        this.maSach = maSach;
        this.tenSach = tenSach != null ? tenSach : "";
        this.giaThue = giaThue != null ? giaThue : "";
        this.soLuongTong = Math.max(0, soLuongTong);
        this.soLuongConLai = Math.max(0, soLuongConLai);
        this.placeholder = placeholder;
    }
}
