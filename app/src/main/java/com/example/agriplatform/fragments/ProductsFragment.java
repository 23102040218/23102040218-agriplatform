package com.example.agriplatform.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agriplatform.R;
import com.example.agriplatform.activities.ProductDetailActivity;
import com.example.agriplatform.adapters.ProductAdapter;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.utils.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class ProductsFragment extends Fragment {

    private RecyclerView rvProducts;
    private Spinner spCategoryFilter;
    private TextView tvNoProducts;
    private DatabaseHelper db;
    private List<Product> allProducts = new ArrayList<>();
    private List<Product> filteredProducts = new ArrayList<>();
    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_products, container, false);

        // 初始化视图
        rvProducts = view.findViewById(R.id.rv_products);
        spCategoryFilter = view.findViewById(R.id.sp_category_filter);
        tvNoProducts = view.findViewById(R.id.tv_no_products);

        db = new DatabaseHelper(requireContext());

        // 先设置RecyclerView和适配器
        rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        productAdapter = new ProductAdapter(requireContext(), filteredProducts);
        rvProducts.setAdapter(productAdapter);

        // 检查是否有搜索关键词
        String searchQuery = null;
        if (getArguments() != null) {
            searchQuery = getArguments().getString("SEARCH_QUERY");
        }

        // 然后加载所有商品（如果有搜索关键词则应用搜索）
        if (searchQuery != null && !searchQuery.isEmpty()) {
            loadSearchResults(searchQuery);
        } else {
            loadAllProducts();
        }

        // 设置商品点击事件
        productAdapter.setOnItemClickListener(position -> {
            Product product = filteredProducts.get(position);
            Intent intent = new Intent(getActivity(), ProductDetailActivity.class);
            intent.putExtra("PRODUCT_ID", product.getId());
            // 传递用户ID
            if (getArguments() != null) {
                intent.putExtra("USER_ID", getArguments().getInt("USER_ID", -1));
            }
            startActivity(intent);
        });

        // 设置分类筛选
        setupCategoryFilter();
        String category = null;
        if (getArguments() != null) {
            searchQuery = getArguments().getString("SEARCH_QUERY");
            category = getArguments().getString("CATEGORY");
        }

        // 加载商品
        if (searchQuery != null && !searchQuery.isEmpty()) {
            loadSearchResults(searchQuery);
        } else if (category != null && !category.isEmpty()) {
            loadProductsByCategory(category);
        } else {
            loadAllProducts();
        }

        return view;
    }

    private void loadAllProducts() {
        try {
            allProducts = db.getAllProducts();
            if (allProducts == null) {
                allProducts = new ArrayList<>();
            }
            
            filteredProducts.clear();
            filteredProducts.addAll(allProducts);

            if (filteredProducts.isEmpty()) {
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

    private void setupCategoryFilter() {
        // 获取所有分类
        List<String> categories = new ArrayList<>();
        categories.add("全部分类");
        categories.add("蔬菜");
        categories.add("水果");
        categories.add("禽蛋");
        categories.add("粮油");
        categories.add("干货");
        categories.add("有机食品");

        // 设置Spinner适配器
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoryFilter.setAdapter(adapter);

        // 设置筛选监听
        spCategoryFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = (String) parent.getItemAtPosition(position);
                filterProductsByCategory(selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void filterProductsByCategory(String category) {
        filteredProducts.clear();

        if ("全部分类".equals(category)) {
            filteredProducts.addAll(allProducts);
        } else {
            for (Product product : allProducts) {
                if (product.getCategory().equals(category)) {
                    filteredProducts.add(product);
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            tvNoProducts.setVisibility(View.VISIBLE);
            rvProducts.setVisibility(View.GONE);
        } else {
            tvNoProducts.setVisibility(View.GONE);
            rvProducts.setVisibility(View.VISIBLE);
        }

        productAdapter.notifyDataSetChanged();
    }

    // 添加按分类加载商品的方法
    private void loadProductsByCategory(String category) {
        try {
            allProducts = db.getProductsByCategory(category);
            if (allProducts == null) {
                allProducts = new ArrayList<>();
            }

            filteredProducts.clear();
            filteredProducts.addAll(allProducts);

            updateProductDisplay();
        } catch (Exception e) {
            e.printStackTrace();
            tvNoProducts.setVisibility(View.VISIBLE);
            tvNoProducts.setText("加载商品失败");
            rvProducts.setVisibility(View.GONE);
        }
    }

    // 提取更新显示的方法
    private void updateProductDisplay() {
        if (filteredProducts.isEmpty()) {
            tvNoProducts.setVisibility(View.VISIBLE);
            rvProducts.setVisibility(View.GONE);
        } else {
            tvNoProducts.setVisibility(View.GONE);
            rvProducts.setVisibility(View.VISIBLE);
        }

        if (productAdapter != null) {
            productAdapter.notifyDataSetChanged();
        }
    }

    private void loadSearchResults(String query) {
        try {
            List<Product> searchResults = db.searchProducts(query);
            
            filteredProducts.clear();
            if (searchResults != null) {
                filteredProducts.addAll(searchResults);
            }

            if (filteredProducts.isEmpty()) {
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
