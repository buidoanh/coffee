package com.example.appadminapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.activities.MenuItemsActivity;
import com.example.appadminapp.activities.PaymentActivity;
import com.example.appadminapp.models.TableModel;

import java.util.ArrayList;
import java.util.List;

/**
 * TableAdapter: adapter cho RecyclerView hiển thị danh sách bàn theo dạng lưới.
 * Giữ logic nhưng bỏ flag FLAG_ACTIVITY_NEW_TASK khi adapter fallback tự start Activity.
 */
public class TableAdapter extends RecyclerView.Adapter<TableAdapter.TableViewHolder> {

    private final Context context;
    private final List<TableModel> tables;
    private OnTableClickListener listener;

    // item nào đang hiển thị menu (mặc định none)
    private int selectedPosition = RecyclerView.NO_POSITION;

    public interface OnTableClickListener {
        void onTableClick(TableModel table, int position);

        void onTableLongClick(TableModel table, int position);

        // overflow/menu click -> các action nhỏ
        default void onManageMenuClick(TableModel table, int position) {
        }

        default void onPaymentClick(TableModel table, int position) {
        }

        default void onExitClick(TableModel table, int position) {
        }
    }

    public TableAdapter(Context context) {
        this.context = context;
        this.tables = new ArrayList<>();
    }

    public TableAdapter(Context context, List<TableModel> initial, OnTableClickListener listener) {
        this.context = context;
        this.tables = initial != null ? new ArrayList<>(initial) : new ArrayList<>();
        this.listener = listener;
    }

    public void setOnTableClickListener(OnTableClickListener listener) {
        this.listener = listener;
    }

