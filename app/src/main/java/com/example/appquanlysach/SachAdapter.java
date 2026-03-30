package com.example.appquanlysach;

import android.widget.Filter;
import android.widget.Filterable;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class SachAdapter extends BaseAdapter implements Filterable {

    private ArrayList<SachItem> originalData;
    private ArrayList<SachItem> filteredData;
    private final LayoutInflater inflater;

    public SachAdapter(Context context, ArrayList<SachItem> data) {
        this.originalData = data != null ? data : new ArrayList<>();
        this.filteredData = new ArrayList<>(this.originalData);
        this.inflater = LayoutInflater.from(context);
    }

    public void setData(ArrayList<SachItem> newData) {
        this.originalData = newData != null ? newData : new ArrayList<>();
        this.filteredData = new ArrayList<>(this.originalData);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return filteredData.size();
    }

    @Override
    public SachItem getItem(int position) {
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
            row = inflater.inflate(R.layout.layout_item_sach, parent, false);
        }

        SachItem item = filteredData.get(position);
        ImageView imgIcon = row.findViewById(R.id.imgIconSach);
        TextView tvTenSach = row.findViewById(R.id.tvTenSach);
        TextView tvGiaSach = row.findViewById(R.id.tvGiaSach);

        tvTenSach.setText(item.tenSach);

        if (item.placeholder) {
            imgIcon.setVisibility(View.GONE);
            tvGiaSach.setVisibility(View.GONE);
        } else {
            imgIcon.setVisibility(View.VISIBLE);
            tvGiaSach.setVisibility(View.VISIBLE);
            imgIcon.setImageResource(R.drawable.ic_book);
            imgIcon.setColorFilter(0xFFFF8C00);
            tvGiaSach.setText(
                    formatGiaHienThi(item.giaThue) +
                            " | Số lượng: " + item.soLuongTong +
                            " - Còn lại: " + item.soLuongConLai
            );
        }

        return row;
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String q = constraint != null ? constraint.toString().trim() : "";
                ArrayList<SachItem> result = new ArrayList<>();

                if (q.isEmpty()) {
                    result = new ArrayList<>(originalData);
                } else {
                    String qLower = q.toLowerCase(Locale.ROOT);
                    for (SachItem item : originalData) {
                        if (item == null || item.placeholder) continue;
                        String ten = item.tenSach != null ? item.tenSach : "";
                        if (ten.toLowerCase(Locale.ROOT).contains(qLower)) {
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
                filteredData = (ArrayList<SachItem>) results.values;
                notifyDataSetChanged();
            }
        };
    }

    /**
     * Hiển thị giá đẹp: tách phần số (có thể thập phân), nhóm theo locale vi-VN, giữ hậu tố VNĐ.
     */
    static String formatGiaHienThi(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String t = raw.trim();
        String upper = t.toUpperCase(Locale.ROOT);
        boolean coVnd = upper.endsWith("VNĐ");
        String phanSo = t;
        if (coVnd) {
            phanSo = t.substring(0, t.length() - 3).trim();
        }

        StringBuilder chuSo = new StringBuilder();
        boolean daCoDauCham = false;
        for (int i = 0; i < phanSo.length(); i++) {
            char c = phanSo.charAt(i);
            if (Character.isDigit(c)) {
                chuSo.append(c);
            } else if ((c == '.' || c == ',') && !daCoDauCham) {
                chuSo.append('.');
                daCoDauCham = true;
            } else if (!Character.isWhitespace(c)) {
                break;
            }
        }

        if (chuSo.length() == 0) {
            return "Giá: " + t;
        }

        try {
            double giaTri = Double.parseDouble(chuSo.toString());
            NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
            nf.setMaximumFractionDigits(3);
            if (giaTri == Math.floor(giaTri)) {
                nf.setMaximumFractionDigits(0);
            }
            String soDep = nf.format(giaTri);
            return "Giá: " + soDep + (coVnd ? " VNĐ" : "");
        } catch (NumberFormatException e) {
            return "Giá: " + t;
        }
    }
}
