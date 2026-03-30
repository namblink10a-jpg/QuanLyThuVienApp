package com.example.appquanlysach;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PhieuMuonAdapter extends BaseAdapter implements Filterable {
    private ArrayList<PhieuMuonItem> originalData;
    private ArrayList<PhieuMuonItem> filteredData;
    private final LayoutInflater inflater;

    public PhieuMuonAdapter(Context context, ArrayList<PhieuMuonItem> data) {
        this.originalData = data != null ? data : new ArrayList<>();
        this.filteredData = new ArrayList<>(this.originalData);
        this.inflater = LayoutInflater.from(context);
    }

    public void setData(ArrayList<PhieuMuonItem> newData) {
        this.originalData = newData != null ? newData : new ArrayList<>();
        this.filteredData = new ArrayList<>(this.originalData);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return filteredData.size();
    }

    @Override
    public PhieuMuonItem getItem(int position) {
        return filteredData.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = inflater.inflate(R.layout.layout_item_phieu_muon, parent, false);
        }
        PhieuMuonItem item = filteredData.get(position);
        TextView tv1 = row.findViewById(R.id.tvDong1);
        TextView tvMaSV = row.findViewById(R.id.tvDongMaSV);
        TextView tv2 = row.findViewById(R.id.tvDong2);
        TextView tv3 = row.findViewById(R.id.tvDong3);

        if (item.placeholder) {
            tv1.setText(item.tenTV);
            tvMaSV.setVisibility(View.GONE);
            tv2.setVisibility(View.GONE);
            tv3.setVisibility(View.GONE);
            return row;
        }
        tvMaSV.setVisibility(View.VISIBLE);
        tv2.setVisibility(View.VISIBLE);
        tv3.setVisibility(View.VISIBLE);
        
        tv1.setText("TV: " + item.tenTV + " | Sách: " + item.tenSach);
        tvMaSV.setText("TV: " + item.tenTV + " (" + item.maSV + ")");
        
        // Kiểm tra quá hạn
        boolean isQuaHan = checkQuaHan(item.ngayMuon);
        if (isQuaHan && item.traSach == 0) {
            tv2.setText("Ngày mượn: " + item.ngayMuon + " (QUÁ HẠN)");
            tv2.setTextColor(Color.RED);
        } else {
            tv2.setText("Ngày mượn: " + item.ngayMuon);
            tv2.setTextColor(Color.BLACK);
        }

        String trangThai = item.traSach == 1 ? "Đã trả" : "Chưa trả";
        tv3.setText("Trạng thái: " + trangThai + " | Tiền thuê: " + formatTien(item.tienThue));
        
        return row;
    }

    private boolean checkQuaHan(String ngayMuonStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            Date ngayMuon = sdf.parse(ngayMuonStr);
            if (ngayMuon == null) return false;

            Calendar c = Calendar.getInstance();
            c.setTime(ngayMuon);
            c.add(Calendar.MINUTE, 5);
            
            Date ngayHetHan = c.getTime();
            Date ngayHienTai = new Date();
            
            return ngayHienTai.after(ngayHetHan);
        } catch (ParseException e) {
            return false;
        }
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String q = constraint != null ? constraint.toString().trim() : "";
                ArrayList<PhieuMuonItem> result = new ArrayList<>();

                if (q.isEmpty()) {
                    result = new ArrayList<>(originalData);
                } else {
                    String qLower = q.toLowerCase(Locale.ROOT);
                    for (PhieuMuonItem item : originalData) {
                        if (item == null || item.placeholder) continue;
                        
                        String tenTV = (item.tenTV != null ? item.tenTV : "").toLowerCase(Locale.ROOT);
                        String tenSach = (item.tenSach != null ? item.tenSach : "").toLowerCase(Locale.ROOT);
                        String maSV = (item.maSV != null ? item.maSV : "").toLowerCase(Locale.ROOT);
                        
                        // Kiểm tra trạng thái quá hạn thực tế của phiếu
                        boolean isQuaHan = checkQuaHan(item.ngayMuon) && item.traSach == 0;
                        
                        // Logic tìm kiếm mới: Tìm theo Tên, Sách, MSV hoặc từ khóa "quá hạn"
                        if (tenTV.contains(qLower)
                                || tenSach.contains(qLower)
                                || maSV.contains(qLower)
                                || (isQuaHan && ("quá hạn".contains(qLower) || "qua han".contains(qLower)))) {
                            result.add(item);
                        }
                    }
                }

                FilterResults fr = new FilterResults();
                fr.values = result;
                fr.count = result.size();
                return fr;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                //noinspection unchecked
                filteredData = (ArrayList<PhieuMuonItem>) results.values;
                notifyDataSetChanged();
            }
        };
    }

    private static String formatTien(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String s = raw.trim();
        boolean hasVnd = s.toUpperCase(Locale.ROOT).endsWith("VNĐ");
        if (hasVnd) s = s.substring(0, s.length() - 3).trim();
        String numeric = s.replaceAll("[^0-9.,]", "").replace(',', '.');
        if (numeric.isEmpty()) return raw;
        try {
            double v = Double.parseDouble(numeric);
            NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
            nf.setMaximumFractionDigits(v == Math.floor(v) ? 0 : 3);
            return nf.format(v) + (hasVnd ? " VNĐ" : "");
        } catch (Exception e) {
            return raw;
        }
    }
}
