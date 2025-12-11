package com.example.agriplatform.activities;

import android.os.Bundle;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agriplatform.R;
import com.example.agriplatform.adapters.ProductAdapter;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.utils.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private SearchView searchView;
    private RecyclerView rvResults;
    private TextView tvNoResults;
    private ProductAdapter adapter;
    private DatabaseHelper db;
    private List<Product> results = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("搜索商品");
        }

        searchView = findViewById(R.id.search_view);
        rvResults = findViewById(R.id.rv_search_results);
        tvNoResults = findViewById(R.id.tv_no_results_search);

        db = new DatabaseHelper(this);

        adapter = new ProductAdapter(this, results);
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(adapter);

        adapter.setOnItemClickListener(position -> {
            Product p = results.get(position);
            android.content.Intent intent = new android.content.Intent(SearchActivity.this, com.example.agriplatform.activities.ProductDetailActivity.class);
            intent.putExtra("PRODUCT_ID", p.getId());
            intent.putExtra("USER_ID", getIntent().getIntExtra("USER_ID", -1));
            startActivity(intent);
        });

        String initial = getIntent().getStringExtra("SEARCH_QUERY");
        if (initial != null && !initial.isEmpty()) {
            performSearch(initial);
            searchView.setQuery(initial, false);
            searchView.clearFocus();
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText == null || newText.isEmpty()) {
                    results.clear();
                    adapter.notifyDataSetChanged();
                    tvNoResults.setText("请输入关键词");
                    return true;
                }
                performSearch(newText);
                return true;
            }
        });
    }

    private void performSearch(String query) {
        List<Product> list = db.searchProducts(query);
        results.clear();
        if (list != null) results.addAll(list);

        if (results.isEmpty()) {
            tvNoResults.setText("未找到相关商品");
            tvNoResults.setVisibility(android.view.View.VISIBLE);
            rvResults.setVisibility(android.view.View.GONE);
        } else {
            tvNoResults.setVisibility(android.view.View.GONE);
            rvResults.setVisibility(android.view.View.VISIBLE);
        }
        adapter.updateData(results);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
