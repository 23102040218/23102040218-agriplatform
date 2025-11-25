package com.example.agriplatform.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agriplatform.R;
import com.example.agriplatform.activities.MerchantDashboardActivity;
import com.example.agriplatform.adapters.ProductAdapter;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.models.User;
import com.example.agriplatform.utils.DatabaseHelper;
import com.example.agriplatform.activities.AddProductActivity;

import java.util.List;

public class MerchantProductsFragment extends Fragment {

    private RecyclerView rvProducts;
    private TextView tvNoProducts;
    private Button btnAddProduct;
    private DatabaseHelper db;
    private List<Product> productList;
    private ProductAdapter productAdapter;
    private int merchantId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_merchant_products, container, false);

        // 初始化视图
        rvProducts = view.findViewById(R.id.rv_products);
        tvNoProducts = view.findViewById(R.id.tv_no_products);
        btnAddProduct = view.findViewById(R.id.btn_add_product);

        db = new DatabaseHelper(requireContext());

        // 获取商户ID
        if (getArguments() != null) {
            merchantId = getArguments().getInt("USER_ID", -1);
        } else {
            merchantId = -1;
        }

        if (merchantId == -1) {
            tvNoProducts.setVisibility(View.VISIBLE);
            tvNoProducts.setText("商户ID无效");
            rvProducts.setVisibility(View.GONE);
            return view;
        }

        // 初始化 productList
        productList = new java.util.ArrayList<>();

        // 先设置RecyclerView和适配器
        rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        productAdapter = new ProductAdapter(requireContext(), productList);
        rvProducts.setAdapter(productAdapter);

        // 检查是否有搜索关键词
        String searchQuery = null;
        if (getArguments() != null) {
            searchQuery = getArguments().getString("SEARCH_QUERY");
        }

        // 然后加载商户的商品（如果有搜索关键词则应用搜索）
        if (searchQuery != null && !searchQuery.isEmpty()) {
            loadSearchResults(searchQuery);
        } else {
            loadProducts();
        }

        // 设置商品点击事件
        productAdapter.setOnItemClickListener(position -> {
            Product product = productList.get(position);
            Intent intent = new Intent(getActivity(), MerchantDashboardActivity.class);
            intent.putExtra("PRODUCT_ID", product.getId());
            intent.putExtra("MERCHANT_ID", merchantId);
            startActivity(intent);
        });

        // 设置添加商品按钮点击事件
        btnAddProduct.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddProductActivity.class);
            intent.putExtra("MERCHANT_ID", merchantId);
            startActivity(intent);
        });

        return view;
    }

    private void loadProducts() {
        if (merchantId == -1) {
            return;
        }
        
        try {
            List<Product> products = db.getProductsByMerchant(merchantId);
            
            if (productList == null) {
                productList = new java.util.ArrayList<>();
            }
            
            productList.clear();
            if (products != null) {
                productList.addAll(products);
            }

            if (productList.isEmpty()) {
                tvNoProducts.setVisibility(View.VISIBLE);
                rvProducts.setVisibility(View.GONE);
            } else {
                tvNoProducts.setVisibility(View.GONE);
                rvProducts.setVisibility(View.VISIBLE);
            }

            if (productAdapter != null) {
                productAdapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            e.printStackTrace();
            tvNoProducts.setVisibility(View.VISIBLE);
            tvNoProducts.setText("加载商品失败");
            rvProducts.setVisibility(View.GONE);
        }
    }

    private void loadSearchResults(String query) {
        if (merchantId == -1) {
            return;
        }
        
        try {
            // 先获取商户的所有商品
            List<Product> allProducts = db.getProductsByMerchant(merchantId);
            
            // 然后进行搜索过滤
            productList.clear();
            if (allProducts != null) {
                for (Product product : allProducts) {
                    // 搜索商品名称、描述、分类
                    if (product.getName().toLowerCase().contains(query.toLowerCase()) ||
                        (product.getDescription() != null && product.getDescription().toLowerCase().contains(query.toLowerCase())) ||
                        (product.getCategory() != null && product.getCategory().toLowerCase().contains(query.toLowerCase()))) {
                        productList.add(product);
                    }
                }
            }

            if (productList.isEmpty()) {
                tvNoProducts.setVisibility(View.VISIBLE);
                tvNoProducts.setText("未找到相关商品");
                rvProducts.setVisibility(View.GONE);
            } else {
                tvNoProducts.setVisibility(View.GONE);
                rvProducts.setVisibility(View.VISIBLE);
            }

            if (productAdapter != null) {
                productAdapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            e.printStackTrace();
            tvNoProducts.setVisibility(View.VISIBLE);
            tvNoProducts.setText("搜索失败");
            rvProducts.setVisibility(View.GONE);
        }
    }
}
