package com.example.agriplatform.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.util.Log;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;


/**
 * 简单的图片加载器，支持内存缓存和异步加载
 */
public class ImageLoader {
    private static ImageLoader instance;
    private LruCache<String, Bitmap> memoryCache;
    private Executor executor = Executors.newFixedThreadPool(3);

    private ImageLoader(Context context) {
        // 获取应用最大可用内存
        int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
        // 使用1/8的可用内存作为缓存大小
        int cacheSize = maxMemory / 8;

        memoryCache = new LruCache<String, Bitmap>(cacheSize) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                // 返回Bitmap对象的大小，单位为KB
                return bitmap.getByteCount() / 1024;
            }
        };
    }

    public static synchronized ImageLoader getInstance(Context context) {
        if (instance == null) {
            instance = new ImageLoader(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * 从内存缓存中获取Bitmap
     */
    public Bitmap getBitmapFromMemoryCache(String key) {
        return memoryCache.get(key);
    }

    /**
     * 将Bitmap添加到内存缓存
     */
    public void addBitmapToMemoryCache(String key, Bitmap bitmap) {
        if (getBitmapFromMemoryCache(key) == null && bitmap != null) {
            memoryCache.put(key, bitmap);
        }
    }

    /**
     * 显示图片
     */
    public void displayImage(String imageUrl, ImageView imageView) {
        displayImage(imageUrl, imageView, null);
    }

    /**
     * 显示图片，支持默认图片
     */
    public void displayImage(String imageUrl, ImageView imageView, Bitmap defaultBitmap) {
        // 先设置默认图片
        if (defaultBitmap != null) {
            imageView.setImageBitmap(defaultBitmap);
        }

        if (imageUrl == null || imageUrl.isEmpty()) {
            return;
        }

        // 从内存缓存中获取
        Bitmap bitmap = getBitmapFromMemoryCache(imageUrl);
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        } else {
            // 异步加载图片
            BitmapWorkerTask task = new BitmapWorkerTask(imageView);
            task.executeOnExecutor(executor, imageUrl);
        }
    }

    /**
     * 异步加载图片的任务
     */
    private class BitmapWorkerTask extends AsyncTask<String, Void, Bitmap> {
        private ImageView imageView;
        private String imageUrl;

        public BitmapWorkerTask(ImageView imageView) {
            this.imageView = imageView;
        }

        @Override
        protected Bitmap doInBackground(String... params) {
            imageUrl = params[0];
            return downloadBitmap(imageUrl);
        }

        @Override
        protected void onPostExecute(Bitmap bitmap) {
            if (bitmap != null) {
                // 添加到内存缓存
                addBitmapToMemoryCache(imageUrl, bitmap);

                // 更新ImageView
                ImageView imageView = this.imageView;
                if (imageView != null) {
                    imageView.setImageBitmap(bitmap);
                }
            }
        }

        /**
         * 从网络下载Bitmap
         */
        private Bitmap downloadBitmap(String urlString) {
            HttpURLConnection urlConnection = null;
            InputStream inputStream = null;
            try {
                URL url = new URL(urlString);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setConnectTimeout(5000);
                urlConnection.setReadTimeout(5000);
                inputStream = urlConnection.getInputStream();
                return BitmapFactory.decodeStream(inputStream);
            } catch (IOException e) {
                Log.e("ImageLoader", "下载图片失败: " + urlString, e);
                return null;
            } finally {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (IOException e) {
                        Log.e("ImageLoader", "关闭输入流失败", e);
                    }
                }
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
            }
        }
    }

    /**
     * 清除内存缓存
     */
    public void clearMemoryCache() {
        memoryCache.evictAll();
    }

    /**
     * 获取缓存大小
     */
    public int getCacheSize() {
        return memoryCache.size();
    }

    /**
     * 获取缓存最大容量
     */
    public int getCacheMaxSize() {
        return memoryCache.maxSize();
    }
}
