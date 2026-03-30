package com.example.appquanlysach;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class PhieuMuonActivity extends AppCompatActivity {
    private static final String MSG_TRONG = "Chưa có phiếu mượn nào";
    private ListView lvPhieuMuon;
    private BottomNavigationView bottomNavigation;
    private DbHelper dbHelper;
    private int traSachFilter = -1;
    private SearchView searchPhieuMuon;
    private PhieuMuonAdapter phieuMuonAdapter;
    private String currentQueryPhieuMuon = "";
    private String tenThuThu = "";
    private int lastSelectedNavId = R.id.nav_phieu_muon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_phieu_muon);

        Toolbar toolbar = findViewById(R.id.toolbarPM);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainPhieuMuon), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DbHelper(this);
        lvPhieuMuon = findViewById(R.id.lvPhieuMuon);
        searchPhieuMuon = findViewById(R.id.searchPhieuMuon);
        bottomNavigation = findViewById(R.id.bottomNavigationPM);
        String tenExtra = getIntent().getStringExtra(MainActivity.EXTRA_TEN_THU_THU);
        if (tenExtra != null) tenThuThu = tenExtra;
        Button btnDangMuon = findViewById(R.id.btnDangMuon);
        Button btnDaTra = findViewById(R.id.btnDaTra);
        bottomNavigation.setSelectedItemId(R.id.nav_phieu_muon);

        searchPhieuMuon.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQueryPhieuMuon = newText != null ? newText : "";
                if (phieuMuonAdapter != null) {
                    phieuMuonAdapter.getFilter().filter(currentQueryPhieuMuon);
                }
                return true;
            }
        });

        capNhatDanhSach();

        btnDangMuon.setOnClickListener(v -> {
            traSachFilter = 0;
            capNhatDanhSach();
        });
        btnDaTra.setOnClickListener(v -> {
            traSachFilter = 1;
            capNhatDanhSach();
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_phieu_muon) {
                lastSelectedNavId = R.id.nav_phieu_muon;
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
            if (id == R.id.nav_thong_ke) {
                lastSelectedNavId = R.id.nav_thong_ke;
                Intent i = new Intent(this, ThongKeActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);
                finish();
                return true;
            }
            return false;
        });

        lvPhieuMuon.setOnItemLongClickListener((parent, view, position, id) -> {
            PhieuMuonItem item = (PhieuMuonItem) parent.getItemAtPosition(position);
            if (item == null || item.placeholder) return true;
            PopupMenu menu = new PopupMenu(this, view);
            menu.getMenuInflater().inflate(R.menu.item_actions_menu, menu.getMenu());
            menu.setOnMenuItemClickListener(menuItem -> {
                int itemId = menuItem.getItemId();
                if (itemId == R.id.action_edit) {
                    suaPhieuMuon(item);
                    return true;
                } else if (itemId == R.id.action_delete) {
                    new AlertDialog.Builder(this)
                            .setMessage("Xóa phiếu mượn này?")
                            .setPositiveButton("Có", (dialog, which) -> {
                                dbHelper.deletePhieuMuon(item.id, tenThuThu);
                                capNhatDanhSach();
                            })
                            .setNegativeButton("Không", null)
                            .show();
                    return true;
                }
                return false;
            });
            menu.show();
            return true;
        });

        lvPhieuMuon.setOnItemClickListener((parent, view, position, id) -> {
            PhieuMuonItem item = (PhieuMuonItem) parent.getItemAtPosition(position);
            if (item == null || item.placeholder) return;
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_TYPE, "PhieuMuon");
            intent.putExtra(DetailActivity.EXTRA_ID, item.id);
            intent.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
            startActivity(intent);
        });

        FloatingActionButton fab = findViewById(R.id.fabAddPhieuMuon);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddPhieuMuonActivity.class);
            intent.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
            startActivity(intent);
        });
    }

    private void capNhatDanhSach() {
        ArrayList<PhieuMuonItem> ds = dbHelper.getAllPhieuMuon(traSachFilter, tenThuThu);
        if (ds.isEmpty()) ds.add(new PhieuMuonItem(-1, -1, -1, MSG_TRONG, "", "", "", 0, "", true));
        if (phieuMuonAdapter == null) {
            phieuMuonAdapter = new PhieuMuonAdapter(this, ds);
            lvPhieuMuon.setAdapter(phieuMuonAdapter);
        } else {
            phieuMuonAdapter.setData(ds);
            phieuMuonAdapter.getFilter().filter(currentQueryPhieuMuon);
        }
    }

    private void showAccountBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheet = getLayoutInflater().inflate(R.layout.layout_bottom_sheet_account, null);
        TextView tvThuThu = sheet.findViewById(R.id.tvThuThu);
        Button btnDangXuat = sheet.findViewById(R.id.btnDangXuat);

        tvThuThu.setText("Thủ thư: " + tenThuThu);

        btnDangXuat.setOnClickListener(v -> {
            dialog.dismiss();
            new AlertDialog.Builder(this)
                    .setMessage("Bạn có chắc muốn đăng xuất không?")
                    .setPositiveButton("Đồng ý", (d, which) -> {
                        Intent intent = new Intent(this, MainActivity.class);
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

    private void suaPhieuMuon(PhieuMuonItem item) {
        EditText edNgay = new EditText(this);
        edNgay.setHint("Ngày mượn");
        edNgay.setText(item.ngayMuon);

        EditText edTien = new EditText(this);
        edTien.setHint("Tiền thuê");
        edTien.setText(item.tienThue);

        Spinner spTrangThai = new Spinner(this);
        ArrayList<String> statuses = new ArrayList<>();
        statuses.add("Chưa trả");
        statuses.add("Đã trả");
        spTrangThai.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));
        spTrangThai.setSelection(item.traSach == 1 ? 1 : 0);

        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        int gap = (int) (12 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, 0);

        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp1.bottomMargin = gap;
        edNgay.setLayoutParams(lp1);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp2.bottomMargin = gap;
        edTien.setLayoutParams(lp2);
        layout.addView(edNgay);
        layout.addView(edTien);
        layout.addView(spTrangThai);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Sửa phiếu mượn")
                .setView(layout)
                .setPositiveButton("Cập nhật", null)
                .setNegativeButton("Hủy", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String ngay = edNgay.getText().toString().trim();
            String tien = edTien.getText().toString().trim();
            if (ngay.isEmpty() || tien.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
            int tra = spTrangThai.getSelectedItemPosition() == 1 ? 1 : 0;
            if (dbHelper.updatePhieuMuon(item.id, item.maTV, item.maSach, ngay, tra, tien, tenThuThu)) {
                Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                capNhatDanhSach();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
            }
        }));
        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigation != null) bottomNavigation.setSelectedItemId(R.id.nav_phieu_muon);
        capNhatDanhSach();
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
