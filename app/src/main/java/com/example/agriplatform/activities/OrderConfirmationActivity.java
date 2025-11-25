package com.example.agriplatform.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.agriplatform.R;
import com.example.agriplatform.models.Order;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.models.User;
import com.example.agriplatform.utils.DatabaseHelper;

public class OrderConfirmationActivity extends AppCompatActivity {

    private TextView tvProductName, tvProductPrice, tvQuantity, tvTotal, tvDeliveryAddress, tvContactPhone;
    private Button btnConfirmOrder, btnCancel;
    private DatabaseHelper db;
    private Product product;
    private User user;
    private int productId;
    private int userId;
    private int quantity; // 从上个页面接收的数量

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        // 启用返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("确认订单");
        }

        // 初始化视图
        tvProductName = findViewById(R.id.tv_product_name);
        tvProductPrice = findViewById(R.id.tv_product_price);
        tvQuantity = findViewById(R.id.tv_quantity);
        tvTotal = findViewById(R.id.tv_total);
        tvDeliveryAddress = findViewById(R.id.tv_delivery_address);
        tvContactPhone = findViewById(R.id.tv_contact_phone);
        btnConfirmOrder = findViewById(R.id.btn_confirm_order);
        btnCancel = findViewById(R.id.btn_cancel);

        db = new DatabaseHelper(this);

        // 获取参数：产品ID、用户ID、购买数量
        productId = getIntent().getIntExtra("PRODUCT_ID", -1);
        userId = getIntent().getIntExtra("USER_ID", -1);
        quantity = getIntent().getIntExtra("QUANTITY", 1); // 默认1个

        if (productId == -1 || userId == -1 || quantity < 1) {
            Toast.makeText(this, "订单信息不完整", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 加载产品和用户信息
        loadProductAndUserInfo();

        // 设置按钮点击事件
        btnConfirmOrder.setOnClickListener(v -> confirmOrder());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadProductAndUserInfo() {
        product = db.getProductById(productId);
        user = db.getUserById(userId);

        if (product == null || user == null) {
            Toast.makeText(this, "商品或用户信息加载失败", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 检查库存
        if (product.getStock() < quantity) {
            Toast.makeText(this, "库存不足", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 显示产品信息
        tvProductName.setText(product.getName());
        tvProductPrice.setText(String.format("¥%.2f/%s", product.getPrice(), product.getUnit()));
        tvQuantity.setText(String.valueOf(quantity));

        // 计算总价
        double totalPrice = product.getPrice() * quantity;
        tvTotal.setText(String.format("¥%.2f", totalPrice));

        // 显示用户地址和电话（为空时提示完善信息）
        String address = user.getAddress() != null ? user.getAddress() : "请完善收货地址";
        String phone = user.getPhone() != null ? user.getPhone() : "请完善联系电话";
        tvDeliveryAddress.setText(address);
        tvContactPhone.setText(phone);
    }

    private void confirmOrder() {
        // 检查地址和电话是否完善
        if (user.getAddress() == null || user.getPhone() == null) {
            Toast.makeText(this, "请先完善收货地址和联系电话", Toast.LENGTH_SHORT).show();
            return;
        }

        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setTotal(product.getPrice() * quantity);
        order.setDeliveryAddress(user.getAddress());
        order.setContactPhone(user.getPhone());

        // 保存订单并扣减库存
        long orderId = db.addOrder(order);
        if (orderId != -1) {
            // 扣减库存
            product.setStock(product.getStock() - quantity);
            db.updateProduct(product);

            Toast.makeText(this, "订单提交成功", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(OrderConfirmationActivity.this, OrderDetailActivity.class);
            intent.putExtra("ORDER_ID", (int)orderId);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "订单提交失败", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}