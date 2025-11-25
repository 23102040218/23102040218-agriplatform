package com.example.agriplatform.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.agriplatform.R;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.models.User;
import com.example.agriplatform.utils.DatabaseHelper;
import com.bumptech.glide.Glide;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView ivProductImage;
    private TextView tvProductName, tvProductPrice, tvProductDesc, tvCategory, tvStock, tvMerchantName;
    private Button btnAddToCart, btnBuyNow;
    private DatabaseHelper db;
    private Product currentProduct;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);
        
        // 启用返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("商品详情");
        }

        // 初始化视图
        ivProductImage = findViewById(R.id.iv_product_image);
        tvProductName = findViewById(R.id.tv_product_name);
        tvProductPrice = findViewById(R.id.tv_product_price);
        tvProductDesc = findViewById(R.id.tv_product_desc);
        tvCategory = findViewById(R.id.tv_category);
        tvStock = findViewById(R.id.tv_stock);
        tvMerchantName = findViewById(R.id.tv_merchant_name);
        btnAddToCart = findViewById(R.id.btn_add_to_cart);
        btnBuyNow = findViewById(R.id.btn_buy_now);

        db = new DatabaseHelper(this);

        // 获取参数
        int productId = getIntent().getIntExtra("PRODUCT_ID", -1);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (productId == -1) {
            Toast.makeText(this, "无效的产品ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 加载产品信息
        loadProductInfo(productId);

        // 设置按钮点击事件
        btnAddToCart.setOnClickListener(v -> addToCart());
        btnBuyNow.setOnClickListener(v -> buyNow());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadProductInfo(int productId) {
        currentProduct = db.getProductById(productId);
        if (currentProduct != null) {
            tvProductName.setText(currentProduct.getName());
            tvProductPrice.setText(String.format("¥%.2f/%s", currentProduct.getPrice(), currentProduct.getUnit()));
            tvProductDesc.setText(currentProduct.getDescription());
            tvCategory.setText("分类: " + currentProduct.getCategory());

            if (currentProduct.getStock() > 0) {
                tvStock.setText("库存: " + currentProduct.getStock() + " " + currentProduct.getUnit());
            } else {
                tvStock.setText("库存: 暂无");
                btnAddToCart.setEnabled(false);
                btnBuyNow.setEnabled(false);
            }

            // 显示商户信息
            User merchant = db.getUserById(currentProduct.getMerchantId());
            if (merchant != null) {
                tvMerchantName.setText("商户: " + merchant.getName());
            }

            // 加载产品图片
            if (currentProduct.getImageUrl() != null && !currentProduct.getImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(currentProduct.getImageUrl())
                        .placeholder(R.drawable.placeholder_product)
                        .into(ivProductImage);
            } else {
                ivProductImage.setImageResource(R.drawable.placeholder_product);
            }
        }
    }

    private void addToCart() {
        if (currentProduct == null) {
            Toast.makeText(this, "商品信息加载失败", Toast.LENGTH_SHORT).show();
            return;
        }
        if (userId == -1) {
            Toast.makeText(this, "请先登录后再添加到购物车", Toast.LENGTH_SHORT).show();
            return;
        }
        db.addOrUpdateCartItem(userId, currentProduct.getId(), 1);
        Toast.makeText(this, currentProduct.getName() + " 已添加到购物车", Toast.LENGTH_SHORT).show();
    }

    private void buyNow() {
        // 跳转到订单确认页面
        Intent intent = new Intent(ProductDetailActivity.this, OrderConfirmationActivity.class);
        intent.putExtra("PRODUCT_ID", currentProduct.getId());
        intent.putExtra("USER_ID", userId);
        startActivity(intent);
    }

}
