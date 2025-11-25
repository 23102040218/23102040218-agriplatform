package com.example.agriplatform.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.agriplatform.R;
import com.example.agriplatform.adapters.NewsAdapter;
import com.example.agriplatform.models.NewsItem;

import java.util.ArrayList;
import java.util.List;

public class NewsActivity extends AppCompatActivity {

    private ListView lvNews;
    private EditText etSearch;
    private Button btnSearch;
    private TextView tvNoResult;
    private NewsAdapter newsAdapter;
    private List<NewsItem> allNews; // 所有新闻数据
    private List<NewsItem> filteredNews; // 筛选后的新闻

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news);

        // 启用返回按钮
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("最新资讯");
        }

        // 初始化视图
        lvNews = findViewById(R.id.lv_news);
        etSearch = findViewById(R.id.et_search_news);
        btnSearch = findViewById(R.id.btn_search_news);
        tvNoResult = findViewById(R.id.tv_no_news); // 需要在activity_news.xml中新增此控件

        // 模拟新闻数据（实际项目中可从网络或数据库获取）
        initNewsData();

        // 初始化适配器
        filteredNews = new ArrayList<>(allNews);
        newsAdapter = new NewsAdapter(this, filteredNews);
        lvNews.setAdapter(newsAdapter);

        // 搜索按钮点击事件
        btnSearch.setOnClickListener(v -> performSearch());

        // 列表项点击事件（可跳转到新闻详情页）
        lvNews.setOnItemClickListener((parent, view, position, id) -> {
            NewsItem news = filteredNews.get(position);
            // 此处可跳转至新闻详情页，传递news.getId()等数据
            // Intent intent = new Intent(NewsActivity.this, NewsDetailActivity.class);
            // intent.putExtra("NEWS_ID", news.getId());
            // startActivity(intent);
        });
    }

    // 初始化模拟新闻数据
    private void initNewsData() {
        allNews = new ArrayList<>();
        allNews.add(new NewsItem(1,
                "2023年全国秋收进度已超八成",
                "据农业农村部数据，截至10月中旬，全国秋收农作物已收获超80%，秋粮丰收在望...",
                "2023-10-15",
                "农业农村部官网"));
        allNews.add(new NewsItem(2,
                "新修订《农产品质量安全法》正式实施",
                "新版《农产品质量安全法》强化了生产者责任，完善了监管制度，将于11月1日起实施...",
                "2023-10-10",
                "央视新闻"));
        allNews.add(new NewsItem(3,
                "多地推广智慧农业技术，助力增产增收",
                "在山东、河南等地，无人机植保、物联网监测等智慧农业技术广泛应用，大幅提升生产效率...",
                "2023-10-05",
                "农民日报"));
    }

    // 执行搜索逻辑
    private void performSearch() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        filteredNews.clear();

        if (query.isEmpty()) {
            // 搜索为空时显示全部新闻
            filteredNews.addAll(allNews);
        } else {
            // 根据标题或内容筛选
            for (NewsItem news : allNews) {
                if (news.getTitle().toLowerCase().contains(query) ||
                        news.getContent().toLowerCase().contains(query)) {
                    filteredNews.add(news);
                }
            }
        }

        // 显示无结果提示
        if (filteredNews.isEmpty()) {
            tvNoResult.setVisibility(View.VISIBLE);
            lvNews.setVisibility(View.GONE);
        } else {
            tvNoResult.setVisibility(View.GONE);
            lvNews.setVisibility(View.VISIBLE);
        }

        newsAdapter.notifyDataSetChanged();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // 返回上一页
        return true;
    }
}