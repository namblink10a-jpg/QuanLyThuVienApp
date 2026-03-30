package com.example.appquanlysach;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class ThongKeActivity extends AppCompatActivity {
    private TextView tvTongDoanhThu, tvSachDangMuon;
    private ListView lvTopSach;
    private BottomNavigationView bottomNavigation;
    private DbHelper dbHelper;
    private String tenThuThu = "";
    private int lastSelectedNavId = R.id.nav_thong_ke;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_thong_ke);

        Toolbar toolbar = findViewById(R.id.toolbarTK);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setHomeButtonEnabled(false);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainThongKe), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DbHelper(this);
        tvTongDoanhThu = findViewById(R.id.tvTongDoanhThu);
        tvSachDangMuon = findViewById(R.id.tvSachDangMuon);
        lvTopSach = findViewById(R.id.lvTopSach);
        bottomNavigation = findViewById(R.id.bottomNavigationThongKe);
        String tenExtra = getIntent().getStringExtra(MainActivity.EXTRA_TEN_THU_THU);
        if (tenExtra != null) tenThuThu = tenExtra;
        bottomNavigation.setSelectedItemId(R.id.nav_thong_ke);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_thong_ke) {
                lastSelectedNavId = R.id.nav_thong_ke;
                return true;
            }
            if (id == R.id.nav_sach) {
                lastSelectedNavId = R.id.nav_sach;
                Intent i = new Intent(this, HomeActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);
                finish();
                return true;
            }
            if (id == R.id.nav_thanh_vien) {
                lastSelectedNavId = R.id.nav_thanh_vien;
                Intent i = new Intent(this, ThanhVienActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);
                finish();
                return true;
            }
            if (id == R.id.nav_account) {
                bottomNavigation.setSelectedItemId(lastSelectedNavId);
                showAccountBottomSheet();
                return true;
            }
            if (id == R.id.nav_phieu_muon) {
                lastSelectedNavId = R.id.nav_phieu_muon;
                Intent i = new Intent(this, PhieuMuonActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);
                finish();
                return true;
            }
            return false;
        });

        capNhatThongKe();
    }

    private void capNhatThongKe() {
        double doanhThu = dbHelper.getDoanhThu(tenThuThu);
        int soDangMuon = dbHelper.getSoSachDangMuon(tenThuThu);
        ArrayList<String> topSach = dbHelper.getTopSachMuon(tenThuThu);

        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        nf.setMaximumFractionDigits(doanhThu == Math.floor(doanhThu) ? 0 : 2);
        tvTongDoanhThu.setText(nf.format(doanhThu) + " VNĐ");
        tvSachDangMuon.setText(String.valueOf(soDangMuon));

        ArrayList<String> hienThi = new ArrayList<>();
        for (int i = 0; i < topSach.size(); i++) {
            hienThi.add((i + 1) + ". " + topSach.get(i));
        }
        if (hienThi.isEmpty()) {
            hienThi.add("Chưa có dữ liệu phiếu mượn");
        }
        lvTopSach.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, hienThi));
    }

    private void showAccountBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheet = getLayoutInflater().inflate(R.layout.layout_bottom_sheet_account, null);
        TextView tvThuThu = sheet.findViewById(R.id.tvThuThu);
        Button btnDangXuat = sheet.findViewById(R.id.btnDangXuat);

        tvThuThu.setText("Thủ thư: " + tenThuThu);

        btnDangXuat.setOnClickListener(v -> {
            dialog.dismiss();
            new AlertDialog.Builder(ThongKeActivity.this)
                    .setMessage("Bạn có chắc muốn đăng xuất không?")
                    .setPositiveButton("Đồng ý", (d, which) -> {
                        Intent intent = new Intent(ThongKeActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        dialog.setContentView(sheet);
        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_thong_ke);
        }
        capNhatThongKe();
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
