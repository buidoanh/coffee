package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.appadminapp.R;
import com.example.appadminapp.database.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    EditText etUsername_login, etPassword_login;
    Button btnLogin_login;
    TextView tvRegister_login, tvForgot_login;
    ImageView ivTogglePassword_login;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = DatabaseHelper.getInstance(this);

        etUsername_login = findViewById(R.id.etUsername_login);
        etPassword_login = findViewById(R.id.etPassword_login);
        btnLogin_login = findViewById(R.id.btnLogin_login);
        tvRegister_login = findViewById(R.id.tvRegister_login);
        tvForgot_login = findViewById(R.id.tvForgot_login);
        ivTogglePassword_login = findViewById(R.id.ivTogglePassword_login);

        ivTogglePassword_login.setOnClickListener(v -> {
            if (etPassword_login.getTransformationMethod() instanceof PasswordTransformationMethod) {
                etPassword_login.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                etPassword_login.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            etPassword_login.setSelection(etPassword_login.getText().length());
        });

        btnLogin_login.setOnClickListener(v -> {
            String username = etUsername_login.getText().toString().trim();
            String password = etPassword_login.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên tài khoản và mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = db.checkUser(username, password);
            if (ok) {
                String role = db.getUserRole(username);
                if (role == null) role = "Khách hàng";
                // Lưu trạng thái quyền và username vào SharedPreferences
                long userId = db.getUserIdByUsername(username);
                android.content.SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                boolean isAdmin = role.equalsIgnoreCase("Quản lý") || role.equalsIgnoreCase("Nhân viên");
                prefs.edit()
                        .putBoolean("is_admin", isAdmin)
                        .putString("username", username)
                        .putLong("user_id", userId)
                        .apply();
                if (isAdmin) {
                    Toast.makeText(this, "Đăng nhập thành công (Admin/Nhân viên)", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                } else {
                    Toast.makeText(this, "Đăng nhập thành công (Khách hàng)", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, CustomerHomeActivity.class));
                }
                finish();
            } else {
                Toast.makeText(this, "Tên tài khoản hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show();
            }
        });

        tvRegister_login.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity1.class))
        );

        tvForgot_login.setOnClickListener(v ->
                Toast.makeText(this, "Chức năng Quên mật khẩu chưa được triển khai", Toast.LENGTH_SHORT).show()
        );
    }
}