package com.example.agriplatform.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.agriplatform.R;
import com.example.agriplatform.models.NewsItem;

import java.util.List;

public class NewsAdapter extends ArrayAdapter<NewsItem> {

    private Context context;
    private List<NewsItem> newsList;

    public NewsAdapter(Context context, List<NewsItem> newsList) {
        super(context, 0, newsList);
        this.context = context;
        this.newsList = newsList;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            // 加载item布局
            view = LayoutInflater.from(context).inflate(R.layout.item_news, parent, false);
        }

        // 获取当前新闻项
        NewsItem news = newsList.get(position);

        // 绑定控件
        TextView tvTitle = view.findViewById(R.id.tv_news_title);
        TextView tvContent = view.findViewById(R.id.tv_news_content);
        TextView tvDateSource = view.findViewById(R.id.tv_news_date_source);

        // 设置数据
        tvTitle.setText(news.getTitle());
        tvContent.setText(news.getContent());
        // 拼接日期和来源（如"2023-10-01 来源：农业农村部"）
        tvDateSource.setText(String.format("%s  来源：%s", news.getDate(), news.getSource()));

        return view;
    }
}