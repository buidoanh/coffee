package com.example.appadminapp.activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.appadminapp.R;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.MenuDish;

import java.io.Serializable;

/**
 * AddMenuItemActivity: form thêm hoặc chỉnh sửa món (ảnh từ ACTION_OPEN_DOCUMENT).
 * Nhận extras:
 * - EXTRA_CATEGORY_ID (long) - category id (key = "extra_category_id")
 * - EXTRA_CATEGORY_TITLE (String) - category title (key = "extra_category_title")
 * - EXTRA_MENU_DISH (MenuDish, Serializable) - khi chỉnh sửa
 */
public class AddMenuItemActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_CATEGORY_TITLE = "extra_category_title";
    public static final String EXTRA_MENU_DISH = "extra_menu_dish";

    private static final int REQ_PICK_IMAGE = 4001;

    private ImageView ivPreview;
    private ImageView btnPick;
    private EditText etName;
    private EditText etPrice;
    private Switch switchAvailable;
    private Button btnSave;

    private Uri selectedImageUri;
    private long categoryId;
    private String categoryTitle;

    private DatabaseHelper db;

    // edit mode
    private boolean isEditMode = false;
    private MenuDish editingDish;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_menu_item);

        ivPreview = findViewById(R.id.iv_menu_image_preview);
        btnPick = findViewById(R.id.btn_pick_menu_image);
        etName = findViewById(R.id.et_menu_name);
        etPrice = findViewById(R.id.et_menu_price);
        switchAvailable = findViewById(R.id.switch_available);
        btnSave = findViewById(R.id.btn_save_menu_item);

        db = DatabaseHelper.getInstance(this);

        // read extras
        categoryId = getIntent().getLongExtra(EXTRA_CATEGORY_ID, -1);
        categoryTitle = getIntent().getStringExtra(EXTRA_CATEGORY_TITLE);
        if (categoryTitle == null) categoryTitle = getString(R.string.add_menu_item_title);

        // check if editing
        Serializable ser = getIntent().getSerializableExtra(EXTRA_MENU_DISH);
        if (ser instanceof MenuDish) {
            editingDish = (MenuDish) ser;
            isEditMode = true;
            populateForEdit(editingDish);
        }

        // pick image
        btnPick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            // Request persistable permission and read permission so we can persist access
            i.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(i, REQ_PICK_IMAGE);
        });

        // default
        switchAvailable.setChecked(true);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, getString(R.string.toast_enter_name), Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(priceStr)) {
                Toast.makeText(this, getString(R.string.toast_enter_price), Toast.LENGTH_SHORT).show();
                return;
            }
            long price;
            try {
                String digits = priceStr.replaceAll("[^0-9]", "");
                price = Long.parseLong(digits);
            } catch (Exception e) {
                Toast.makeText(this, getString(R.string.toast_invalid_price), Toast.LENGTH_SHORT).show();
                return;
            }

            String imageUriStr = selectedImageUri != null ? selectedImageUri.toString()
                    : (isEditMode && editingDish != null ? editingDish.getImageUri() : null);
            boolean available = switchAvailable.isChecked();

            if (isEditMode && editingDish != null) {
                // update existing dish
                editingDish.setTitle(name);
                editingDish.setPrice(price);
                editingDish.setImageUri(imageUriStr);
                editingDish.setAvailable(available);
                // ensure category id is kept or updated if provided
                if (categoryId >= 0) editingDish.setCategoryId(categoryId);

                int rows = db.updateMenuDish(editingDish);
                if (rows > 0) {
                    Toast.makeText(this, getString(R.string.toast_update_success), Toast.LENGTH_SHORT).show();
                    setResult(Activity.RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, getString(R.string.toast_update_failed), Toast.LENGTH_SHORT).show();
                }
            } else {
                // new dish
                MenuDish dish = new MenuDish(name, price, imageUriStr, categoryId, available);
                long id = db.addMenuDish(dish);
                if (id > 0) {
                    Toast.makeText(this, getString(R.string.toast_add_menu_success), Toast.LENGTH_SHORT).show();
                    setResult(Activity.RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, getString(R.string.toast_add_menu_failed), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void populateForEdit(MenuDish d) {
        if (d == null) return;
        etName.setText(d.getTitle());
        etPrice.setText(String.valueOf(d.getPrice()));
        switchAvailable.setChecked(d.isAvailable());
        // keep categoryId so update won't lose it
        categoryId = d.getCategoryId();
        categoryTitle = getIntent().getStringExtra(EXTRA_CATEGORY_TITLE);
        selectedImageUri = (d.getImageUri() != null && !d.getImageUri().isEmpty()) ? Uri.parse(d.getImageUri()) : null;
        try {
            if (selectedImageUri != null) ivPreview.setImageURI(selectedImageUri);
            else ivPreview.setImageResource(R.drawable.banner_placeholder);
        } catch (Exception ignored) {
            ivPreview.setImageResource(R.drawable.banner_placeholder);
        }
    }

    @SuppressLint("WrongConstant") // suppress lint complaining about the flags passed to takePersistableUriPermission
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                selectedImageUri = uri;
                // persist permission to access this uri (if provided by the picker)
                try {
                    final int takeFlags = data.getFlags()
                            & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                    getContentResolver().takePersistableUriPermission(uri, takeFlags);
                } catch (Exception ignored) { }
                try {
                    ivPreview.setImageURI(uri);
                } catch (Exception e) {
                    ivPreview.setImageResource(R.drawable.banner_placeholder);
                }
            }
        }
    }
}