    @Override
    public TableViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_table, parent, false);
        return new TableViewHolder(v);
    }

    @Override
    public void onBindViewHolder(TableViewHolder holder, int position) {
        TableModel t = tables.get(position);

        holder.tvName.setText(t.getName() != null ? t.getName() : "B" + (position + 1));
        holder.ivChair.setImageResource(R.drawable.ic_table_chair);

        // Background color based on status
        String status = (t.getStatus() != null) ? t.getStatus().toLowerCase() : "free";
        int freeColor;
        try {
            freeColor = ContextCompat.getColor(context, R.color.pill_yellow);
        } catch (Exception ex) {
            freeColor = Color.parseColor("#FFD600"); // bright yellow fallback
        }
        int occupiedColor;
        try {
            occupiedColor = ContextCompat.getColor(context, R.color.pill_orange);
        } catch (Exception ex) {
            occupiedColor = Color.parseColor("#FFB300"); // orange fallback
        }

        if ("occupied".equals(status) || "busy".equals(status) || "taken".equals(status) || "used".equals(status)) {
            holder.card.setCardBackgroundColor(occupiedColor);
        } else {
            holder.card.setCardBackgroundColor(freeColor);
        }

        // Hiển thị/ẩn menu action theo selectedPosition
        holder.actionLayout.setVisibility(position == selectedPosition ? View.VISIBLE : View.GONE);

        // Click chính (toggle menu)
        holder.itemView.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;

            TableModel clickedTable = tables.get(adapterPos);

            // callback cho Activity nếu cần
            if (listener != null) listener.onTableClick(clickedTable, adapterPos);

            // toggle show/hide action menu
            int prevSelected = selectedPosition;
            if (selectedPosition == adapterPos) {
                selectedPosition = RecyclerView.NO_POSITION;
                notifyItemChanged(adapterPos);
            } else {
                selectedPosition = adapterPos;
                if (prevSelected != RecyclerView.NO_POSITION) notifyItemChanged(prevSelected);
                notifyItemChanged(selectedPosition);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return true;
            if (listener != null) listener.onTableLongClick(tables.get(adapterPos), adapterPos);
            return true;
        });

        // btnManageMenu: nếu có listener thì gọi, ngược lại mở MenuItemsActivity
        holder.btnManageMenu.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;
            TableModel clicked = tables.get(adapterPos);

            if (listener != null) {
                listener.onManageMenuClick(clicked, adapterPos);
            } else {
                // Chỉ cho phép admin mở MenuItemsActivity
                if (isAdminUser()) {
                    Intent i = new Intent(context, MenuItemsActivity.class);
                    i.putExtra("table_id", clicked.getId());
                    i.putExtra("table_name", clicked.getName());
                    context.startActivity(i);
                } else {
                    Toast.makeText(context, "Bạn không có quyền truy cập chức năng này!", Toast.LENGTH_SHORT).show();
                }
                if (selectedPosition == adapterPos) {
                    selectedPosition = RecyclerView.NO_POSITION;
                    notifyItemChanged(adapterPos);
                }
            }
        });

        // btnPayment: nếu có listener thì gọi, ngược lại mở PaymentActivity
        holder.btnPayment.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;
            TableModel clicked = tables.get(adapterPos);

            // Check for valid table ID before launching PaymentActivity
            if (clicked.getId() <= 0) {
                Toast.makeText(context, "Bàn không hợp lệ. Không thể thanh toán.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (listener != null) {
                listener.onPaymentClick(clicked, adapterPos);
            } else {
                Intent i = new Intent(context, PaymentActivity.class);
                i.putExtra("table_id", clicked.getId());
                i.putExtra("table_name", clicked.getName());
                // Removed FLAG_ACTIVITY_NEW_TASK
                context.startActivity(i);
                // collapse action menu for this item
                if (selectedPosition == adapterPos) {
                    selectedPosition = RecyclerView.NO_POSITION;
                    notifyItemChanged(adapterPos);
                }
            }
        });

        // btnExit: ẩn menu, gọi callback nếu có
        holder.btnExit.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;
            int prev = selectedPosition;
            selectedPosition = RecyclerView.NO_POSITION;
            if (prev != RecyclerView.NO_POSITION) notifyItemChanged(prev);
            if (listener != null) listener.onExitClick(tables.get(adapterPos), adapterPos);
        });
    }

    @Override
    public int getItemCount() {
        return tables.size();
    }

    // Helper methods for external control
    public void setTables(List<TableModel> newTables) {
        tables.clear();
        if (newTables != null) tables.addAll(newTables);
        // reset selection to avoid invalid positions after dataset change
        selectedPosition = RecyclerView.NO_POSITION;
        notifyDataSetChanged();
    }

    public void addTable(TableModel t) {
        if (t == null) return;
        tables.add(t);
        notifyItemInserted(tables.size() - 1);
    }

    public void addTableAt(int pos, TableModel t) {
        if (t == null) return;
        int p = Math.max(0, Math.min(pos, tables.size()));
        tables.add(p, t);
        notifyItemInserted(p);
    }

    public void removeTableAt(int pos) {
        if (pos < 0 || pos >= tables.size()) return;
        tables.remove(pos);
        notifyItemRemoved(pos);
        // adjust selectedPosition if necessary
        if (selectedPosition == pos) selectedPosition = RecyclerView.NO_POSITION;
        else if (selectedPosition > pos) selectedPosition--;
    }

    public void updateTable(int pos, TableModel t) {
        if (pos < 0 || pos >= tables.size() || t == null) return;
        tables.set(pos, t);
        notifyItemChanged(pos);
    }

    public TableModel getTableAt(int pos) {
        if (pos < 0 || pos >= tables.size()) return null;
        return tables.get(pos);
    }

    public List<TableModel> getAllTables() {
        return new ArrayList<>(tables);
    }

    // Thêm biến kiểm tra quyền admin
    private boolean isAdminUser() {
        // TODO: Thay thế bằng logic kiểm tra quyền thực tế của bạn
        // Ví dụ: return getCurrentUser().isAdmin();
        return true;
    }

    static class TableViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        ImageView ivChair;
        CardView card;
        LinearLayout actionLayout;
        ImageButton btnManageMenu;
        ImageButton btnPayment;
        ImageButton btnExit;

        TableViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvTableName);
            ivChair = itemView.findViewById(R.id.ivChair);
            card = itemView.findViewById(R.id.cardTable);

            actionLayout = itemView.findViewById(R.id.llTableActions);
            btnManageMenu = itemView.findViewById(R.id.btnManageMenu);
            btnPayment = itemView.findViewById(R.id.btnPayment);
            btnExit = itemView.findViewById(R.id.btnExit);
        }
    }
}