package com.example.agriplatform.utils;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.util.Log;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class LocationHelper {
    private static final String TAG = "LocationHelper";

    /**
     * 从地理位置获取地址
     */
    public static String getAddressFromLocation(Context context, Location location) {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(
                    location.getLatitude(), location.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                StringBuilder sb = new StringBuilder();

                if (address.getSubThoroughfare() != null) {
                    sb.append(address.getSubThoroughfare()).append(" ");
                }
                if (address.getThoroughfare() != null) {
                    sb.append(address.getThoroughfare()).append(", ");
                }
                if (address.getLocality() != null) {
                    sb.append(address.getLocality()).append(", ");
                }
                if (address.getAdminArea() != null) {
                    sb.append(address.getAdminArea());
                }

                return sb.toString();
            }
        } catch (IOException e) {
            Log.e(TAG, "获取地址时出错", e);
        }
        return String.format(Locale.getDefault(), "纬度: %.6f, 经度: %.6f",
                location.getLatitude(), location.getLongitude());
    }

    /**
     * 计算两个位置之间的距离（米）
     */
    public static float calculateDistance(Location location1, Location location2) {
        float[] results = new float[1];
        Location.distanceBetween(
                location1.getLatitude(), location1.getLongitude(),
                location2.getLatitude(), location2.getLongitude(),
                results);
        return results[0];
    }

    /**
     * 判断位置是否有效
     */
    public static boolean isValidLocation(Location location) {
        if (location == null) return false;
        return location.getLatitude() != 0 || location.getLongitude() != 0;
    }
}
