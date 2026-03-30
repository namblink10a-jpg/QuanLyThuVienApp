package com.example.appquanlysach;

public class SachOption {
    public final int maSach;
    public final String tenSach;
    public final String giaThue;

    public SachOption(int maSach, String tenSach, String giaThue) {
        this.maSach = maSach;
        this.tenSach = tenSach != null ? tenSach : "";
        this.giaThue = giaThue != null ? giaThue : "";
    }

    @Override
    public String toString() {
        return tenSach;
    }
}
