package com.example.appadminapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appadminapp.R;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.MenuCategory;

/**
 * AddCategoryActivity: chọn ảnh (Files / Google) và nhập tên, lưu vào SQLite.
 */
public class AddCategoryActivity extends AppCompatActivity {

    private static final int REQ_PICK_IMAGE = 3001;

    private EditText etName;
    private ImageView ivPreview, btnPick, btnBack;
    private Button btnSave;
    private DatabaseHelper db;
    private String pickedUriStr = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        etName = findViewById(R.id.et_category_name);
        ivPreview = findViewById(R.id.iv_category_preview);
        btnPick = findViewById(R.id.btn_pick_image);
        btnSave = findViewById(R.id.btn_save_category);
        btnBack = findViewById(R.id.btn_back_add_category);

        db = DatabaseHelper.getInstance(this);

        btnPick.setOnClickListener(v -> pickImage());
        ivPreview.setOnClickListener(v -> pickImage());

        findViewById(R.id.btn_back_add_category).setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveCategory());
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Chọn ảnh"), REQ_PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                // persist permission for URI so app can read later
                try {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception ignored) {}
                pickedUriStr = uri.toString();
                try {
                    ivPreview.setImageURI(uri);
                } catch (Exception ignored) { }
            }
        }
    }

    private void saveCategory() {
        String name = etName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) { etName.setError("Nhập tên loại"); return; }
        // image optional
        MenuCategory c = new MenuCategory(name, pickedUriStr);
        new Thread(() -> {
            long id = db.addCategory(c);
            runOnUiThread(() -> {
                if (id != -1) {
                    Toast.makeText(AddCategoryActivity.this, "Thêm loại thành công", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK, new Intent());
                    finish();
                } else {
                    Toast.makeText(AddCategoryActivity.this, "Thêm thất bại", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}