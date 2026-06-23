package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.adapters.TableAdapter;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.TableModel;

import java.util.List;

/**
 * TableManagerActivity - cập nhật để mở MenuList & Payment bằng startActivityForResult
 * và xử lý result để refresh table UI.
 */
public class TableManagerActivity extends AppCompatActivity {

    private static final String TAG = "TableManagerActivity";
    private static final int REQ_MENU_LIST = 5001;
    private static final int REQ_PAYMENT = 7001;

    private RecyclerView recyclerTables;
    private TableAdapter adapter;
    private DatabaseHelper db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_table_manager);

        recyclerTables = findViewById(R.id.recycler_tables);
        db = DatabaseHelper.getInstance(this);

        recyclerTables.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new TableAdapter(this, db.getAllTables(), new TableAdapter.OnTableClickListener() {
            @Override
            public void onTableClick(TableModel table, int position) {
                // toggle handled by adapter + persist
                String newStatus = "occupied".equalsIgnoreCase(table.getStatus()) ? "free" : "occupied";
                new Thread(() -> {
                    db.updateTableStatus(table.getId(), newStatus);
                    runOnUiThread(() -> adapter.updateTable(position, db.getAllTables().get(position)));
                }).start();
            }

            @Override
            public void onTableLongClick(TableModel table, int position) {
                // existing behavior...
            }

            @Override
            public void onManageMenuClick(TableModel table, int position) {
                // open MenuListActivity for this table and expect result
                Intent i = new Intent(TableManagerActivity.this, MenuListActivity.class);
                i.putExtra("table_id", table.getId());
                i.putExtra("table_name", table.getName());
                startActivityForResult(i, REQ_MENU_LIST);
            }

            @Override
            public void onPaymentClick(TableModel table, int position) {
                // Defensive: Only allow valid table IDs
                if (table.getId() <= 0) {
                    Toast.makeText(TableManagerActivity.this, "Không thể thanh toán: Bàn không hợp lệ!", Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Invalid tableId for payment: " + table.getId());
                    return;
                }
                Toast.makeText(TableManagerActivity.this, "Payment for tableId: " + table.getId(), Toast.LENGTH_LONG).show();
                Log.i(TAG, "Payment for tableId: " + table.getId());
                Intent p = new Intent(TableManagerActivity.this, PaymentActivity.class);
                p.putExtra(PaymentActivity.EXTRA_TABLE_ID, (long) table.getId());
                startActivityForResult(p, REQ_PAYMENT);
            }

            @Override
            public void onExitClick(TableModel table, int position) {
                // existing exit behavior...
            }
        });
        recyclerTables.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // refresh on resume to ensure UI up-to-date
        adapter.setTables(db.getAllTables());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // If MenuList (or MenuItems) returned a change -> reload tables
        if (requestCode == REQ_MENU_LIST && resultCode == RESULT_OK) {
            Log.i(TAG, "MenuList returned RESULT_OK, refreshing tables");
            adapter.setTables(db.getAllTables());
            return;
        }

        // Payment finished -> refresh tables (paid -> free)
        if (requestCode == REQ_PAYMENT && resultCode == RESULT_OK) {
            long tId = -1;
            if (data != null && data.hasExtra("table_id")) {
                Object o = data.getExtras().get("table_id");
                if (o instanceof Number) tId = ((Number) o).longValue();
                else {
                    try { tId = Long.parseLong(String.valueOf(o)); } catch (Exception ignored) { tId = -1; }
                }
            }
            Log.i(TAG, "Payment returned for table_id=" + tId);
            // simplest reliable approach: reload all tables
            adapter.setTables(db.getAllTables());
            return;
        }
    }
}