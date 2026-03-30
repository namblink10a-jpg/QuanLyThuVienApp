package com.example.appquanlysach;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText edMaTT;
    private Button btnKiemTra;

    private LinearLayout layoutStep2;
    private TextView tvCauHoi;
    private EditText edTraLoi;

    private LinearLayout layoutStep3;
    private EditText edMatKhauMoi;
    private EditText edXacNhanMatKhau;
    private Button btnCapNhat;

    private DbHelper dbHelper;
    private String expectedTraLoi = null;
    private String currentMaTT = null;
    private boolean isMatched = false;
    private TextWatcher traLoiWatcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        dbHelper = new DbHelper(this);

        edMaTT = findViewById(R.id.edMaTT);
        btnKiemTra = findViewById(R.id.btnKiemTra);

        layoutStep2 = findViewById(R.id.layoutStep2);
        tvCauHoi = findViewById(R.id.tvCauHoi);
        edTraLoi = findViewById(R.id.edTraLoi);

        layoutStep3 = findViewById(R.id.layoutStep3);
        edMatKhauMoi = findViewById(R.id.edMatKhauMoi);
        edXacNhanMatKhau = findViewById(R.id.edXacNhanMatKhau);
        btnCapNhat = findViewById(R.id.btnCapNhat);

        btnCapNhat.setOnClickListener(v -> {
            if (!isMatched) {
                Toast.makeText(this, "Vui lòng trả lời đúng câu hỏi bảo mật", Toast.LENGTH_SHORT).show();
                return;
            }

            String passMoi = edMatKhauMoi.getText().toString().trim();
            String passXacNhan = edXacNhanMatKhau.getText().toString().trim();
            if (passMoi.isEmpty() || passXacNhan.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ mật khẩu mới", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!passMoi.equals(passXacNhan)) {
                Toast.makeText(this, "Mật khẩu không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = dbHelper.updateMatKhauThuThu(currentMaTT, passMoi);
            if (ok) {
                Toast.makeText(this, "Cập nhật mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        btnKiemTra.setOnClickListener(v -> {
            String maTT = edMaTT.getText().toString().trim();
            if (maTT.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Mã thủ thư", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] data = dbHelper.getThuThuCauHoiVaTraLoi(maTT);
            if (data == null) {
                Toast.makeText(this, "Không tìm thấy Mã thủ thư", Toast.LENGTH_SHORT).show();
                layoutStep2.setVisibility(View.GONE);
                layoutStep3.setVisibility(View.GONE);
                expectedTraLoi = null;
                currentMaTT = null;
                isMatched = false;
                edTraLoi.setText("");
                edMatKhauMoi.setText("");
                edXacNhanMatKhau.setText("");
                return;
            }

            String cauHoi = data[0] != null ? data[0] : "";
            String traLoi = data[1] != null ? data[1] : "";

            currentMaTT = maTT;
            expectedTraLoi = traLoi; // đã chuẩn hóa (lowercase/trim) lúc lưu
            isMatched = false;

            tvCauHoi.setText(cauHoi);
            edTraLoi.setText("");
            edMatKhauMoi.setText("");
            edXacNhanMatKhau.setText("");

            layoutStep2.setVisibility(View.VISIBLE);
            layoutStep3.setVisibility(View.GONE);

            if (traLoiWatcher == null) {
                traLoiWatcher = new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        if (expectedTraLoi == null) return;
                        String nhap = s != null ? s.toString() : "";
                        String nhapChuanHoa = nhap.toLowerCase().trim();

                        boolean match = !nhapChuanHoa.isEmpty() && nhapChuanHoa.equals(expectedTraLoi);
                        if (match && !isMatched) {
                            isMatched = true;
                            layoutStep3.setVisibility(View.VISIBLE);
                        } else if (!match && isMatched) {
                            isMatched = false;
                            layoutStep3.setVisibility(View.GONE);
                            edMatKhauMoi.setText("");
                            edXacNhanMatKhau.setText("");
                        }
                    }
                };
            }

            edTraLoi.removeTextChangedListener(traLoiWatcher);
            edTraLoi.addTextChangedListener(traLoiWatcher);
        });
    }
}

