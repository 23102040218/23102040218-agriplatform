package com.example.agriplatform.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment {

    private final List<CartItem> cartItems = new ArrayList<>(); // 修正为CartItem类型
    private DatabaseHelper db;
    private CartAdapter cartAdapter;
    private int userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        // 获取用户ID（添加空指针检查）
        if (getArguments() != null) {
            userId = getArguments().getInt("USER_ID", -1);
        } else {
            userId = -1;
        }

        // 初始化视图
        RecyclerView rvCartItems = view.findViewById(R.id.rv_cart_items);
        TextView tvTotalPrice = view.findViewById(R.id.tv_total_price);
        TextView tvEmptyCart = view.findViewById(R.id.tv_empty_cart);
        Button btnCheckout = view.findViewById(R.id.btn_checkout);

        db = new DatabaseHelper(requireContext());

        // 加载购物车商品（从数据库获取当前用户数据）
        loadCartItems();

        // 设置RecyclerView（使用CartItem列表）
        rvCartItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        cartAdapter = new CartAdapter(cartItems);
        rvCartItems.setAdapter(cartAdapter);

        // 设置删除商品后的回调（同步删除数据库记录）
        cartAdapter.setOnDeleteListener(position -> {
            CartItem deletedItem = cartItems.get(position);
            // 从数据库删除
            db.deleteCartItem(deletedItem.getId());
            // 从列表移除并刷新
            cartItems.remove(position);
            cartAdapter.notifyItemRemoved(position);
            updateTotalPrice(tvTotalPrice);
            updateCartView(tvEmptyCart, rvCartItems, btnCheckout);
        });

        // 商品点击跳转详情
        cartAdapter.setOnItemClickListener(position -> {
            CartItem cartItem = cartItems.get(position);
            Product product = cartItem.getProduct();
            if (product != null) {
                Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
                intent.putExtra("PRODUCT_ID", product.getId());
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            }
        });

        // 更新总价和视图状态
        updateTotalPrice(tvTotalPrice);
        updateCartView(tvEmptyCart, rvCartItems, btnCheckout);

        // 结算按钮点击事件（传递所有购物车项）
        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(requireContext(), "购物车为空，无法结算", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(getActivity(), OrderConfirmationActivity.class);
            intent.putExtra("USER_ID", userId);
            // 传递购物车项列表（需CartItem实现Serializable）
            intent.putExtra("CART_ITEMS", (ArrayList<CartItem>) cartItems);
            startActivity(intent);
        });

        return view;
    }

    // 从数据库加载当前用户的购物车项
    private void loadCartItems() {
        cartItems.clear();
        if (userId != -1) {
            // 从数据库获取用户的购物车数据（需DatabaseHelper实现该方法）
            List<CartItem> userCartItems = db.getCartItemsByUserId(userId);
            cartItems.addAll(userCartItems);
        }
    }

    // 更新购物车视图状态（空/非空）
    private void updateCartView(TextView tvEmptyCart, RecyclerView rvCartItems, Button btnCheckout) {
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
    }

    private void hideEmptyCart(TextView tvEmptyCart, RecyclerView rvCartItems, Button btnCheckout) {
        tvEmptyCart.setVisibility(View.GONE);
        rvCartItems.setVisibility(View.VISIBLE);
        btnCheckout.setEnabled(true);
    }

    // 修正总价计算逻辑（单价 × 数量）
    private void updateTotalPrice(TextView tvTotalPrice) {
        double totalPrice = 0.0;
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (product != null) {
                totalPrice += product.getPrice() * cartItem.getQuantity();
            }
        }
        tvTotalPrice.setText(String.format(Locale.getDefault(), "总计: ¥%.2f", totalPrice));
    }
}