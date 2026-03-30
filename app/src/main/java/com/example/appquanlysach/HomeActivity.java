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
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private static final String MSG_TRONG = "Chưa có sách nào trong thư viện";
    private String tenThuThu = "";
    private int lastSelectedNavId = R.id.nav_sach;

    ListView lvSach;
    DbHelper dbHelper;
    BottomNavigationView bottomNavigation;
    private SearchView searchSach;
    private SachAdapter sachAdapter;
    private String currentQuerySach = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DbHelper(this);
        lvSach = findViewById(R.id.lvSach);
        searchSach = findViewById(R.id.searchSach);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        String tenExtra = getIntent().getStringExtra(MainActivity.EXTRA_TEN_THU_THU);
        if (tenExtra != null) tenThuThu = tenExtra;
        bottomNavigation.setSelectedItemId(R.id.nav_sach);
        capNhatDanhSach();

        searchSach.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                currentQuerySach = newText != null ? newText : "";
                if (sachAdapter != null) {
                    sachAdapter.getFilter().filter(currentQuerySach);
                }
                return true;
            }
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_sach) {
                lastSelectedNavId = R.id.nav_sach;
                return true;
            }
            if (item.getItemId() == R.id.nav_thanh_vien) {
                lastSelectedNavId = R.id.nav_thanh_vien;
                Intent i = new Intent(HomeActivity.this, ThanhVienActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);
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
                Intent i = new Intent(HomeActivity.this, PhieuMuonActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);
                finish();
                return true;
            }
            if (item.getItemId() == R.id.nav_thong_ke) {
                lastSelectedNavId = R.id.nav_thong_ke;
                Intent i = new Intent(HomeActivity.this, ThongKeActivity.class);
                i.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(i);
                finish();
                return true;
            }
            return false;
        });

        lvSach.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SachItem item = (SachItem) parent.getItemAtPosition(position);
                if (item == null || item.placeholder) {
                    return;
                }
                Intent intent = new Intent(HomeActivity.this, DetailActivity.class);
                intent.putExtra(DetailActivity.EXTRA_TYPE, "Sach");
                intent.putExtra(DetailActivity.EXTRA_ID, item.maSach);
                intent.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(intent);
            }
        });

        lvSach.setOnItemLongClickListener((parent, view, position, id) -> {
            SachItem item = (SachItem) parent.getItemAtPosition(position);
            if (item == null || item.placeholder) {
                return true;
            }
            PopupMenu menu = new PopupMenu(HomeActivity.this, view);
            menu.getMenuInflater().inflate(R.menu.item_actions_menu, menu.getMenu());
            menu.setOnMenuItemClickListener(menuItem -> {
                int itemId = menuItem.getItemId();
                if (itemId == R.id.action_edit) {
                    suaSach(item);
                    return true;
                } else if (itemId == R.id.action_delete) {

                    if (!dbHelper.canDeleteSach(item.maSach, tenThuThu)) {
                        new AlertDialog.Builder(HomeActivity.this)
                                .setTitle("Không thể xóa!")
                                .setMessage("Sách này đã từng được mượn. Bạn không thể xóa để đảm bảo tính toàn vẹn của lịch sử hệ thống.")
                                .setPositiveButton("Đã hiểu", null)
                                .show();
                        return true;
                    }

                    new AlertDialog.Builder(HomeActivity.this)
                            .setMessage("Xóa sách này?")
                            .setPositiveButton("Có", (dialog, which) -> {
                                if (dbHelper.xoaSachTheoTen(item.tenSach, tenThuThu)) {
                                    Toast.makeText(HomeActivity.this, "Đã xóa sách", Toast.LENGTH_SHORT).show();
                                    capNhatDanhSach();
                                } else {
                                    Toast.makeText(HomeActivity.this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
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

        FloatingActionButton fabAddSach = findViewById(R.id.fabAddSach);
        fabAddSach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, AddSachActivity.class);
                intent.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                startActivity(intent);
            }
        });
    }

    private void suaSach(SachItem item) {
        final EditText edTen = new EditText(HomeActivity.this);
        edTen.setHint("Tên sách");
        edTen.setText(item.tenSach);

        final EditText edGia = new EditText(HomeActivity.this);
        edGia.setHint("Giá thuê");
        edGia.setText(item.giaThue);

        final EditText edSoLuong = new EditText(HomeActivity.this);
        edSoLuong.setHint("Số lượng tổng");
        edSoLuong.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        edSoLuong.setText(String.valueOf(item.soLuongTong));

        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        int gap = (int) (12 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(HomeActivity.this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, 0);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = gap;
        edTen.setLayoutParams(lp);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp2.bottomMargin = gap;
        edGia.setLayoutParams(lp2);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        edSoLuong.setLayoutParams(lp3);

        layout.addView(edTen);
        layout.addView(edGia);
        layout.addView(edSoLuong);

        final String tenCu = item.tenSach;
        AlertDialog dialog = new AlertDialog.Builder(HomeActivity.this)
                .setTitle("Sửa sách")
                .setView(layout)
                .setPositiveButton("Cập nhật", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String tenMoi = edTen.getText().toString().trim();
            String giaMoi = edGia.getText().toString().trim();
            String soLuongStr = edSoLuong.getText().toString().trim();
            if (tenMoi.isEmpty() || giaMoi.isEmpty() || soLuongStr.isEmpty()) {
                Toast.makeText(HomeActivity.this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
            int soLuongTong;
            try {
                soLuongTong = Integer.parseInt(soLuongStr);
            } catch (NumberFormatException e) {
                Toast.makeText(HomeActivity.this, "Số lượng không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }
            if (soLuongTong < 0) {
                Toast.makeText(HomeActivity.this, "Số lượng phải >= 0", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!giaMoi.toUpperCase().endsWith("VNĐ")) {
                giaMoi = giaMoi.trim() + " VNĐ";
            }
            if (dbHelper.updateSach(tenCu, tenMoi, giaMoi, soLuongTong, tenThuThu)) {
                Toast.makeText(HomeActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                capNhatDanhSach();
                dialog.dismiss();
            } else {
                Toast.makeText(HomeActivity.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
            }
        }));
        dialog.show();
    }

    private void capNhatDanhSach() {
        ArrayList<SachItem> ds = dbHelper.getAllSachItems(tenThuThu);

        if (ds.isEmpty()) {
            ds.add(new SachItem(-1, MSG_TRONG, "", 0, 0, true));
        }

        if (sachAdapter == null) {
            sachAdapter = new SachAdapter(this, ds);
            lvSach.setAdapter(sachAdapter);
        } else {
            sachAdapter.setData(ds);
            sachAdapter.getFilter().filter(currentQuerySach);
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
            new AlertDialog.Builder(HomeActivity.this)
                    .setMessage("Bạn có chắc muốn đăng xuất không?")
                    .setPositiveButton("Đồng ý", (d, which) -> {
                        Intent intent = new Intent(HomeActivity.this, MainActivity.class);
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
            bottomNavigation.setSelectedItemId(R.id.nav_sach);
        }
        capNhatDanhSach();
    }
}
