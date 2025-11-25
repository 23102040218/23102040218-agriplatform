package com.example.agriplatform.models;

public class NewsItem {
    private int id;
    private String title;       // 新闻标题
    private String content;     // 新闻内容
    private String date;        // 发布日期
    private String source;      // 来源（如"农业农村部官网"）

    // 构造函数
    public NewsItem(int id, String title, String content, String date, String source) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.date = date;
        this.source = source;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getDate() { return date; }
    public String getSource() { return source; }
}