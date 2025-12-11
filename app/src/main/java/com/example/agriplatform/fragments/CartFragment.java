package com.example.agriplatform.fragments;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agriplatform.R;
import com.example.agriplatform.activities.OrderConfirmationActivity;
import com.example.agriplatform.activities.ProductDetailActivity;
import com.example.agriplatform.adapters.CartAdapter;
import com.example.agriplatform.models.CartItem;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.utils.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CartFragment extends Fragment {

    private static final int REQUEST_IMAGE_PICK = 1001;
    private static final int PERMISSION_REQUEST_CODE = 1003;

    private final List<CartItem> cartItems = new ArrayList<>();
    private DatabaseHelper db;
    private CartAdapter cartAdapter;
    private int userId;
    private int selectedProductPosition = -1; // 记录当前选择图片的商品位置

    private ProgressDialog progressDialog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        // 初始化加载对话框
        progressDialog = new ProgressDialog(requireContext());
        progressDialog.setMessage("加载中...");
        progressDialog.setCancelable(false);

        // 获取用户ID
        Bundle args = getArguments();
        if (args != null) {
            userId = args.getInt("USER_ID", -1);
        } else {
            userId = -1;
        }

        // 初始化数据库
        db = new DatabaseHelper(requireContext());

        // 初始化视图
        RecyclerView rvCartItems = view.findViewById(R.id.rv_cart_items);
        TextView tvTotalPrice = view.findViewById(R.id.tv_total_price);
        TextView tvEmptyCart = view.findViewById(R.id.tv_empty_cart);
        Button btnCheckout = view.findViewById(R.id.btn_checkout);

        // 设置布局管理器
        rvCartItems.setLayoutManager(new LinearLayoutManager(getContext()));

        // 同步加载购物车数据（避免线程池问题）
        loadCartItemsSync(tvTotalPrice, tvEmptyCart, rvCartItems, btnCheckout);

        // 设置适配器
        cartAdapter = new CartAdapter(cartItems);
        rvCartItems.setAdapter(cartAdapter);

        // 设置删除监听器（同步删除）
        cartAdapter.setOnDeleteListener(position -> {
            if (position >= 0 && position < cartItems.size()) {
                CartItem itemToDelete = cartItems.get(position);
                // 显示加载框
                progressDialog.show();

                // 直接删除商品，不使用线程池
                boolean success = db.deleteCartItem(itemToDelete.getId());

                progressDialog.dismiss();
                if (success) {
                    cartItems.remove(position);
                    cartAdapter.notifyItemRemoved(position);
                    updateTotalPrice(tvTotalPrice);
                    updateCartView(tvEmptyCart, rvCartItems, btnCheckout);
                    Toast.makeText(getContext(), "商品已删除", Toast.LENGTH_SHORT).show();

                    // 更新购物车角标
                    if (getActivity() != null && getActivity() instanceof com.example.agriplatform.MainActivity) {
                        ((com.example.agriplatform.MainActivity) getActivity()).updateCartBadge(userId);
                    }
                } else {
                    Toast.makeText(getContext(), "删除失败，请重试", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 设置商品点击监听器
        cartAdapter.setOnItemClickListener(position -> {
            if (position >= 0 && position < cartItems.size()) {
                CartItem cartItem = cartItems.get(position);
                Product product = cartItem.getProduct();
                if (product != null && getActivity() != null) {
                    Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
                    intent.putExtra("PRODUCT_ID", product.getId());
                    intent.putExtra("USER_ID", userId);
                    startActivity(intent);
                }
            }
        });

        // 设置图片点击监听器（更换商品图片）
        cartAdapter.setOnImageClickListener(position -> {
            if (position >= 0 && position < cartItems.size()) {
                selectedProductPosition = position;
                openImagePicker();
            }
        });

        // 结算按钮点击事件 - 修改后的核心代码（避免ANR）
        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(getContext(), "购物车为空", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. 简单快速的库存检查（在主线程直接完成）
            boolean allInStock = true;
            String stockErrorMsg = "";

            for (CartItem item : cartItems) {
                if (item.getProduct() != null && item.getQuantity() > item.getProduct().getStock()) {
                    allInStock = false;
                    stockErrorMsg = item.getProduct().getName() + " 库存不足";
                    break;
                }
            }

            if (!allInStock) {
                Toast.makeText(getContext(), stockErrorMsg, Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. 直接跳转，不再使用任何异步检查
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), OrderConfirmationActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("FROM_CART", true);

                // 3. 传递最小化数据，而不是整个对象
                // 只传递商品ID和数量，在OrderConfirmationActivity重新加载
                ArrayList<Integer> productIds = new ArrayList<>();
                ArrayList<Integer> quantities = new ArrayList<>();

                for (CartItem item : cartItems) {
                    productIds.add(item.getProductId());
                    quantities.add(item.getQuantity());
                }

                intent.putIntegerArrayListExtra("PRODUCT_IDS", productIds);
                intent.putIntegerArrayListExtra("QUANTITIES", quantities);

                // 4. 添加FLAG_ACTIVITY_NO_ANIMATION减少动画消耗
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                startActivity(intent);
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // 当从其他页面返回时，同步刷新购物车数据
        View view = getView();
        if (view != null) {
            TextView tvTotalPrice = view.findViewById(R.id.tv_total_price);
            TextView tvEmptyCart = view.findViewById(R.id.tv_empty_cart);
            RecyclerView rvCartItems = view.findViewById(R.id.rv_cart_items);
            Button btnCheckout = view.findViewById(R.id.btn_checkout);

            // 同步刷新数据
            loadCartItemsSync(tvTotalPrice, tvEmptyCart, rvCartItems, btnCheckout);
        }
    }

    /**
     * 同步加载购物车数据（避免线程池问题）
     */
    private void loadCartItemsSync(TextView tvTotalPrice, TextView tvEmptyCart,
                                   RecyclerView rvCartItems, Button btnCheckout) {
        // 显示加载框
        progressDialog.show();

        // 同步加载数据
        List<CartItem> newItems = new ArrayList<>();
        if (userId != -1) {
            try {
                List<CartItem> items = db.getCartItemsByUserId(userId);
                if (items != null) {
                    newItems.addAll(items);
                }
            } catch (Exception e) {
                Log.e("CartFragment", "加载购物车数据失败", e);
                progressDialog.dismiss();
                Toast.makeText(getContext(), "加载购物车失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // 更新数据和UI
        cartItems.clear();
        cartItems.addAll(newItems);

        // 更新适配器和UI
        if (cartAdapter != null) {
            cartAdapter.notifyDataSetChanged();
        }
        updateTotalPrice(tvTotalPrice);
        updateCartView(tvEmptyCart, rvCartItems, btnCheckout);

        // 关闭加载框
        progressDialog.dismiss();
    }

    /**
     * 同步更新总价（UI操作）
     */
    private void updateTotalPrice(TextView tvTotalPrice) {
        double total = 0.0;
        for (CartItem item : cartItems) {
            if (item.getProduct() != null) {
                total += item.getProduct().getPrice() * item.getQuantity();
            }
        }
        if (tvTotalPrice != null) {
            tvTotalPrice.setText(String.format(Locale.getDefault(), "总计: ¥%.2f", total));
        }
    }

    /**
     * 同步更新购物车空/有数据视图（UI操作）
     */
    private void updateCartView(TextView tvEmptyCart, RecyclerView rvCartItems, Button btnCheckout) {
        if (tvEmptyCart == null || rvCartItems == null || btnCheckout == null) {
            return;
        }

        if (cartItems.isEmpty()) {
            showEmptyCart(tvEmptyCart, rvCartItems, btnCheckout);
        } else {
            hideEmptyCart(tvEmptyCart, rvCartItems, btnCheckout);
        }
    }

    private void showEmptyCart(TextView tvEmptyCart, RecyclerView rvCartItems, Button btnCheckout) {
        tvEmptyCart.setVisibility(View.VISIBLE);
        rvCartItems.setVisibility(View.GONE);
        btnCheckout.setEnabled(false);
        btnCheckout.setAlpha(0.5f);
    }

    private void hideEmptyCart(TextView tvEmptyCart, RecyclerView rvCartItems, Button btnCheckout) {
        tvEmptyCart.setVisibility(View.GONE);
        rvCartItems.setVisibility(View.VISIBLE);
        btnCheckout.setEnabled(true);
        btnCheckout.setAlpha(1.0f);
    }

    /**
     * 打开图片选择器
     */
    private void openImagePicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                if (shouldShowRequestPermissionRationale(Manifest.permission.READ_MEDIA_IMAGES)) {
                    new android.app.AlertDialog.Builder(requireContext())
                            .setTitle("需要图片权限")
                            .setMessage("需要访问图片来选择商品图片")
                            .setPositiveButton("确定", (dialog, which) -> {
                                requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, PERMISSION_REQUEST_CODE);
                            })
                            .setNegativeButton("取消", null)
                            .show();
                } else {
                    requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, PERMISSION_REQUEST_CODE);
                }
            } else {
                launchImagePicker();
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                if (shouldShowRequestPermissionRationale(Manifest.permission.READ_EXTERNAL_STORAGE)) {
                    new android.app.AlertDialog.Builder(requireContext())
                            .setTitle("需要存储权限")
                            .setMessage("需要访问存储来选择商品图片")
                            .setPositiveButton("确定", (dialog, which) -> {
                                requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
                            })
                            .setNegativeButton("取消", null)
                            .show();
                } else {
                    requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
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
                Toast.makeText(getContext(), "需要图片权限来选择商品图片", Toast.LENGTH_LONG).show();
                new android.app.AlertDialog.Builder(requireContext())
                        .setTitle("权限被拒绝")
                        .setMessage("需要在设置中授予图片访问权限才能选择商品图片")
                        .setPositiveButton("去设置", (dialog, which) -> {
                            Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            intent.setData(android.net.Uri.parse("package:" + requireContext().getPackageName()));
                            startActivity(intent);
                        })
                        .setNegativeButton("取消", null)
                        .show();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_PICK && resultCode == Activity.RESULT_OK) {
            if (data != null && data.getData() != null && selectedProductPosition >= 0) {
                Uri selectedImageUri = data.getData();
                // 同步更新商品图片
                updateProductImageSync(selectedProductPosition, selectedImageUri);
                selectedProductPosition = -1; // 重置
            }
        }
    }

    /**
     * 同步更新商品图片
     */
    private void updateProductImageSync(int position, Uri imageUri) {
        if (position < 0 || position >= cartItems.size()) {
            return;
        }

        CartItem cartItem = cartItems.get(position);
        Product product = cartItem.getProduct();
        if (product == null) {
            Toast.makeText(getContext(), "商品信息错误", Toast.LENGTH_SHORT).show();
            return;
        }

        // 显示加载框
        progressDialog.show();

        // 更新商品图片URL
        product.setImageUrl(imageUri.toString());
        // 保存到数据库
        boolean success = db.updateProduct(product);

        progressDialog.dismiss();
        if (success) {
            // 刷新购物车显示
            cartAdapter.notifyItemChanged(position);
            Toast.makeText(getContext(), "商品图片已更新", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "更新失败，请重试", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 关闭加载对话框
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
            progressDialog = null;
        }
    }
}