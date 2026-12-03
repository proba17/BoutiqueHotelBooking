package com.example.boutiquehotelbooking.ui.admin;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.utils.AdminAccess;

public class AdminOrdersActivity extends AppCompatActivity {
    private AdminOrdersViewModel viewModel;
    private AdminOrderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AdminAccess.requireAdmin(this)) {
            return;
        }
        setContentView(R.layout.activity_admin_orders);

        viewModel = new ViewModelProvider(this).get(AdminOrdersViewModel.class);

        RecyclerView rvOrders = findViewById(R.id.rv_orders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));

        String[] statuses = getResources().getStringArray(R.array.order_statuses);
        adapter = new AdminOrderAdapter((orderId, newStatus) -> {
            viewModel.updateOrderStatus(orderId, newStatus);
        }, statuses);

        rvOrders.setAdapter(adapter);

        viewModel.getAllOrders().observe(this, orders -> {
            adapter.setOrders(orders);
        });
    }
}