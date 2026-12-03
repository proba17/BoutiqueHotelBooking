package com.example.boutiquehotelbooking.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;

import java.util.Collections;
import java.util.Locale;

public class AdminStatsFragment extends Fragment {

    private AdminStatsViewModel viewModel;
    private PopularProductAdapter adapter;

    private TextView tvTotalOrders;
    private TextView tvTotalRevenue;
    private TextView tvTotalProducts;

    private RecyclerView rvPopularProducts;
    private LinearLayout emptyState;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_admin_stats,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this)
                .get(AdminStatsViewModel.class);

        tvTotalOrders = view.findViewById(R.id.tv_total_orders);
        tvTotalRevenue = view.findViewById(R.id.tv_total_revenue);
        tvTotalProducts = view.findViewById(R.id.tv_total_products);

        rvPopularProducts = view.findViewById(
                R.id.rv_popular_products
        );

        emptyState = view.findViewById(R.id.empty_state);

        rvPopularProducts.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        adapter = new PopularProductAdapter();
        rvPopularProducts.setAdapter(adapter);

        observeStatistics();
        configureAdminButtons(view);
    }

    private void observeStatistics() {
        viewModel.getTotalOrders().observe(
                getViewLifecycleOwner(),
                count -> {
                    if (count != null && tvTotalOrders != null) {
                        tvTotalOrders.setText(
                                String.valueOf(count)
                        );
                    }
                }
        );

        viewModel.getTotalRevenue().observe(
                getViewLifecycleOwner(),
                revenue -> {
                    if (revenue != null && tvTotalRevenue != null) {
                        tvTotalRevenue.setText(
                                String.format(
                                        Locale.getDefault(),
                                        "%.2f BYN",
                                        revenue
                                )
                        );
                    }
                }
        );

        viewModel.getTotalProducts().observe(
                getViewLifecycleOwner(),
                count -> {
                    if (count != null && tvTotalProducts != null) {
                        tvTotalProducts.setText(
                                String.valueOf(count)
                        );
                    }
                }
        );

        viewModel.getPopularProducts().observe(
                getViewLifecycleOwner(),
                products -> {
                    if (products == null || products.isEmpty()) {
                        adapter.setProducts(
                                Collections.emptyList()
                        );

                        emptyState.setVisibility(View.VISIBLE);
                        rvPopularProducts.setVisibility(View.GONE);
                    } else {
                        adapter.setProducts(products);

                        emptyState.setVisibility(View.GONE);
                        rvPopularProducts.setVisibility(View.VISIBLE);
                    }
                }
        );
    }

    private void configureAdminButtons(View view) {
        View btnManageUsers = view.findViewById(
                R.id.btn_manage_users
        );

        if (btnManageUsers != null) {
            btnManageUsers.setOnClickListener(v -> {
                Intent intent = new Intent(
                        requireContext(),
                        AdminUsersActivity.class
                );

                startActivity(intent);
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (viewModel != null) {
            viewModel.refresh();
        }
    }
}