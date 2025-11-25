package com.example.agriplatform;

import android.app.Application;
import android.content.Context;
import android.util.Log;

import com.example.agriplatform.utils.DatabaseHelper;

public class AgrPlatformApplication extends Application {
    private static AgrPlatformApplication instance;
    private DatabaseHelper databaseHelper;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // 简化异常处理，避免过于复杂
        Thread.setDefaultUncaughtExceptionHandler((thread, ex) -> {
            Log.e("AgrPlatform", "未捕获的异常", ex); // 替换printStackTrace
        });

        // 初始化数据库
        try {
            databaseHelper = new DatabaseHelper(this);
            Log.d("AgrPlatform", "数据库初始化成功");
        } catch (Exception e) {
            Log.e("AgrPlatform", "数据库初始化失败", e);
        }
    }



    public static AgrPlatformApplication getInstance() {

        return instance;
    }

    public DatabaseHelper getDatabaseHelper() {
        return databaseHelper;
    }

    public static Context getContext() {
        if (instance == null) {
            throw new IllegalStateException("Application 尚未初始化");
        }
        return instance.getApplicationContext();
    }
}