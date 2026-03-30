package com.example.appquanlysach;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddSachActivity extends AppCompatActivity {

    private EditText edTenSach, edGiaThue, edSoLuongTong;
    private Button btnSave;
    private DbHelper dbHelper;
    private String tenThuThu = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_sach);

        tenThuThu = getIntent().getStringExtra(MainActivity.EXTRA_TEN_THU_THU);
        if (tenThuThu == null) tenThuThu = "";

        edTenSach = findViewById(R.id.edTenSach);
        edGiaThue = findViewById(R.id.edGiaThue);
        edSoLuongTong = findViewById(R.id.edSoLuongTong);
        btnSave = findViewById(R.id.btnSave);
        dbHelper = new DbHelper(this);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String tenSach = edTenSach.getText().toString().trim();
                String giaThueStr = edGiaThue.getText().toString().trim();
                String soLuongStr = edSoLuongTong.getText().toString().trim();

                if (tenSach.isEmpty() || giaThueStr.isEmpty() || soLuongStr.isEmpty()) {
                    Toast.makeText(AddSachActivity.this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                    return;
                }

                int soLuongTong;
                try {
                    soLuongTong = Integer.parseInt(soLuongStr);
                } catch (NumberFormatException e) {
                    Toast.makeText(AddSachActivity.this, "Số lượng không hợp lệ", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (soLuongTong < 0) {
                    Toast.makeText(AddSachActivity.this, "Số lượng phải >= 0", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!giaThueStr.trim().toUpperCase().endsWith("VNĐ")) {
                    giaThueStr = giaThueStr.trim() + " VNĐ";
                }

                boolean isInserted = dbHelper.insertSach(tenSach, giaThueStr, soLuongTong, tenThuThu);

                if (isInserted) {
                    Toast.makeText(AddSachActivity.this, "Thêm thành công", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(AddSachActivity.this, HomeActivity.class);
                    intent.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(AddSachActivity.this, "Thêm thất bại", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
