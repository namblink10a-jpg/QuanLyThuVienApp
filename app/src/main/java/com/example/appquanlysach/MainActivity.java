package com.example.appquanlysach;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_TEN_THU_THU = "extra_ten_thu_thu";

    // Bước 1: Khai báo các "biến" để đại diện cho các ô trên giao diện
    EditText edUser, edPass;
    Button btnLogin;
    TextView tvDangKy;
    TextView tvQuenMatKhau;
    DbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Kết nối với file giao diện xml

        // Bước 2: Ánh xạ (Kết nối ID từ giao diện vào code Java)
        edUser = findViewById(R.id.edUser);
        edPass = findViewById(R.id.edPass);
        btnLogin = findViewById(R.id.btnLogin);
        tvDangKy = findViewById(R.id.tvDangKy);
        tvQuenMatKhau = findViewById(R.id.textView4);
        dbHelper = new DbHelper(this);

        tvDangKy.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        if (tvQuenMatKhau != null) {
            tvQuenMatKhau.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ForgotPasswordActivity.class);
                startActivity(intent);
            });
        }

        // Bước 3: Lập trình sự kiện khi bấm nút Đăng nhập
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Lấy chữ người dùng vừa gõ vào 2 ô
                String user = edUser.getText().toString().trim();
                String pass = edPass.getText().toString();

                if (dbHelper.checkLogin(user, pass)) {
                    // 1. Hiện thông báo
                    Toast.makeText(MainActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

                    // 2. Lệnh chuyển từ màn hình MainActivity sang màn hình HomeActivity
                    Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                    intent.putExtra(EXTRA_TEN_THU_THU, user);
                    startActivity(intent);

                    // 3. Đóng màn hình đăng nhập lại
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}