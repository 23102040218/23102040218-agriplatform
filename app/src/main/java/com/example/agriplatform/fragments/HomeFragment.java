package com.example.agriplatform.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TextView;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agriplatform.R;
import com.example.agriplatform.MainActivity;
import com.example.agriplatform.adapters.ProductAdapter;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.utils.DatabaseHelper;
import com.example.agriplatform.activities.NewsActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.smarteist.autoimageslider.SliderView;
import com.smarteist.autoimageslider.SliderViewAdapter;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private DatabaseHelper db;
    private List<Product> productList = new ArrayList<>();
    private ProductAdapter productAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // 初始化视图
        RecyclerView rvCategories = view.findViewById(R.id.rv_categories);
        RecyclerView rvFeaturedProducts = view.findViewById(R.id.rv_featured_products);
        SearchView searchView = view.findViewById(R.id.search_view);
        TextView tvNewsPreview = view.findViewById(R.id.tv_news_preview);
        SliderView sliderView = view.findViewById(R.id.image_slider);

        db = new DatabaseHelper(requireContext());

        // 设置搜索功能
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // 跳转到商品列表页面并传递搜索关键词
                if (getActivity() != null && getActivity() instanceof MainActivity) {
                    MainActivity mainActivity = (MainActivity) getActivity();
                    ProductsFragment productsFragment = new ProductsFragment();
                    Bundle args = new Bundle();
                    if (getArguments() != null) {
                        args.putInt("USER_ID", getArguments().getInt("USER_ID", -1));
                        args.putString("USER_ROLE", getArguments().getString("USER_ROLE"));
                    }
                    args.putString("SEARCH_QUERY", query);
                    productsFragment.setArguments(args);
                    mainActivity.getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, productsFragment)
                            .commit();
                    // 切换到商品标签页
                    BottomNavigationView bottomNav = mainActivity.findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_products);
                    }
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // 实时搜索 - 在推荐商品列表中显示搜索结果
                if (newText.length() > 0) {
                    List<Product> searchResults = db.searchProducts(newText);
                    if (productAdapter != null) {
                        productAdapter.updateData(searchResults);
                    }
                } else if (newText.isEmpty()) {
                    if (productAdapter != null) {
                        productAdapter.updateData(productList);
                    }
                }
                return true;
            }
        });

        // 设置轮播图
        setupSlider(sliderView);

        // 设置分类RecyclerView
        setupCategories(rvCategories);

        // 设置特色产品RecyclerView
        setupFeaturedProducts(rvFeaturedProducts);

        // 设置新闻预览点击事件
        tvNewsPreview.setOnClickListener(v -> startActivity(new Intent(getActivity(), NewsActivity.class)));

        return view;
    }

    private void setupSlider(SliderView sliderView) {
        SliderAdapter adapter = new SliderAdapter();
        sliderView.setSliderAdapter(adapter);
        sliderView.setScrollTimeInSec(3);
        sliderView.setAutoCycle(true);
    }

    private void setupCategories(RecyclerView rvCategories) {
        // 分类数据
        String[] categories = {"蔬菜", "水果", "禽蛋", "粮油", "干货", "有机食品"};
        int[] categoryIcons = {
                R.drawable.ic_vegetables,
                R.drawable.ic_fruits,
                R.drawable.ic_eggs,
                R.drawable.ic_grains,
                R.drawable.ic_dried,
                R.drawable.ic_organic
        };

        // 设置RecyclerView
        rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        CategoryAdapter categoryAdapter = new CategoryAdapter(categories, categoryIcons, new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onCategoryClick(String category) {
                // 分类点击处理
                if (getActivity() instanceof MainActivity) {
                    MainActivity mainActivity = (MainActivity) getActivity();
                    ProductsFragment productsFragment = new ProductsFragment();
                    Bundle args = new Bundle();
                    if (getArguments() != null) {
                        args.putInt("USER_ID", getArguments().getInt("USER_ID", -1));
                    }
                    args.putString("CATEGORY", category); // 传递分类参数
                    productsFragment.setArguments(args);
                    mainActivity.getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, productsFragment)
                            .commit();
                    // 切换到商品标签页
                    BottomNavigationView bottomNav = mainActivity.findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_products);
                    }
                }
            }
        });
        rvCategories.setAdapter(categoryAdapter);
    }

    private void setupFeaturedProducts(RecyclerView rvFeaturedProducts) {
        productList = db.getFeaturedProducts();
        rvFeaturedProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        productAdapter = new ProductAdapter(requireContext(), productList);
        rvFeaturedProducts.setAdapter(productAdapter);

        // 设置商品点击事件
        if (productAdapter != null) {
            productAdapter.setOnItemClickListener(position -> {
                Product product = productList.get(position);
                Intent intent = new Intent(getActivity(), com.example.agriplatform.activities.ProductDetailActivity.class);
                intent.putExtra("PRODUCT_ID", product.getId());
                // 传递用户ID
                if (getArguments() != null) {
                    intent.putExtra("USER_ID", getArguments().getInt("USER_ID", -1));
                }
                startActivity(intent);
            });
        }
    }

    // 轮播图适配器
    static class SliderAdapter extends SliderViewAdapter<SliderAdapter.SliderViewHolder> {
        private final int[] images = {R.drawable.banner1, R.drawable.banner2, R.drawable.banner3};

        @Override
        public SliderViewHolder onCreateViewHolder(ViewGroup parent) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_slider, parent, false);
            return new SliderViewHolder(view);
        }

        @Override
        public void onBindViewHolder(SliderViewHolder viewHolder, int position) {
            viewHolder.imageView.setImageResource(images[position]);
        }

        @Override
        public int getCount() {
            return images.length;
        }

        static class SliderViewHolder extends SliderViewAdapter.ViewHolder {
            ImageView imageView;

            public SliderViewHolder(View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.iv_slider);
            }
        }
    }

    // 分类适配器
    static class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
        private final String[] categories;
        private final int[] icons;
        private final OnCategoryClickListener listener;

        // 分类点击接口
        public interface OnCategoryClickListener {
            void onCategoryClick(String category);
        }

        public CategoryAdapter(String[] categories, int[] icons, OnCategoryClickListener listener) {
            this.categories = categories;
            this.icons = icons;
            this.listener = listener;
        }

        @NonNull
        @Override
        public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
            return new CategoryViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
            holder.categoryName.setText(categories[position]);
            holder.categoryIcon.setImageResource(icons[position]);

            // 设置点击事件
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCategoryClick(categories[position]);
                }
            });
        }

        @Override
        public int getItemCount() {
            return categories.length;
        }

        static class CategoryViewHolder extends RecyclerView.ViewHolder {
            ImageView categoryIcon;
            TextView categoryName;

            public CategoryViewHolder(@NonNull View itemView) {
                super(itemView);
                categoryIcon = itemView.findViewById(R.id.iv_category_icon);
                categoryName = itemView.findViewById(R.id.tv_category_name);
            }
        }
    }
}