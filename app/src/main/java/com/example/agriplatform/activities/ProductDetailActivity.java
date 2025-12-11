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

            // 加载产品图片 - 修改的核心部分
            loadProductImage();
        }
    }

    /**
     * 加载商品图片，优先使用本地assets图片
     */
    private void loadProductImage() {
        if (currentProduct == null) {
            ivProductImage.setImageResource(R.drawable.placeholder_product);
            return;
        }

        String localImageName = getLocalImageNameByProduct(currentProduct);

        if (localImageName != null && !localImageName.isEmpty()) {
            // 尝试加载assets中的本地图片
            try {
                String assetPath = "file:///android_asset/Pictures/" + localImageName;
                Glide.with(this)
                        .load(assetPath)
                        .placeholder(R.drawable.placeholder_product)
                        .error(R.drawable.placeholder_product)
                        .into(ivProductImage);
                return; // 加载成功，直接返回
            } catch (Exception e) {
                e.printStackTrace();
                // 如果assets加载失败，继续尝试网络图片
            }
        }

        // 如果没有本地图片或者加载失败，尝试加载网络图片
        if (currentProduct.getImageUrl() != null && !currentProduct.getImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(currentProduct.getImageUrl())
                    .placeholder(R.drawable.placeholder_product)
                    .error(R.drawable.placeholder_product)
                    .into(ivProductImage);
        } else {
            // 都没有，显示默认占位图
            ivProductImage.setImageResource(R.drawable.placeholder_product);
        }
    }

    /**
     * 根据商品名称获取本地图片文件名
     * 这里的逻辑应该和ProductAdapter中的保持一致
     */
    private String getLocalImageNameByProduct(Product product) {
        if (product == null) {
            return null;
        }

        String productName = product.getName().trim();

        // 根据商品名称进行精确匹配
        switch (productName) {
            case "有机西红柿":
                return "tomato_organic.png";

            case "红富士苹果":
                return "red_fuji_apple.png";

            case "散养鸡蛋":
                return "free_range_eggs.png";

            case "东北大米":
                return "northeast_rice.png";

            case "干香菇":
                return "dried_shiitake.png";

            case "有机菠菜":
                return "spinach_organic.png";

            default:
                // 如果没有匹配到，尝试根据关键词进行匹配
                if (productName.contains("苹果")) {
                    return "red_fuji_apple.png";
                } else if (productName.contains("西红柿") || productName.contains("番茄")) {
                    return "tomato_organic.png";
                } else if (productName.contains("鸡蛋") || productName.contains("蛋")) {
                    return "free_range_eggs.png";
                } else if (productName.contains("大米") || productName.contains("米")) {
                    return "northeast_rice.png";
                } else if (productName.contains("香菇") || productName.contains("蘑菇")) {
                    return "dried_shiitake.png";
                } else if (productName.contains("菠菜") || productName.contains("青菜")) {
                    return "spinach_organic.png";
                } else {
                    return null;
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