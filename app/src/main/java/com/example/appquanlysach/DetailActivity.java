package com.example.appquanlysach;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class DetailActivity extends AppCompatActivity {
    public static final String EXTRA_TYPE = "type";
    public static final String EXTRA_ID = "id";

    private DbHelper dbHelper;
    private TextView tvTitle, tv1, tv2, tv3, tvSubLabel;
    private ListView lvSubData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onSupportNavigateUp());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainDetail), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DbHelper(this);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tv1 = findViewById(R.id.tvInfo1);
        tv2 = findViewById(R.id.tvInfo2);
        tv3 = findViewById(R.id.tvInfo3);
        tvSubLabel = findViewById(R.id.tvSubListLabel);
        lvSubData = findViewById(R.id.lvSubData);

        String type = getIntent().getStringExtra(EXTRA_TYPE);
        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        if (type == null || id == -1) {
            finish();
            return;
        }

        switch (type) {
            case "Sach":
                hienThiChiTietSach(id);
                break;
            case "ThanhVien":
                hienThiChiTietThanhVien(id);
                break;
            case "PhieuMuon":
                hienThiChiTietPhieuMuon(id);
                break;
            default:
                finish();
                break;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    private void hienThiChiTietSach(int maSach) {
        SachItem s = dbHelper.getSachById(maSach);
        if (s == null) {
            finish();
            return;
        }
        tvTitle.setText("Chi tiết Sách");
        tv1.setText("Tên sách: " + s.tenSach);
        tv2.setText("Giá thuê: " + s.giaThue);
        tv3.setText("Số lượng: " + s.soLuongTong + " - Còn lại: " + s.soLuongConLai);
        tvSubLabel.setText("Sinh viên đang mượn");
        ArrayList<String> ds = dbHelper.getDanhSachNguoiDangMuonSach(maSach);
        if (ds.isEmpty()) ds.add("Không có ai đang mượn");
        lvSubData.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ds));
    }

    private void hienThiChiTietThanhVien(int maTV) {
        ThanhVienItem tv = dbHelper.getThanhVienById(maTV);
        if (tv == null) {
            finish();
            return;
        }
        tvTitle.setText("Chi tiết Thành viên");
        tv1.setText("Tên: " + tv.tenTV);
        tv2.setText("Mã SV: " + tv.maSV);
        tv3.setText("SĐT: " + tv.soDT);
        tvSubLabel.setText("Sách đã/đang mượn");
        ArrayList<String> ds = dbHelper.getDanhSachSachCuaThanhVien(maTV);
        if (ds.isEmpty()) ds.add("Chưa có phiếu mượn");
        lvSubData.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ds));
    }

    private void hienThiChiTietPhieuMuon(int id) {
        PhieuMuonItem pm = dbHelper.getPhieuMuonById(id);
        if (pm == null) {
            finish();
            return;
        }
        tvTitle.setText("Chi tiết Phiếu mượn");
        tv1.setText("Thành viên: " + pm.tenTV);
        tv2.setText("Sách: " + pm.tenSach + " | Ngày mượn: " + pm.ngayMuon);
        tv3.setText("Trạng thái: " + (pm.traSach == 1 ? "Đã trả" : "Chưa trả") + " | Tiền thuê: " + pm.tienThue);
        tvSubLabel.setText("Thông tin thêm");
        ArrayList<String> ds = new ArrayList<>();
        ds.add("Mã thành viên: " + pm.maTV);
        ds.add("Mã sách: " + pm.maSach);
        lvSubData.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ds));
    }
}
