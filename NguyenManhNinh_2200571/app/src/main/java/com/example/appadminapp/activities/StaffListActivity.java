package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.adapters.UserAdapter;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.User;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * StaffListActivity: hiển thị danh sách nhân viên.
 */
public class StaffListActivity extends AppCompatActivity {

    private static final int REQ_ADD_STAFF = 1001;
    private static final int REQ_EDIT_STAFF = 1002;

    private RecyclerView rv;
    private LinearLayout emptyContainer;
    private ImageView btnAdd;
    private FloatingActionButton fabAdd;
    private SwipeRefreshLayout swipe;
    private UserAdapter adapter;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_list);

        rv = findViewById(R.id.rv_staff);
        emptyContainer = findViewById(R.id.empty_container_staff);
        btnAdd = findViewById(R.id.btn_add_staff);
        fabAdd = findViewById(R.id.fab_add_staff);
        swipe = findViewById(R.id.swipe_refresh_staff);

        db = DatabaseHelper.getInstance(this);

        adapter = new UserAdapter(this);
        adapter.setOnUserClickListener(new UserAdapter.OnUserClickListener() {
            @Override
            public void onUserClick(User user, int position) {
                Intent intent = new Intent(StaffListActivity.this, AddStaffActivity.class);
                intent.putExtra("edit_user", user);
                startActivityForResult(intent, REQ_EDIT_STAFF);
            }

            @Override
            public void onEdit(User user, int position) {
                Intent intent = new Intent(StaffListActivity.this, AddStaffActivity.class);
                intent.putExtra("edit_user", user);
                startActivityForResult(intent, REQ_EDIT_STAFF);
            }

            @Override
            public void onDelete(User user, int position) {
                showDeleteConfirm(user, position);
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> openAdd());
        fabAdd.setOnClickListener(v -> openAdd());

        swipe.setOnRefreshListener(() -> {
            loadUsers();
            swipe.setRefreshing(false);
        });

        loadUsers();
    }

    private void openAdd() {
        startActivityForResult(new Intent(StaffListActivity.this, AddStaffActivity.class), REQ_ADD_STAFF);
    }

    private void loadUsers() {
        new Thread(() -> {
            final List<User> users = db.getAllUsers();
            runOnUiThread(() -> {
                if (users == null || users.isEmpty()) {
                    emptyContainer.setVisibility(View.VISIBLE);
                    rv.setVisibility(View.GONE);
                } else {
                    emptyContainer.setVisibility(View.GONE);
                    rv.setVisibility(View.VISIBLE);
                    adapter.setUsers(users);
                }
            });
        }).start();
    }

    private void showDeleteConfirm(User user, int position) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Xóa nhân viên")
                .setMessage("Bạn có chắc muốn xóa " + (user.getFullName() != null ? user.getFullName() : user.getUsername()) + " ?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    new Thread(() -> {
                        int rows = db.deleteUserById((int) user.getId());
                        runOnUiThread(() -> {
                            if (rows > 0) {
                                adapter.removeAt(position);
                                Toast.makeText(StaffListActivity.this, "Đã xóa", Toast.LENGTH_SHORT).show();
                                if (adapter.getItemCount() == 0) {
                                    emptyContainer.setVisibility(View.VISIBLE);
                                    rv.setVisibility(View.GONE);
                                }
                            } else {
                                Toast.makeText(StaffListActivity.this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }).start();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if ((requestCode == REQ_ADD_STAFF || requestCode == REQ_EDIT_STAFF) && resultCode == RESULT_OK) {
            loadUsers();
        }
    }
}