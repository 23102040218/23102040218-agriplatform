package com.example.agriplatform.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.agriplatform.R;

public class NewsFragment extends Fragment {

    private WebView webView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_news, container, false);

        webView = view.findViewById(R.id.webview);

        // 启用JavaScript
        webView.getSettings().setJavaScriptEnabled(true);

        // 设置WebViewClient以在应用内打开链接
        webView.setWebViewClient(new WebViewClient());

        // 加载农产品资讯页面
        webView.loadUrl("https://www.agri.gov.cn/");

        return view;
    }

    @Override
    public void onDestroyView() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroyView();
    }
}
