package com.example.agriplatform.utils;

import java.util.Locale; // 导入Locale类

// 1. 重命名类为 AppTextUtils，避免与系统类冲突
public class AppTextUtils {

    /**
     * 检查字符串是否为空或只包含空白字符
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 格式化手机号显示（如：138****1234）
     */
    public static String formatPhoneNumber(String phoneNumber) {
        // 2. 使用自己的 isBlank 方法，功能更强且无歧义
        if (isBlank(phoneNumber) || phoneNumber.length() < 11) {
            return phoneNumber;
        }
        return phoneNumber.substring(0, 3) + "****" + phoneNumber.substring(7);
    }

    /**
     * 格式化价格显示
     */
    public static String formatPrice(double price) {
        // 5. 明确指定 Locale.CHINA，确保价格格式在所有设备上一致
        return String.format(Locale.CHINA, "¥%.2f", price);
    }
}