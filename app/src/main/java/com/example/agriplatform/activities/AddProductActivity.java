package com.example.agriplatform.activities;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.agriplatform.R;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.utils.DatabaseHelper;
import com.example.agriplatform.utils.FileUtils;
import com.bumptech.glide.Glide;

public class AddProductActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_PICK = 1001;
    private static final int REQUEST_CAMERA = 1002;
    private static final int PERMISSION_REQUEST_CODE = 1003;

    private EditText etProductName, etDescription, etPrice, etStock, etHarvestDate;
    private Spinner spCategory, spUnit;
    private Button btnSelectImage, btnSaveProduct;
    private ImageView ivProductImage;
    private DatabaseHelper db;
    private int merchantId;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        // 启用返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("添加商品");
        }

        // 初始化视图
        etProductName = findViewById(R.id.et_product_name);
        etDescription = findViewById(R.id.et_description);
        etPrice = findViewById(R.id.et_price);
        etStock = findViewById(R.id.et_stock);
        etHarvestDate = findViewById(R.id.et_harvest_date);
        spCategory = findViewById(R.id.sp_category);
        spUnit = findViewById(R.id.sp_unit);
        btnSelectImage = findViewById(R.id.btn_select_image);
        btnSaveProduct = findViewById(R.id.btn_save_product);
        ivProductImage = findViewById(R.id.iv_product_image);

        db = new DatabaseHelper(this);

        // 获取商户ID
        merchantId = getIntent().getIntExtra("MERCHANT_ID", -1);
        if (merchantId == -1) {
            Toast.makeText(this, "商户信息错误", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 设置Spinner数据
        setupSpinners();

        // 设置选择图片按钮点击事件
        btnSelectImage.setOnClickListener(v -> showImagePickerDialog());

        // 保存商品按钮点击事件
        btnSaveProduct.setOnClickListener(v -> saveProduct());
    }

    private void showImagePickerDialog() {
        // 简化为直接打开相册
        openImagePicker();
    }

    private void openImagePicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_MEDIA_IMAGES)) {
                    new android.app.AlertDialog.Builder(this)
                            .setTitle("需要图片权限")
                            .setMessage("需要访问图片来选择商品图片")
                            .setPositiveButton("确定", (dialog, which) -> {
                                ActivityCompat.requestPermissions(this,
                                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, PERMISSION_REQUEST_CODE);
                            })
                            .setNegativeButton("取消", null)
                            .show();
                } else {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.READ_MEDIA_IMAGES}, PERMISSION_REQUEST_CODE);
                }
            } else {
                launchImagePicker();
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                    new android.app.AlertDialog.Builder(this)
                            .setTitle("需要存储权限")
                            .setMessage("需要访问存储来选择商品图片")
                            .setPositiveButton("确定", (dialog, which) -> {
                                ActivityCompat.requestPermissions(this,
                                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
                            })
                            .setNegativeButton("取消", null)
                            .show();
                } else {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
                }
            } else {
                launchImagePicker();
            }
        } else {
            launchImagePicker();
        }
    }

    private void launchImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchImagePicker();
            } else {
                Toast.makeText(this, "需要图片权限来选择商品图片", Toast.LENGTH_LONG).show();
                new android.app.AlertDialog.Builder(this)
                        .setTitle("权限被拒绝")
                        .setMessage("需要在设置中授予图片访问权限才能选择商品图片")
                        .setPositiveButton("去设置", (dialog, which) -> {
                            Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                            startActivity(intent);
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_PICK && resultCode == Activity.RESULT_OK) {
            if (data != null && data.getData() != null) {
                selectedImageUri = data.getData();
                // 加载并显示选中的图片
                Glide.with(this)
                        .load(selectedImageUri)
                        .placeholder(R.drawable.placeholder_product)
                        .into(ivProductImage);
            }
        }
    }

    private void setupSpinners() {
        // 分类数据
        String[] categories = {"蔬菜", "水果", "禽蛋", "粮油", "干货", "有机食品"};
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        // 单位数据
        String[] units = {"个", "kg", "斤", "箱", "袋"};
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, units);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spUnit.setAdapter(unitAdapter);
    }

    private void saveProduct() {
        String name = etProductName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String stockStr = etStock.getText().toString().trim();
        String harvestDate = etHarvestDate.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String unit = spUnit.getSelectedItem().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(stockStr)) {
            Toast.makeText(this, "请填写必填字段", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);

            if (price <= 0 || stock < 0) {
                Toast.makeText(this, "价格必须大于0，库存不能为负数", Toast.LENGTH_SHORT).show();
                return;
            }

            Product product = new Product(merchantId, name, description, price, category);
            product.setStock(stock);
            product.setUnit(unit);
            product.setHarvestDate(harvestDate);
            product.setAvailable(true); // 默认上架

            // 设置图片 URI
            if (selectedImageUri != null) {
                product.setImageUrl(selectedImageUri.toString());
            } else {
                product.setImageUrl("https://example.com/default_product.jpg");
            }

            long result = db.addProduct(product);
            if (result != -1) {
                Toast.makeText(this, "商品添加成功", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "商品添加失败", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "价格或库存格式错误", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "保存失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}