package com.example.appquanlysach;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddPhieuMuonActivity extends AppCompatActivity {
    private EditText edtTenTV, edtMaSV, edtSoDT;
    private AutoCompleteTextView autoCompleteSach;
    private TextView tvNgayMuon, tvTienThue;
    private CheckBox cbDaTra;
    private Button btnSavePM;
    private DbHelper dbHelper;
    private ArrayList<SachOption> dsSach;
    private ArrayList<String> dsTenSach;
    private String ngayMuon;
    private String tenThuThu = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_phieu_muon);

        tenThuThu = getIntent().getStringExtra(MainActivity.EXTRA_TEN_THU_THU);
        if (tenThuThu == null) tenThuThu = "";

        edtTenTV = findViewById(R.id.edtTenTV);
        edtMaSV = findViewById(R.id.edtMaSV);
        edtSoDT = findViewById(R.id.edtSoDT);
        autoCompleteSach = findViewById(R.id.autoCompleteSach);
        tvNgayMuon = findViewById(R.id.tvNgayMuon);
        tvTienThue = findViewById(R.id.tvTienThue);
        cbDaTra = findViewById(R.id.cbDaTra);
        btnSavePM = findViewById(R.id.btnSavePM);
        dbHelper = new DbHelper(this);

        dsSach = dbHelper.getSachOptions(tenThuThu);
        dsTenSach = new ArrayList<>();
        for (SachOption s : dsSach) {
            dsTenSach.add(s.tenSach);
        }

        ArrayAdapter<String> sachAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, dsTenSach);
        autoCompleteSach.setAdapter(sachAdapter);

        // Khởi tạo ngày mượn mặc định là ngày hiện tại
        Calendar calendar = Calendar.getInstance();
        updateLabel(calendar);

        // Sự kiện click để chọn ngày
        tvNgayMuon.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(AddPhieuMuonActivity.this,
                    (view, y, m, d) -> {
                        calendar.set(Calendar.YEAR, y);
                        calendar.set(Calendar.MONTH, m);
                        calendar.set(Calendar.DAY_OF_MONTH, d);
                        updateLabel(calendar);
                    }, year, month, day);
            datePickerDialog.show();
        });

        autoCompleteSach.setOnItemClickListener((parent, view, position, id) -> capNhatTienThue());

        btnSavePM.setOnClickListener(v -> {
            String tenTV = edtTenTV.getText().toString().trim();
            String maSV = edtMaSV.getText().toString().trim();
            String soDT = edtSoDT.getText().toString().trim();
            String tenSachNhap = autoCompleteSach.getText().toString().trim();

            if (tenTV.isEmpty() || maSV.isEmpty() || tenSachNhap.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            SachOption sach = dbHelper.getSachByTenExact(tenSachNhap, tenThuThu);
            if (sach == null) {
                autoCompleteSach.setError("Sách không tồn tại!");
                return;
            }

            int maTV = dbHelper.getThanhVienIdByMaSV(maSV, tenThuThu);
            if (maTV == -1) {
                if (soDT.isEmpty()) {
                    edtSoDT.setError("Vui lòng nhập SĐT cho thành viên mới");
                    return;
                }
                dbHelper.insertThanhVien(tenTV, maSV, soDT, tenThuThu);
                maTV = dbHelper.getThanhVienIdByMaSV(maSV, tenThuThu);
            } else {
                ThanhVienItem tv = dbHelper.getThanhVienById(maTV);
                String soDTCapNhat = soDT.isEmpty() ? (tv != null ? tv.soDT : "") : soDT;
                dbHelper.updateThanhVien(maTV, tenTV, maSV, soDTCapNhat, tenThuThu);
            }

            // KIỂM TRA QUÁ HẠN
            if (dbHelper.coPhieuMuonQuaHan(maTV, tenThuThu)) {
                Toast.makeText(this, "Sinh viên này đang có sách QUÁ HẠN chưa trả, không thể mượn thêm!", Toast.LENGTH_LONG).show();
                return;
            }

            int soDangMuon = dbHelper.getSoLuongDangMuonByMaTV(maTV, tenThuThu);
            if (soDangMuon >= 3) {
                Toast.makeText(this, "Sinh viên này đã mượn tối đa 3 cuốn sách, không thể mượn thêm!", Toast.LENGTH_LONG).show();
                return;
            }

            int soLuongConLai = dbHelper.getSoLuongConLaiByMaSach(sach.maSach, tenThuThu);
            if (soLuongConLai <= 0) {
                Toast.makeText(this, "Sách này đã hết trong kho, vui lòng chọn sách khác!", Toast.LENGTH_LONG).show();
                return;
            }

            String tienThue = dbHelper.getGiaThueByMaSach(sach.maSach);
            if (tienThue.isEmpty()) tienThue = sach.giaThue;
            int traSach = cbDaTra.isChecked() ? 1 : 0;
            boolean ok = dbHelper.insertPhieuMuon(maTV, sach.maSach, ngayMuon, traSach, tienThue, tenThuThu);
            if (ok) {
                Toast.makeText(this, "Đã xử lý phiếu mượn thành công!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, PhieuMuonActivity.class);
                intent.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Thêm phiếu mượn thất bại", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateLabel(Calendar calendar) {
        String myFormat = "dd/MM/yyyy HH:mm";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.getDefault());
        ngayMuon = sdf.format(calendar.getTime());
        tvNgayMuon.setText("Ngày mượn: " + ngayMuon);
    }

    private void capNhatTienThue() {
        String tenSachNhap = autoCompleteSach.getText().toString().trim();
        SachOption sach = dbHelper.getSachByTenExact(tenSachNhap, tenThuThu);
        if (sach != null) {
            tvTienThue.setText("Tiền thuê: " + dbHelper.getGiaThueByMaSach(sach.maSach));
        }
    }
}
