package com.example.appquanlysach;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class ThanhVienAdapter extends BaseAdapter implements Filterable {

    private ArrayList<ThanhVienItem> originalData;
    private ArrayList<ThanhVienItem> filteredData;
    private final LayoutInflater inflater;

    public ThanhVienAdapter(Context context, ArrayList<ThanhVienItem> data) {
        this.originalData = data != null ? data : new ArrayList<>();
        this.filteredData = new ArrayList<>(this.originalData);
        this.inflater = LayoutInflater.from(context);
    }

    public void setData(ArrayList<ThanhVienItem> newData) {
        this.originalData = newData != null ? newData : new ArrayList<>();
        this.filteredData = new ArrayList<>(this.originalData);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return filteredData.size();
    }

    @Override
    public ThanhVienItem getItem(int position) {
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
            row = inflater.inflate(R.layout.layout_item_thanh_vien, parent, false);
        }

        ThanhVienItem item = filteredData.get(position);
        ImageView img = row.findViewById(R.id.imgIconThanhVien);
        TextView tvTen = row.findViewById(R.id.tvTenTV);
        TextView tvThongTin = row.findViewById(R.id.tvThongTinTV);

        tvTen.setText(item.tenTV);
        if (item.placeholder) {
            img.setVisibility(View.GONE);
            tvThongTin.setVisibility(View.GONE);
        } else {
            img.setVisibility(View.VISIBLE);
            tvThongTin.setVisibility(View.VISIBLE);
            img.setImageResource(R.drawable.ic_person);
            img.setColorFilter(0xFFFF8C00);
            tvThongTin.setText("Mã SV: " + item.maSV + " - SĐT: " + item.soDT);
        }
        return row;
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String q = constraint != null ? constraint.toString().trim() : "";
                ArrayList<ThanhVienItem> result = new ArrayList<>();

                if (q.isEmpty()) {
                    result = new ArrayList<>(originalData);
                } else {
                    String qLower = q.toLowerCase(Locale.ROOT);
                    for (ThanhVienItem item : originalData) {
                        if (item == null || item.placeholder) continue;
                        String ten = item.tenTV != null ? item.tenTV : "";
                        String ma = item.maSV != null ? item.maSV : "";
                        if (ten.toLowerCase(Locale.ROOT).contains(qLower) || ma.toLowerCase(Locale.ROOT).contains(qLower)) {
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
                filteredData = (ArrayList<ThanhVienItem>) results.values;
                notifyDataSetChanged();
            }
        };
    }
}
