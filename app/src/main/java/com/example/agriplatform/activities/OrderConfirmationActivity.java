package com.example.agriplatform.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.agriplatform.R;
import com.example.agriplatform.models.Order;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.models.User;
import com.example.agriplatform.models.CartItem;
import com.example.agriplatform.utils.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class OrderConfirmationActivity extends AppCompatActivity {

    private TextView tvProductName, tvProductPrice, tvQuantity, tvTotal, tvDeliveryAddress, tvContactPhone;
    private Button btnConfirmOrder, btnCancel;
    private DatabaseHelper db;
    private Product product;
    private User user;
    private int productId;
    private int userId;
    private int quantity; // 从上个页面接收的数量
    private boolean fromCart = false;
    private List<CartItem> cartItems = null;
    private double totalPrice = 0.0;
    private int totalCount = 0;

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

        // 获取参数：可能是单品结算，也可能是购物车结算
        userId = getIntent().getIntExtra("USER_ID", -1);
        productId = getIntent().getIntExtra("PRODUCT_ID", -1);
        quantity = getIntent().getIntExtra("QUANTITY", 1); // 默认1个
        fromCart = getIntent().getBooleanExtra("FROM_CART", false);

        if (userId == -1) {
            Toast.makeText(this, "用户信息不完整", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (fromCart) {
            // 从CartFragment传递过来的商品ID和数量列表
            ArrayList<Integer> productIds = getIntent().getIntegerArrayListExtra("PRODUCT_IDS");
            ArrayList<Integer> quantities = getIntent().getIntegerArrayListExtra("QUANTITIES");

            if (productIds == null || quantities == null || productIds.isEmpty()) {
                Toast.makeText(this, "购物车为空", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // 创建CartItem列表（Product对象为null，后面会填充）
            cartItems = new ArrayList<>();
            for (int i = 0; i < productIds.size(); i++) {
                CartItem item = new CartItem();
                item.setProductId(productIds.get(i));
                item.setQuantity(quantities.get(i));
                cartItems.add(item);
            }

            // 先显示基本信息
            tvProductName.setText("购物车商品（" + cartItems.size() + " 件）");
            tvProductPrice.setText("");
            tvQuantity.setText("计算中...");
            tvTotal.setText("计算中...");

            // 异步加载商品详情
            loadCartItemsAsync();
        } else {
            // 单品结算必须有productId和quantity
            if (productId == -1 || quantity < 1) {
                Toast.makeText(this, "订单信息不完整", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // 加载单品信息
            loadSingleProductInfo();
        }

        // 设置按钮点击事件
        btnConfirmOrder.setOnClickListener(v -> confirmOrder());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadSingleProductInfo() {
        // 先加载用户信息
        user = db.getUserById(userId);

        if (user == null) {
            Toast.makeText(this, "用户信息加载失败", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 加载商品信息
        product = db.getProductById(productId);

        if (product == null) {
            Toast.makeText(this, "商品信息加载失败", Toast.LENGTH_SHORT).show();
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
        totalPrice = product.getPrice() * quantity;
        totalCount = quantity;
        tvTotal.setText(String.format("¥%.2f", totalPrice));

        // 显示用户地址和电话（为空时提示完善信息）
        String address = user.getAddress() != null ? user.getAddress() : "请完善收货地址";
        String phone = user.getPhone() != null ? user.getPhone() : "请完善联系电话";
        tvDeliveryAddress.setText(address);
        tvContactPhone.setText(phone);

        // 启用确认按钮
        btnConfirmOrder.setEnabled(true);
    }

    private void loadCartItemsAsync() {
        // 先加载用户信息
        user = db.getUserById(userId);

        if (user == null) {
            Toast.makeText(this, "用户信息加载失败", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 显示用户地址和电话
        String address = user.getAddress() != null ? user.getAddress() : "请完善收货地址";
        String phone = user.getPhone() != null ? user.getPhone() : "请完善联系电话";
        tvDeliveryAddress.setText(address);
        tvContactPhone.setText(phone);

        // 在新线程中加载商品详情（避免阻塞UI）
        new Thread(() -> {
            double tempTotalPrice = 0.0;
            int tempTotalCount = 0;
            boolean tempAllInStock = true;
            String tempOutOfStockProduct = "";

            // 加载每个商品的信息
            for (CartItem cartItem : cartItems) {
                Product p = db.getProductById(cartItem.getProductId());
                if (p != null) {
                    // 设置商品对象
                    cartItem.setProduct(p);

                    // 检查库存
                    if (p.getStock() < cartItem.getQuantity()) {
                        tempAllInStock = false;
                        tempOutOfStockProduct = p.getName();
                        break;
                    }

                    // 计算总价和总数
                    tempTotalPrice += p.getPrice() * cartItem.getQuantity();
                    tempTotalCount += cartItem.getQuantity();
                }
            }

            // 将最终结果保存到final变量中
            final double finalTotalPrice = tempTotalPrice;
            final int finalTotalCount = tempTotalCount;
            final boolean finalAllInStock = tempAllInStock;
            final String finalOutOfStockProduct = tempOutOfStockProduct;

            // 回到主线程更新UI
            runOnUiThread(() -> {
                if (!finalAllInStock) {
                    Toast.makeText(this, finalOutOfStockProduct + " 库存不足", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                // 更新成员变量
                totalPrice = finalTotalPrice;
                totalCount = finalTotalCount;

                // 更新UI显示
                tvProductName.setText("购物车商品（" + finalTotalCount + " 件）");
                tvQuantity.setText(String.valueOf(finalTotalCount));
                tvTotal.setText(String.format("¥%.2f", finalTotalPrice));

                // 启用确认按钮
                btnConfirmOrder.setEnabled(true);
            });
        }).start();
    }

    private void confirmOrder() {
        // 检查地址和电话是否完善
        if (user.getAddress() == null || user.getPhone() == null) {
            Toast.makeText(this, "请先完善收货地址和联系电话", Toast.LENGTH_SHORT).show();
            return;
        }

        // 在确认下单前让用户选择支付方式（微信 or 支付宝）
        final String[] methods = new String[]{"微信支付", "支付宝"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("请选择支付方式");
        builder.setItems(methods, (dialog, which) -> {
            String selected = methods[which];
            // 模拟支付过程（这里只做简单提示，真实项目应接入 SDK）
            Toast.makeText(OrderConfirmationActivity.this, "使用 " + selected + " 支付", Toast.LENGTH_SHORT).show();
            // 继续创建订单
            processOrder(selected);
        });
        builder.setNegativeButton("取消", (d, w) -> d.dismiss());
        builder.show();
    }

    private void processOrder(String paymentMethod) {
        if (fromCart && cartItems != null && !cartItems.isEmpty()) { // 修复：使用!isEmpty()而不是size()>0
            // 购物车结算：为每个CartItem创建订单
            // 先检查库存是否都充足
            for (CartItem ci : cartItems) {
                Product p = ci.getProduct();
                if (p == null) continue;
                if (p.getStock() < ci.getQuantity()) {
                    Toast.makeText(this, p.getName() + " 库存不足", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            boolean allSuccess = true;
            for (CartItem ci : cartItems) {
                Product p = ci.getProduct();
                if (p == null) continue;

                Order order = new Order();
                order.setUserId(userId);
                order.setProductId(p.getId());
                order.setQuantity(ci.getQuantity());
                order.setTotal(p.getPrice() * ci.getQuantity());
                order.setDeliveryAddress(user.getAddress());
                order.setContactPhone(user.getPhone());

                long orderId = db.addOrder(order);
                if (orderId == -1) {
                    allSuccess = false;
                    break;
                }

                // 扣减库存
                p.setStock(p.getStock() - ci.getQuantity());
                db.updateProduct(p);
            }

            if (allSuccess) {
                // 清空购物车
                db.clearCart(userId);
                Toast.makeText(this, "订单提交成功（支付方式：" + paymentMethod + ")", Toast.LENGTH_SHORT).show();
                // 跳转到我的订单列表
                Intent intent = new Intent(OrderConfirmationActivity.this, UserOrdersActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "提交订单时发生错误，请稍后重试", Toast.LENGTH_SHORT).show();
            }

        } else {
            // 单品下单
            if (product == null) {
                Toast.makeText(this, "商品信息无效", Toast.LENGTH_SHORT).show();
                return;
            }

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

                Toast.makeText(this, "订单提交成功（支付方式：" + paymentMethod + ")", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(OrderConfirmationActivity.this, OrderDetailActivity.class);
                intent.putExtra("ORDER_ID", (int) orderId);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "订单提交失败", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}