package com.example.agriplatform.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agriplatform.R;
import com.example.agriplatform.adapters.OrderAdapter;
import com.example.agriplatform.models.Order;
import com.example.agriplatform.utils.DatabaseHelper;

import java.util.List;

public class UserOrdersActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_orders);
        
        // 启用返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("我的订单");
        }

        // 初始化视图
        RecyclerView rvOrders = findViewById(R.id.rv_orders);
        TextView tvNoOrders = findViewById(R.id.tv_no_orders);

        db = new DatabaseHelper(this);

        // 获取用户ID
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            finish();
            return;
        }

        // 加载订单
        loadOrders(rvOrders, tvNoOrders);
    }

    private void loadOrders(RecyclerView rvOrders, TextView tvNoOrders) {
        List<Order> orderList = db.getOrdersByUser(userId);

        if (orderList.isEmpty()) {
            tvNoOrders.setVisibility(View.VISIBLE);
            rvOrders.setVisibility(View.GONE);
        } else {
            tvNoOrders.setVisibility(View.GONE);
            rvOrders.setVisibility(View.VISIBLE);

            // 设置RecyclerView
            rvOrders.setLayoutManager(new LinearLayoutManager(this));
            OrderAdapter orderAdapter = new OrderAdapter(orderList);
            rvOrders.setAdapter(orderAdapter);

            // 设置订单点击事件
            orderAdapter.setOnItemClickListener(position -> {
                Order order = orderList.get(position);
                Intent intent = new Intent(UserOrdersActivity.this, OrderDetailActivity.class);
                intent.putExtra("ORDER_ID", order.getId());
                startActivity(intent);
            });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}