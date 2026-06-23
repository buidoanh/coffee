package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.appadminapp.R;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.User;

/**
 * AddStaffActivity: dùng cho cả Thêm và Sửa.
 */
public class AddStaffActivity extends AppCompatActivity {

    private RadioGroup rgRole, rgGender;
    private EditText etFullname, etUsername, etEmail, etPhone, etPassword;
    private Button btnSave;
    private ImageView btnBack;
    private DatabaseHelper db;
    private User editUser;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_staff);

        rgRole = findViewById(R.id.rg_role);
        rgGender = findViewById(R.id.rg_gender);
        etFullname = findViewById(R.id.et_fullname);
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        btnSave = findViewById(R.id.btn_save_staff);
        btnBack = findViewById(R.id.btn_back_add_staff);

        db = DatabaseHelper.getInstance(this);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("edit_user")) {
            editUser = (User) intent.getSerializableExtra("edit_user");
            if (editUser != null) {
                isEditMode = true;
                populateForEdit(editUser);
            }
        }

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveStaff());
    }

    private void populateForEdit(User u) {
        findViewById(R.id.title_add_staff).setVisibility(android.view.View.VISIBLE);
        ((EditText) findViewById(R.id.et_fullname)).setText(u.getFullName());
        ((EditText) findViewById(R.id.et_username)).setText(u.getUsername());
        ((EditText) findViewById(R.id.et_email)).setText(u.getEmail());
        ((EditText) findViewById(R.id.et_phone)).setText(u.getPhone());
        ((EditText) findViewById(R.id.et_password)).setText(u.getPassword());
        if ("Quản lý".equalsIgnoreCase(u.getRole())) {
            ((RadioButton) findViewById(R.id.rb_manager)).setChecked(true);
        } else {
            ((RadioButton) findViewById(R.id.rb_staff)).setChecked(true);
        }
        if ("Nam".equalsIgnoreCase(u.getGender())) {
            ((RadioButton) findViewById(R.id.rb_male)).setChecked(true);
        } else if ("Nữ".equalsIgnoreCase(u.getGender())) {
            ((RadioButton) findViewById(R.id.rb_female)).setChecked(true);
        } else {
            ((RadioButton) findViewById(R.id.rb_other)).setChecked(true);
        }
        ((android.widget.TextView) findViewById(R.id.title_add_staff)).setText("Sửa nhân viên");
        etUsername.setEnabled(false);
    }

    private void saveStaff() {
        String fullname = etFullname.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        String role = (rgRole.getCheckedRadioButtonId() == R.id.rb_manager) ? "Quản lý" : "Nhân viên";
        RadioButton rbGender = findViewById(rgGender.getCheckedRadioButtonId());
        String gender = rbGender != null ? rbGender.getText().toString() : "";

        if (TextUtils.isEmpty(fullname)) { etFullname.setError("Nhập họ và tên"); return; }
        if (TextUtils.isEmpty(username)) { etUsername.setError("Nhập tên tài khoản"); return; }
        if (!isEditMode && TextUtils.isEmpty(password)) { etPassword.setError("Nhập mật khẩu"); return; }

        if (!isEditMode) {
            new Thread(() -> {
                boolean exists = db.isUsernameExists(username);
                runOnUiThread(() -> {
                    if (exists) {
                        etUsername.setError("Tên tài khoản đã tồn tại");
                    } else {
                        insertUser(fullname, username, email, phone, password, gender, role);
                    }
                });
            }).start();
        } else {
            editUser.setFullName(fullname);
            editUser.setEmail(email);
            editUser.setPhone(phone);
            if (!TextUtils.isEmpty(password)) {
                editUser.setPassword(password);
            }
            editUser.setGender(gender);
            editUser.setRole(role);

            new Thread(() -> {
                int rows = db.updateUser(editUser);
                runOnUiThread(() -> {
                    if (rows > 0) {
                        Toast.makeText(AddStaffActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK, new Intent());
                        finish();
                    } else {
                        Toast.makeText(AddStaffActivity.this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        }
    }

    private void insertUser(String fullname, String username, String email, String phone, String password, String gender, String role) {
        new Thread(() -> {
            User u = new User();
            u.setFullName(fullname);
            u.setUsername(username);
            u.setEmail(email);
            u.setPhone(phone);
            u.setPassword(password);
            u.setGender(gender);
            u.setRole(role);

            long id = db.addUser(u);
            runOnUiThread(() -> {
                if (id != -1) {
                    Toast.makeText(AddStaffActivity.this, "Thêm thành công", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK, new Intent());
                    finish();
                } else {
                    Toast.makeText(AddStaffActivity.this, "Thêm thất bại", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}