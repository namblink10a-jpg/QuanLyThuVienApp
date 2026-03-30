package com.example.appquanlysach;

public class ThanhVienOption {
    public final int id;
    public final String tenTV;

    public ThanhVienOption(int id, String tenTV) {
        this.id = id;
        this.tenTV = tenTV != null ? tenTV : "";
    }

    @Override
    public String toString() {
        return tenTV;
    }
}
