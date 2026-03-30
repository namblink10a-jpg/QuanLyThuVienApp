package com.example.appquanlysach;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddThanhVienActivity extends AppCompatActivity {

    private EditText edTenTV, edMaSV, edSoDT;
    private Button btnSaveTV;
    private DbHelper dbHelper;
    private String tenThuThu = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_thanh_vien);

        tenThuThu = getIntent().getStringExtra(MainActivity.EXTRA_TEN_THU_THU);
        if (tenThuThu == null) tenThuThu = "";

        edTenTV = findViewById(R.id.edTenTV);
        edMaSV = findViewById(R.id.edMaSV);
        edSoDT = findViewById(R.id.edSoDT);
        btnSaveTV = findViewById(R.id.btnSaveTV);
        dbHelper = new DbHelper(this);

        btnSaveTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String tenTV = edTenTV.getText().toString().trim();
                String maSV = edMaSV.getText().toString().trim();
                String soDT = edSoDT.getText().toString().trim();
                if (tenTV.isEmpty() || maSV.isEmpty() || soDT.isEmpty()) {
                    Toast.makeText(AddThanhVienActivity.this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean ok = dbHelper.insertThanhVien(tenTV, maSV, soDT, tenThuThu);
                if (ok) {
                    Toast.makeText(AddThanhVienActivity.this, "Thêm thành công", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(AddThanhVienActivity.this, ThanhVienActivity.class);
                    intent.putExtra(MainActivity.EXTRA_TEN_THU_THU, tenThuThu);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(AddThanhVienActivity.this, "Thêm thất bại", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
