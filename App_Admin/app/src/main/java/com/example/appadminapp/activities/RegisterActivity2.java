package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.appadminapp.R;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.User;

import java.util.Locale;

public class RegisterActivity2 extends AppCompatActivity {

    RadioGroup rgGender_reg2;
    DatePicker datePicker_reg2;
    Button btnComplete_reg2;

    String fullName, username, email, phone, password;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register2);

        db = DatabaseHelper.getInstance(this);

        rgGender_reg2 = findViewById(R.id.rgGender_reg2);
        datePicker_reg2 = findViewById(R.id.datePicker_reg2);
        btnComplete_reg2 = findViewById(R.id.btnComplete_reg2);

        Intent intent = getIntent();
        fullName = intent.getStringExtra("fullName");
        username = intent.getStringExtra("username");
        email = intent.getStringExtra("email");
        phone = intent.getStringExtra("phone");
        password = intent.getStringExtra("password");

        btnComplete_reg2.setOnClickListener(v -> {
            int checkedId = rgGender_reg2.getCheckedRadioButtonId();
            if (checkedId == -1) {
                Toast.makeText(this, "Vui lòng chọn giới tính", Toast.LENGTH_SHORT).show();
                return;
            }

            int day = datePicker_reg2.getDayOfMonth();
            int month = datePicker_reg2.getMonth() + 1;
            int year = datePicker_reg2.getYear();
            String dob = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month, year);

            String gender = checkedId == R.id.rbMale_reg2 ? "Nam" : checkedId == R.id.rbFemale_reg2 ? "Nữ" : "Khác";

            // check username exists
            if (db.isUsernameExists(username)) {
                Toast.makeText(this, "Tên tài khoản đã tồn tại, vui lòng chọn tên khác", Toast.LENGTH_SHORT).show();
                return;
            }

            User u = new User(fullName, username, email, phone, password, gender, dob, "Khách hàng");
            long id = db.addUser(u);
            if (id > 0) {
                Toast.makeText(this, "Tạo tài khoản thành công", Toast.LENGTH_SHORT).show();
                Intent i = new Intent(RegisterActivity2.this, LoginActivity.class);
                i.putExtra("registered_username", username);
                startActivity(i);
                finishAffinity();
            } else {
                Toast.makeText(this, "Lỗi khi tạo tài khoản (có thể trùng username)", Toast.LENGTH_SHORT).show();
            }
        });
    }
}