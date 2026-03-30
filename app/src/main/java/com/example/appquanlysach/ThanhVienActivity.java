package com.example.appquanlysach;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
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

public class ThanhVienActivity extends AppCompatActivity {

    private static final String MSG_TRONG = "Chưa có thành viên nào";

    ListView lvThanhVien;
    DbHelper dbHelper;
    BottomNavigationView bottomNavigation;
    private SearchView searchThanhVien;
    private ThanhVienAdapter thanhVienAdapter;
    private String currentQueryThanhVien = "";
    private String tenThuThu = "";
    private int lastSelectedNavId = R.id.nav_thanh_vien;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_thanh_vien);

        Toolbar toolbar = findViewById(R.id.toolbarTV);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainThanhVien), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DbHelper(this);
        lvThanhVien = findViewById(R.id.lvThanhVien);
        searchThanhVien = findViewById(R.id.searchThanhVien);
        bottomNavigation = findViewById(R.id.bottomNavigationTV);
        String tenExtra = getIntent().getStringExtra(MainActivity.EXTRA_TEN_THU_THU);
        if (tenExtra != null) tenThuThu = tenExtra;
        bottomNavigation.setSelectedItemId(R.id.nav_thanh_vien);

        bottomNavigation.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_thanh_vien) {
                lastSelectedNavId = R.id.nav_thanh_vien;
                return true;
            }
            if (item.getItemId() == R.id.nav_sach) {
                lastSelectedNavId = R.id.nav_sach;
                Intent i = new Intent(ThanhVienActivity.this, HomeActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);f
                finish();
                return true;
            }
            if (item.getItemId() == R.id.nav_account) {
                bottomNavigation.setSelectedItemId(lastSelectedNavId);
                showAccountBottomSheet();
                return true;
            }
            if (item.getItemId() == R.id.nav_phieu_muon) {
                lastSelectedNavId = R.id.nav_phieu_muon;
                Intent i = new Intent(ThanhVienActivity.this, PhieuMuonActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);
                finish();
                return true;
            }
            if (item.getItemId() == R.id.nav_thong_ke) {
                lastSelectedNavId = R.id.nav_thong_ke;
                Intent i = new Intent(ThanhVienActivity.this, ThongKeActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);
                finish();
                return true;
            }
            return false;
        });

        searchThanhVien.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQueryThanhVien = newText != null ? newText : "";
                if (thanhVienAdapter != null) {
                    thanhVienAdapter.getFilter().filter(currentQueryThanhVien);
                }
                return true;
            }
        });

        capNhatDanhSach();

        lvThanhVien.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ThanhVienItem item = (ThanhVienItem) parent.getItemAtPosition(position);
                if (item == null || item.placeholder) {
                    return;
                }
                Intent intent = new Intent(ThanhVienActivity.this, DetailActivity.class);
                intent.putExtra(DetailActivity.EXTRA_TYPE, "ThanhVien");
                intent.putExtra(DetailActivity.EXTRA_ID, item.id);
                intent.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(intent);
            }
        });

        lvThanhVien.setOnItemLongClickListener((parent, view, position, id) -> {
            ThanhVienItem item = (ThanhVienItem) parent.getItemAtPosition(position);
            if (item == null || item.placeholder) {
                return true;
            }
            PopupMenu menu = new PopupMenu(ThanhVienActivity.this, view);
            menu.getMenuInflater().inflate(R.menu.item_actions_menu, menu.getMenu());
            menu.setOnMenuItemClickListener(menuItem -> {
                int itemId = menuItem.getItemId();
                if (itemId == R.id.action_edit) {
                    suaThanhVien(item);
                    return true;
                } else if (itemId == R.id.action_delete) {
                    // SỬA LỖI: Kiểm tra toàn bộ lịch sử phiếu mượn của thành viên này
                    if (!dbHelper.canDeleteThanhVien(item.id, tenThuThu)) {
                        new AlertDialog.Builder(ThanhVienActivity.this)
                                .setTitle("Không thể xóa!")
                                .setMessage("Thành viên này đã từng mượn sách. Bạn không thể xóa để giữ lại lịch sử hệ thống.")
                                .setPositiveButton("Đã hiểu", null)
                                .show();
                        return true;
                    }

                    new AlertDialog.Builder(ThanhVienActivity.this)
                            .setMessage("Xóa thành viên này?")
                            .setPositiveButton("Có", (dialog, which) -> {
                                if (dbHelper.deleteThanhVien(item.id, tenThuThu)) {
                                    Toast.makeText(ThanhVienActivity.this, "Đã xóa thành viên", Toast.LENGTH_SHORT).show();
                                    capNhatDanhSach();
                                } else {
                                    Toast.makeText(ThanhVienActivity.this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                                }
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

        FloatingActionButton fab = findViewById(R.id.fabAddThanhVien);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(ThanhVienActivity.this, AddThanhVienActivity.class);
            intent.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
            startActivity(intent);
        });
    }

    private void capNhatDanhSach() {
        ArrayList<ThanhVienItem> ds = dbHelper.getAllThanhVien(tenThuThu);
        if (ds.isEmpty()) {
            ds.add(new ThanhVienItem(-1, MSG_TRONG, "", "", true));
        }
        if (thanhVienAdapter == null) {
            thanhVienAdapter = new ThanhVienAdapter(this, ds);
            lvThanhVien.setAdapter(thanhVienAdapter);
        } else {
            thanhVienAdapter.setData(ds);
            thanhVienAdapter.getFilter().filter(currentQueryThanhVien);
        }
    }

    private void suaThanhVien(ThanhVienItem item) {
        final EditText edTen = new EditText(ThanhVienActivity.this);
        edTen.setHint("Tên thành viên");
        edTen.setText(item.tenTV);

        final EditText edMaSV = new EditText(ThanhVienActivity.this);
        edMaSV.setHint("Mã sinh viên");
        edMaSV.setText(item.maSV);

        final EditText edSoDT = new EditText(ThanhVienActivity.this);
        edSoDT.setHint("Số điện thoại");
        edSoDT.setText(item.soDT);

        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        int gap = (int) (12 * getResources().getDisplayMetrics().density);

        LinearLayout layout = new LinearLayout(ThanhVienActivity.this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, 0);

        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp1.bottomMargin = gap;
        edTen.setLayoutParams(lp1);

        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp2.bottomMargin = gap;
        edMaSV.setLayoutParams(lp2);

        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        edSoDT.setLayoutParams(lp3);

        layout.addView(edTen);
        layout.addView(edMaSV);
        layout.addView(edSoDT);

        AlertDialog dialog = new AlertDialog.Builder(ThanhVienActivity.this)
                .setTitle("Sửa thành viên")
                .setView(layout)
                .setPositiveButton("Cập nhật", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String tenMoi = edTen.getText().toString().trim();
                    String maSVMoi = edMaSV.getText().toString().trim();
                    String soDTMoi = edSoDT.getText().toString().trim();
                    if (tenMoi.isEmpty() || maSVMoi.isEmpty() || soDTMoi.isEmpty()) {
                        Toast.makeText(ThanhVienActivity.this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (dbHelper.updateThanhVien(item.id, tenMoi, maSVMoi, soDTMoi, tenThuThu)) {
                        Toast.makeText(ThanhVienActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        capNhatDanhSach();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(ThanhVienActivity.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                    }
                }));
        dialog.show();
    }

    private void showAccountBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheet = getLayoutInflater().inflate(R.layout.layout_bottom_sheet_account, null);
        TextView tvThuThu = sheet.findViewById(R.id.tvThuThu);
        Button btnDangXuat = sheet.findViewById(R.id.btnDangXuat);

        tvThuThu.setText("Thủ thư: " + tenThuThu);

        btnDangXuat.setOnClickListener(v -> {
            dialog.dismiss();
            new AlertDialog.Builder(ThanhVienActivity.this)
                    .setMessage("Bạn có chắc muốn đăng xuất không?")
                    .setPositiveButton("Đồng ý", (d, which) -> {
                        Intent intent = new Intent(ThanhVienActivity.this, MainActivity.class);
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
            bottomNavigation.setSelectedItemId(R.id.nav_thanh_vien);
        }
        capNhatDanhSach();
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
