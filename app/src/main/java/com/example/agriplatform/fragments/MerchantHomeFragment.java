package com.example.agriplatform.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.agriplatform.R;
import com.example.agriplatform.MainActivity;
import com.example.agriplatform.activities.AddProductActivity;
import com.example.agriplatform.activities.MapActivity;
import com.example.agriplatform.models.User;
import com.example.agriplatform.utils.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MerchantHomeFragment extends Fragment {

    private TextView tvWelcome, tvMerchantInfo, tvStats;
    private Button btnAddProduct, btnUpdateLocation, btnViewOrders;
    private SearchView searchView;
    private DatabaseHelper db;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_merchant_home, container, false);

        // 初始化视图
        tvWelcome = view.findViewById(R.id.tv_welcome);
        tvMerchantInfo = view.findViewById(R.id.tv_merchant_info);
        tvStats = view.findViewById(R.id.tv_stats);
        btnAddProduct = view.findViewById(R.id.btn_add_product);
        btnUpdateLocation = view.findViewById(R.id.btn_update_location);
        btnViewOrders = view.findViewById(R.id.btn_view_orders);
        searchView = view.findViewById(R.id.search_view);

        db = new DatabaseHelper(requireContext());

        // 获取用户ID（声明为 final 以便在 lambda 中使用）
        final int userId;
        if (getArguments() != null) {
            userId = getArguments().getInt("USER_ID", -1);
        } else {
            userId = -1;
        }

        if (userId == -1) {
            return view;
        }

        currentUser = db.getUserById(userId);

        // 显示商户信息
        displayMerchantInfo();

        // 设置搜索功能
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // 跳转到商品列表页面并传递搜索关键词
                if (getActivity() != null && getActivity() instanceof MainActivity) {
                    MainActivity mainActivity = (MainActivity) getActivity();
                    MerchantProductsFragment productsFragment = new MerchantProductsFragment();
                    Bundle args = new Bundle();
                    args.putInt("USER_ID", userId);
                    args.putString("SEARCH_QUERY", query);
                    productsFragment.setArguments(args);
                    mainActivity.getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, productsFragment)
                            .commit();
                    // 切换到商品标签页
                    BottomNavigationView bottomNav = mainActivity.findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_products);
                    }
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // 可以在这里实现实时搜索提示
                return true;
            }
        });

        // 设置按钮点击事件
        btnAddProduct.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddProductActivity.class);
            intent.putExtra("MERCHANT_ID", userId);
            startActivity(intent);
        });

        btnUpdateLocation.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MapActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("IS_MERCHANT", true);
            startActivity(intent);
        });

        btnViewOrders.setOnClickListener(v -> {
            // 查看订单
            // 可以跳转到订单管理页面
        });

        return view;
    }

    private void displayMerchantInfo() {
        if (currentUser != null) {
            tvWelcome.setText("欢迎回来，" + currentUser.getName() + "！");

            StringBuilder infoBuilder = new StringBuilder();
            infoBuilder.append("商家: ").append(currentUser.getName()).append("\n");
            if (currentUser.getAddress() != null) {
                infoBuilder.append("地址: ").append(currentUser.getAddress()).append("\n");
            }
            if (currentUser.getPhone() != null) {
                infoBuilder.append("电话: ").append(currentUser.getPhone());
            }
            tvMerchantInfo.setText(infoBuilder.toString());

            // 统计信息（模拟数据）
            tvStats.setText("商品数量: 15\n今日订单: 8\n销售额: ¥2,345");
        }
    }
}
