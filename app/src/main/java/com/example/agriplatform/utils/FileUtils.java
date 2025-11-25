package com.example.agriplatform.utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FileUtils {
    private static final String TAG = "FileUtils";

    /**
     * 保存图片到公共图片目录
     */
    public static Uri saveImageToPublicDirectory(Context context, Bitmap bitmap, String fileName) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ 使用 MediaStore API
            return saveImageToMediaStore(context, bitmap, fileName);
        } else {
            // Android 9 及以下使用传统方式
            return saveImageToExternalStorage(context, bitmap, fileName);
        }
    }

    /**
     * Android 10+ 保存图片到 MediaStore
     */
    private static Uri saveImageToMediaStore(Context context, Bitmap bitmap, String fileName) {
        ContentResolver resolver = context.getContentResolver();
        ContentValues contentValues = new ContentValues();

        // 设置文件名
        if (fileName == null || fileName.isEmpty()) {
            fileName = "agri_image_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".jpg";
        }

        contentValues.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        contentValues.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        contentValues.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AgriPlatform");

        Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);

        if (imageUri != null) {
            try (OutputStream out = resolver.openOutputStream(imageUri)) {
                if (out != null) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
                    out.flush();
                    Log.d(TAG, "Image saved successfully to MediaStore: " + imageUri.toString());
                    return imageUri;
                }
            } catch (IOException e) {
                Log.e(TAG, "Error saving image to MediaStore", e);
                // 删除失败的记录
                resolver.delete(imageUri, null, null);
            }
        }
        return null;
    }

    /**
     * Android 9 及以下保存图片到外部存储
     */
    private static Uri saveImageToExternalStorage(Context context, Bitmap bitmap, String fileName) {
        // 这里可以使用传统的文件保存方式
        // 但为了代码统一，建议也使用 MediaStore
        return saveImageToMediaStore(context, bitmap, fileName);
    }

    /**
     * 获取图片的 URI 路径（用于显示）
     */
    public static String getRealPathFromUri(Context context, Uri uri) {
        if (uri == null) return null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ 直接使用 URI
            return uri.toString();
        } else {
            // Android 9 及以下可能需要解析真实路径
            // 这里简化处理，直接返回 URI 字符串
            return uri.toString();
        }
    }
}
