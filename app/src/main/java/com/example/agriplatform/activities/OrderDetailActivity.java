package com.example.agriplatform.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.agriplatform.R;
import com.example.agriplatform.models.Order;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.models.User;
import com.example.agriplatform.utils.DatabaseHelper;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView tvOrderNumber, tvOrderDate, tvProductName, tvProductPrice, tvQuantity, tvTotal;
    private TextView tvStatus, tvDeliveryAddress, tvContactPhone;
    private DatabaseHelper db;
    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);
        
        // 启用返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("订单详情");
        }

        // 初始化视图
        tvOrderNumber = findViewById(R.id.tv_order_number);
        tvOrderDate = findViewById(R.id.tv_order_date);
        tvProductName = findViewById(R.id.tv_product_name);
        tvProductPrice = findViewById(R.id.tv_product_price);
        tvQuantity = findViewById(R.id.tv_quantity);
        tvTotal = findViewById(R.id.tv_total);
        tvStatus = findViewById(R.id.tv_status);
        tvDeliveryAddress = findViewById(R.id.tv_delivery_address);
        tvContactPhone = findViewById(R.id.tv_contact_phone);

        db = new DatabaseHelper(this);

        // 获取订单ID
        orderId = getIntent().getIntExtra("ORDER_ID", -1);
        if (orderId == -1) {
            Toast.makeText(this, "无效的订单ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 加载订单详情
        loadOrderDetails();
    }

    private void loadOrderDetails() {
        Order order = db.getOrderById(orderId);
        if (order == null) {
            Toast.makeText(this, "订单信息加载失败", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 显示订单基本信息
        tvOrderNumber.setText(String.format("订单号: %d", orderId));
        tvOrderDate.setText(String.format("下单时间: %s", order.getOrderDate()));

        // 获取产品信息
        Product product = db.getProductById(order.getProductId());
        if (product != null) {
            tvProductName.setText(product.getName());
            tvProductPrice.setText(String.format("¥%.2f/%s", product.getPrice(), product.getUnit()));
            tvQuantity.setText(String.format("x%d", order.getQuantity()));
            tvTotal.setText(String.format("¥%.2f", order.getTotal()));
        }

        // 显示订单状态
        String statusText = "";
        switch (order.getStatus()) {
            case "pending":
                statusText = "待确认";
                break;
            case "confirmed":
                statusText = "已确认";
                break;
            case "delivered":
                statusText = "已送达";
                break;
            case "cancelled":
                statusText = "已取消";
                break;
            default:
                statusText = "未知状态";
        }
        tvStatus.setText(statusText);

        // 显示配送信息
        tvDeliveryAddress.setText(order.getDeliveryAddress());
        tvContactPhone.setText(order.getContactPhone());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
