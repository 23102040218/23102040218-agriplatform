package com.example.agriplatform.fragments;

import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.example.agriplatform.R;
import com.example.agriplatform.utils.NetworkUtils;

public class NewsFragment extends Fragment {

    private WebView webView;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_news, container, false);

        webView = view.findViewById(R.id.webview);
        // 确保布局文件中有 progressBar
        progressBar = view.findViewById(R.id.progressBar);

        setupWebView();
        loadNewsContent();

        return view;
    }

    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();

        // 谨慎启用 JavaScript，只在必要时启用
        webSettings.setJavaScriptEnabled(false); // 默认禁用，需要时再启用

        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);

        // 设置WebViewClient
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                if (progressBar != null) {
                    progressBar.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }
            }

            // 使用新的 onReceivedError 方法（API 23+）
            @RequiresApi(api = Build.VERSION_CODES.M)
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }
                if (request.isForMainFrame()) {
                    loadLocalNewsContent();
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "加载失败: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            // 兼容旧版本的方法（API < 23）
            @SuppressWarnings("deprecation")
            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                if (progressBar != null) {
                    progressBar.setVisibility(View.GONE);
                }
                loadLocalNewsContent();
                if (getContext() != null) {
                    Toast.makeText(getContext(), "加载失败: " + description, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadNewsContent() {
        if (getContext() != null && NetworkUtils.isNetworkAvailable(getContext())) {
            // 只在必要时启用 JavaScript
            webView.getSettings().setJavaScriptEnabled(true);

            // 加载在线资讯 - 使用备用农业网站
            String newsUrl = "https://www.agri.cn/"; // 中国农业信息网
            webView.loadUrl(newsUrl);
        } else {
            // 无网络时加载本地内容，禁用 JavaScript
            webView.getSettings().setJavaScriptEnabled(false);
            loadLocalNewsContent();
            if (getContext() != null) {
                Toast.makeText(getContext(), "网络不可用，显示本地内容", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadLocalNewsContent() {
        String localHtml = "<!DOCTYPE html>" +
                "<html lang='zh-CN'>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "<title>农业资讯</title>" +
                "<style>" +
                "body { font-family: 'Microsoft YaHei', sans-serif; margin: 20px; background-color: #f5f5f5; }" +
                ".container { max-width: 800px; margin: 0 auto; background: white; padding: 20px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }" +
                "h1 { color: #2e7d32; text-align: center; border-bottom: 2px solid #4caf50; padding-bottom: 10px; }" +
                ".news-item { margin: 15px 0; padding: 15px; border-left: 4px solid #4caf50; background-color: #f1f8e9; }" +
                ".news-title { font-weight: bold; color: #1b5e20; margin-bottom: 5px; }" +
                ".news-date { color: #666; font-size: 0.9em; }" +
                ".news-content { margin-top: 10px; line-height: 1.6; }" +
                ".error-message { background-color: #ffebee; color: #c62828; padding: 15px; border-radius: 5px; text-align: center; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "<h1>农业资讯</h1>" +

                "<div class='error-message'>" +
                "<p>当前网络不可用，请检查网络连接后重试</p>" +
                "<p>最新农业政策信息将在此展示</p>" +
                "</div>" +

                "<div class='news-item'>" +
                "<div class='news-title'>中央一号文件发布：全面推进乡村振兴</div>" +
                "<div class='news-date'>2024-02-01</div>" +
                "<div class='news-content'>近日，中央一号文件正式发布，提出要全面推进乡村振兴，加快农业农村现代化...</div>" +
                "</div>" +

                "<div class='news-item'>" +
                "<div class='news-title'>农业农村部：确保粮食产量稳定在1.3万亿斤以上</div>" +
                "<div class='news-date'>2024-01-28</div>" +
                "<div class='news-content'>农业农村部相关负责人表示，将采取多项措施确保粮食生产稳定...</div>" +
                "</div>" +

                "<div class='news-item'>" +
                "<div class='news-title'>智慧农业助力农业现代化发展</div>" +
                "<div class='news-date'>2024-01-25</div>" +
                "<div class='news-content'>随着物联网、大数据等技术的应用，智慧农业正在改变传统农业生产方式...</div>" +
                "</div>" +

                "<div class='news-item'>" +
                "<div class='news-title'>绿色农业发展政策解读</div>" +
                "<div class='news-date'>2024-01-20</div>" +
                "<div class='news-content'>国家出台多项政策支持绿色农业发展，推动农业可持续发展...</div>" +
                "</div>" +

                "<div class='news-item'>" +
                "<div class='news-title'>农产品电商助力农民增收</div>" +
                "<div class='news-date'>2024-01-15</div>" +
                "<div class='news-content'>农产品电商平台为农民提供了新的销售渠道，有效促进了农民增收...</div>" +
                "</div>" +

                "</div>" +
                "</body>" +
                "</html>";

        webView.loadDataWithBaseURL(null, localHtml, "text/html", "UTF-8", null);
    }

    @Override
    public void onDestroyView() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroyView();
    }
}