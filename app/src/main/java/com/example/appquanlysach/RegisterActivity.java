package com.example.appquanlysach;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText edMaTT;
    private EditText edHoTen;
    private EditText edMatKhau;
    private EditText edNhapLaiPass;
    private EditText edTraLoi;
    private Spinner spCauHoi;
    private Button btnDangKy;
    private Button btnHuy;

    private DbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DbHelper(this);

        edMaTT = findViewById(R.id.edMaTT);
        edHoTen = findViewById(R.id.edHoTen);
        edMatKhau = findViewById(R.id.edMatKhau);
        edNhapLaiPass = findViewById(R.id.edNhapLaiPass);
        spCauHoi = findViewById(R.id.spCauHoi);
        edTraLoi = findViewById(R.id.edTraLoi);

        btnDangKy = findViewById(R.id.btnDangKy);
        btnHuy = findViewById(R.id.btnHuy);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.security_questions,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCauHoi.setAdapter(adapter);

        btnDangKy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleRegister();
            }
        });

        btnHuy.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        String ma = edMaTT.getText().toString().trim();
        String ten = edHoTen.getText().toString().trim();
        String pass = edMatKhau.getText().toString();
        String nhapLai = edNhapLaiPass.getText().toString();
        String cauHoi = spCauHoi.getSelectedItem() != null ? spCauHoi.getSelectedItem().toString().trim() : "";
        String traLoi = edTraLoi.getText().toString().trim();

        if (ma.isEmpty() || ten.isEmpty() || pass.isEmpty() || nhapLai.isEmpty() || cauHoi.isEmpty() || traLoi.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!pass.equals(nhapLai)) {
            Toast.makeText(this, "Mật khẩu không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok = dbHelper.insertThuThu(ma, ten, pass, cauHoi, traLoi);
        if (ok) {
            Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Mã thủ thư đã tồn tại!", Toast.LENGTH_SHORT).show();
        }
    }
}

