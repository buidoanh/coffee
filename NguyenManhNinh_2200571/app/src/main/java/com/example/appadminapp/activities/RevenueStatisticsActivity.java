package com.example.appadminapp.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appadminapp.R;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.Order;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class RevenueStatisticsActivity extends AppCompatActivity {
    private TextView tvFromDate, tvToDate, tvTotalRevenue;
    private Button btnFilter;
    private RecyclerView rvOrders;
    private DatabaseHelper db;
    private Calendar fromCalendar, toCalendar;
    private RevenueOrderAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_revenue_statistics);
        db = DatabaseHelper.getInstance(this);
        tvFromDate = findViewById(R.id.tvFromDate);
        tvToDate = findViewById(R.id.tvToDate);
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        btnFilter = findViewById(R.id.btnFilter);
        rvOrders = findViewById(R.id.rvOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RevenueOrderAdapter();
        rvOrders.setAdapter(adapter);
        fromCalendar = Calendar.getInstance();
        toCalendar = Calendar.getInstance();
        setDefaultDates();
        tvFromDate.setOnClickListener(v -> pickDate(fromCalendar, tvFromDate));
        tvToDate.setOnClickListener(v -> pickDate(toCalendar, tvToDate));
        btnFilter.setOnClickListener(v -> loadRevenue());
        loadRevenue();
    }

    private void setDefaultDates() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        tvFromDate.setText(sdf.format(fromCalendar.getTime()));
        tvToDate.setText(sdf.format(toCalendar.getTime()));
    }

    private void pickDate(Calendar calendar, TextView target) {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            target.setText(sdf.format(calendar.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadRevenue() {
        String from = tvFromDate.getText().toString() + " 00:00:00";
        String to = tvToDate.getText().toString() + " 23:59:59";
        List<Order> orders = db.getPaidOrdersByDateRange(from, to);
        int total = db.getTotalRevenueByDateRange(from, to);
        tvTotalRevenue.setText("Tổng doanh thu: " + total + " VNĐ");
        adapter.setOrders(orders);
        if (orders.isEmpty()) {
            Toast.makeText(this, "Không có hóa đơn nào trong khoảng thời gian này", Toast.LENGTH_SHORT).show();
        }
    }
}
