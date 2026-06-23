package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.appadminapp.R;

public class RegisterActivity1 extends AppCompatActivity {

    EditText etFullName_reg1, etUsername_reg1, etEmail_reg1, etPhone_reg1, etPassword_reg1;
    ImageView ivTogglePassword_reg1;
    Button btnNext_reg1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register1);

        etFullName_reg1 = findViewById(R.id.etFullName_reg1);
        etUsername_reg1 = findViewById(R.id.etUsername_reg1);
        etEmail_reg1 = findViewById(R.id.etEmail_reg1);
        etPhone_reg1 = findViewById(R.id.etPhone_reg1);
        etPassword_reg1 = findViewById(R.id.etPassword_reg1);
        ivTogglePassword_reg1 = findViewById(R.id.ivTogglePassword_reg1);
        btnNext_reg1 = findViewById(R.id.btnNext_reg1);

        ivTogglePassword_reg1.setOnClickListener(v -> {
            if (etPassword_reg1.getTransformationMethod() instanceof PasswordTransformationMethod) {
                etPassword_reg1.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                etPassword_reg1.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            etPassword_reg1.setSelection(etPassword_reg1.getText().length());
        });

        btnNext_reg1.setOnClickListener(v -> {
            String full = etFullName_reg1.getText().toString().trim();
            String user = etUsername_reg1.getText().toString().trim();
            String email = etEmail_reg1.getText().toString().trim();
            String phone = etPhone_reg1.getText().toString().trim();
            String pass = etPassword_reg1.getText().toString();

            if (full.isEmpty() || user.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent i = new Intent(RegisterActivity1.this, RegisterActivity2.class);
            i.putExtra("fullName", full);
            i.putExtra("username", user);
            i.putExtra("email", email);
            i.putExtra("phone", phone);
            i.putExtra("password", pass);
            startActivity(i);
        });
    }
}