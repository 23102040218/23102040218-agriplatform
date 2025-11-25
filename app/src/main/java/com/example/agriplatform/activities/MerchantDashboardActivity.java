package com.example.agriplatform.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.agriplatform.R;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.utils.DatabaseHelper;
import com.example.agriplatform.utils.AppTextUtils;
import com.bumptech.glide.Glide;

public class MerchantDashboardActivity extends AppCompatActivity {

    private EditText etProductName, etDescription, etPrice, etStock, etHarvestDate;
    private CheckBox cbAvailable, cbOrganic;
    private ImageView ivProductImage;
    private Button btnUpdateProduct, btnDeleteProduct, btnSelectImage;
    private DatabaseHelper db;
    private int productId;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_merchant_dashboard);
        
        // 启用返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("商品管理");
        }

        // 初始化视图
        etProductName = findViewById(R.id.et_product_name);
        etDescription = findViewById(R.id.et_description);
        etPrice = findViewById(R.id.et_price);
        etStock = findViewById(R.id.et_stock);
        etHarvestDate = findViewById(R.id.et_harvest_date);
        cbAvailable = findViewById(R.id.cb_available);
        cbOrganic = findViewById(R.id.cb_organic);
        ivProductImage = findViewById(R.id.iv_product_image);
        btnUpdateProduct = findViewById(R.id.btn_update_product);
        btnDeleteProduct = findViewById(R.id.btn_delete_product);
        btnSelectImage = findViewById(R.id.btn_select_image);

        db = new DatabaseHelper(this);

        // 获取产品ID
        productId = getIntent().getIntExtra("PRODUCT_ID", -1);
        if (productId == -1) {
            Toast.makeText(this, "无效的产品ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 加载产品信息
        loadProductInfo();

        // 更新产品按钮点击事件
        btnUpdateProduct.setOnClickListener(v -> updateProduct());

        // 删除产品按钮点击事件
        btnDeleteProduct.setOnClickListener(v -> deleteProduct());

        // 选择图片按钮点击事件
        btnSelectImage.setOnClickListener(v -> selectProductImage());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadProductInfo() {
        currentProduct = db.getProductById(productId);
        if (currentProduct != null) {
            etProductName.setText(currentProduct.getName());
            etDescription.setText(currentProduct.getDescription());
            etPrice.setText(String.valueOf(currentProduct.getPrice()));
            etStock.setText(String.valueOf(currentProduct.getStock()));
            etHarvestDate.setText(currentProduct.getHarvestDate());
            cbAvailable.setChecked(currentProduct.isAvailable());
            cbOrganic.setChecked(currentProduct.isOrganic());

            // 加载产品图片
            if (currentProduct.getImageUrl() != null && !currentProduct.getImageUrl().isEmpty()) {
                Glide.with(this)
                        .load(currentProduct.getImageUrl())
                        .placeholder(R.drawable.placeholder_product)
                        .into(ivProductImage);
            }
        }
    }

    private void updateProduct() {
        String name = etProductName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String stockStr = etStock.getText().toString().trim();
        String harvestDate = etHarvestDate.getText().toString().trim();

        if (AppTextUtils.isBlank(name) || AppTextUtils.isBlank(priceStr) || AppTextUtils.isBlank(stockStr)) {
            Toast.makeText(this, "请填写必填字段", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);

            // 更新产品信息
            currentProduct.setName(name);
            currentProduct.setDescription(description);
            currentProduct.setPrice(price);
            currentProduct.setStock(stock);
            currentProduct.setHarvestDate(harvestDate);
            currentProduct.setAvailable(cbAvailable.isChecked());
            currentProduct.setOrganic(cbOrganic.isChecked());

            boolean success = db.updateProduct(currentProduct);
            if (success) {
                Toast.makeText(this, "产品信息已更新", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "更新失败", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "价格或库存格式错误", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteProduct() {
        // 在实际应用中，可能需要弹出确认对话框
        new android.app.AlertDialog.Builder(this)
                .setTitle("删除商品")
                .setMessage("确定要删除这个商品吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    // 删除商品逻辑（这里简化为设置为不可用）
                    currentProduct.setAvailable(false);
                    boolean success = db.updateProduct(currentProduct);
                    if (success) {
                        Toast.makeText(this, "商品已删除", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(this, "删除失败", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void selectProductImage() {
        // 实现图片选择功能
        Toast.makeText(this, "选择商品图片功能待实现", Toast.LENGTH_SHORT).show();
    }
}
