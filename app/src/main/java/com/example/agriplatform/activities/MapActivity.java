package com.example.agriplatform.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;
import com.amap.api.maps2d.AMap;
import com.amap.api.maps2d.CameraUpdateFactory;
import com.amap.api.maps2d.MapView;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.maps2d.model.MarkerOptions;
import com.amap.api.maps2d.model.MyLocationStyle;
import com.amap.api.services.core.AMapException;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.geocoder.GeocodeAddress;
import com.amap.api.services.geocoder.GeocodeQuery;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;
import com.example.agriplatform.R;
import com.example.agriplatform.models.User;
import com.example.agriplatform.utils.DatabaseHelper;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapActivity extends AppCompatActivity implements
        GeocodeSearch.OnGeocodeSearchListener, PoiSearch.OnPoiSearchListener {

    private MapView mapView;
    private AMap aMap;
    private AMapLocationClient locationClient;
    private DatabaseHelper db;
    private int userId;
    private boolean isMerchantMode;
    
    // 搜索相关
    private EditText etSearch;
    private ImageButton btnSearch;
    private GeocodeSearch geocodeSearch;
    private PoiSearch poiSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 隐藏ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setContentView(R.layout.activity_map);

        // 获取用户ID和模式
        userId = getIntent().getIntExtra("USER_ID", -1);
        isMerchantMode = getIntent().getBooleanExtra("IS_MERCHANT", false);

        if (userId == -1) {
            Toast.makeText(this, "用户未登录", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = new DatabaseHelper(this);

        // 初始化搜索组件
        etSearch = findViewById(R.id.et_search);
        btnSearch = findViewById(R.id.btn_search);
        
        // 初始化搜索服务
        try {
            geocodeSearch = new GeocodeSearch(this);
            geocodeSearch.setOnGeocodeSearchListener(this);
        } catch (AMapException e) {
            Log.e("MapActivity", "初始化地理编码搜索失败", e);
        }

        // 设置搜索按钮点击事件
        btnSearch.setOnClickListener(v -> {
            String keyword = etSearch.getText().toString().trim();
            if (keyword.isEmpty()) {
                Toast.makeText(this, "请输入搜索关键词", Toast.LENGTH_SHORT).show();
                return;
            }
            performSearch(keyword);
        });

        // 初始化地图
        mapView = findViewById(R.id.map);
        if (mapView != null) {
            mapView.onCreate(savedInstanceState);
            aMap = mapView.getMap();
            
            if (aMap == null) {
                Toast.makeText(this, "地图初始化失败，请检查高德地图 SDK 配置", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // 检查权限并设置地图
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                requestLocationPermission();
            } else {
                if (isMerchantMode) {
                    setupMerchantMap();
                } else {
                    setupUserMap();
                }
            }
        } else {
            Toast.makeText(this, "地图组件未找到", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /**
     * 执行搜索
     */
    private void performSearch(String keyword) {
        try {
            // 先尝试地理编码（地址转坐标）
            GeocodeQuery query = new GeocodeQuery(keyword, ""); // 第二个参数是城市，空字符串表示全国
            geocodeSearch.getFromLocationNameAsyn(query);
        } catch (Exception e) {
            Log.e("MapActivity", "搜索失败", e);
            Toast.makeText(this, "搜索失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 地理编码查询回调（地址转坐标）
     */
    @Override
    public void onGeocodeSearched(GeocodeResult result, int rCode) {
        if (rCode == AMapException.CODE_AMAP_SUCCESS) {
            if (result != null && result.getGeocodeAddressList() != null
                    && result.getGeocodeAddressList().size() > 0) {
                GeocodeAddress address = result.getGeocodeAddressList().get(0);
                LatLonPoint latLonPoint = address.getLatLonPoint();
                LatLng latLng = new LatLng(latLonPoint.getLatitude(), latLonPoint.getLongitude());
                
                // 清除之前的标记
                aMap.clear();
                
                // 添加搜索结果标记
                aMap.addMarker(new MarkerOptions()
                        .position(latLng)
                        .title(address.getFormatAddress())
                        .snippet("搜索位置"));
                
                // 移动地图到搜索结果位置
                aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
                
                Toast.makeText(this, "找到位置: " + address.getFormatAddress(), Toast.LENGTH_SHORT).show();
            } else {
                // 如果地理编码没找到，尝试POI搜索
                performPoiSearch(etSearch.getText().toString().trim());
            }
        } else {
            // 如果地理编码失败，尝试POI搜索
            performPoiSearch(etSearch.getText().toString().trim());
        }
    }

    /**
     * 逆地理编码查询回调（坐标转地址）
     */
    @Override
    public void onRegeocodeSearched(RegeocodeResult result, int rCode) {
        // 逆地理编码暂不使用
    }

    /**
     * POI搜索（兴趣点搜索）
     */
    private void performPoiSearch(String keyword) {
        try {
            PoiSearch.Query query = new PoiSearch.Query(keyword, "", ""); // 第二个参数是类型，第三个是城市
            query.setPageSize(10); // 设置每页最多返回10条结果
            query.setPageNum(1); // 设置查询页码
            
            poiSearch = new PoiSearch(this, query);
            poiSearch.setOnPoiSearchListener(this);
            poiSearch.searchPOIAsyn();
        } catch (AMapException e) {
            Log.e("MapActivity", "POI搜索失败", e);
            Toast.makeText(this, "搜索失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * POI搜索回调
     */
    @Override
    public void onPoiSearched(PoiResult poiResult, int rCode) {
        if (rCode == AMapException.CODE_AMAP_SUCCESS) {
            if (poiResult != null && poiResult.getPois() != null && poiResult.getPois().size() > 0) {
                // 清除之前的标记
                aMap.clear();
                
                // 显示第一个结果
                PoiItem poiItem = poiResult.getPois().get(0);
                LatLonPoint latLonPoint = poiItem.getLatLonPoint();
                LatLng latLng = new LatLng(latLonPoint.getLatitude(), latLonPoint.getLongitude());
                
                // 添加标记
                aMap.addMarker(new MarkerOptions()
                        .position(latLng)
                        .title(poiItem.getTitle())
                        .snippet(poiItem.getSnippet()));
                
                // 移动地图到搜索结果位置
                aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
                
                Toast.makeText(this, "找到: " + poiItem.getTitle(), Toast.LENGTH_SHORT).show();
                
                // 如果有多个结果，可以在地图上显示所有结果
                if (poiResult.getPois().size() > 1) {
                    for (int i = 1; i < Math.min(poiResult.getPois().size(), 10); i++) {
                        PoiItem item = poiResult.getPois().get(i);
                        LatLonPoint point = item.getLatLonPoint();
                        LatLng location = new LatLng(point.getLatitude(), point.getLongitude());
                        aMap.addMarker(new MarkerOptions()
                                .position(location)
                                .title(item.getTitle())
                                .snippet(item.getSnippet()));
                    }
                }
            } else {
                Toast.makeText(this, "未找到相关位置", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "搜索失败，错误码: " + rCode, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPoiItemSearched(PoiItem poiItem, int rCode) {
        // 单个POI详情搜索回调，暂不使用
    }

    private void setupMerchantMap() {
        if (aMap == null) {
            return;
        }
        
        try {
            // 设置定位样式
            MyLocationStyle locationStyle = new MyLocationStyle();
            locationStyle.myLocationIcon(null); // 设置小蓝点的图标
            locationStyle.strokeColor(android.graphics.Color.TRANSPARENT); // 设置圆形的边框颜色
            locationStyle.radiusFillColor(android.graphics.Color.argb(0, 0, 0, 180)); // 设置圆形的填充颜色
            locationStyle.strokeWidth(0f); // 设置圆形的边框粗细
            aMap.setMyLocationStyle(locationStyle);
            aMap.setMyLocationEnabled(true); // 设置为true表示显示定位层并可触发定位，false表示隐藏定位层并不可触发定位，默认是false
            aMap.getUiSettings().setMyLocationButtonEnabled(true); // 设置默认定位按钮是否显示
            aMap.getUiSettings().setZoomControlsEnabled(true); // 设置缩放控件

            // 初始化定位
            initLocation();

        } catch (SecurityException e) {
            Log.e("MapActivity", "位置权限错误", e);
            Toast.makeText(this, "位置权限错误", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("MapActivity", "设置商户地图失败", e);
            Toast.makeText(this, "地图设置失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void initLocation() {
        // 初始化定位
        try {
            locationClient = new AMapLocationClient(getApplicationContext());
            // 设置定位回调监听
            locationClient.setLocationListener(new AMapLocationListener() {
                @Override
                public void onLocationChanged(AMapLocation aMapLocation) {
                    if (aMapLocation != null) {
                        if (aMapLocation.getErrorCode() == 0) {
                            // 定位成功
                            double latitude = aMapLocation.getLatitude();
                            double longitude = aMapLocation.getLongitude();
                            LatLng currentLatLng = new LatLng(latitude, longitude);

                            // 添加标记
                            aMap.addMarker(new MarkerOptions()
                                    .position(currentLatLng)
                                    .title("当前位置"));

                            // 移动地图到当前位置
                            aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15));

                            // 保存位置到数据库
                            Location location = new Location("amap");
                            location.setLatitude(latitude);
                            location.setLongitude(longitude);
                            saveMerchantLocation(location);

                            // 停止定位
                            locationClient.stopLocation();
                        } else {
                            // 定位失败
                            String errorInfo = "定位失败，错误码：" + aMapLocation.getErrorCode() + "，错误信息：" + aMapLocation.getErrorInfo();
                            Log.e("MapActivity", errorInfo);
                            Toast.makeText(MapActivity.this, "定位失败：" + aMapLocation.getErrorInfo(), Toast.LENGTH_LONG).show();
                            
                            // 显示默认位置
                            LatLng defaultLocation = new LatLng(39.9042, 116.4074);
                            aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
                        }
                    }
                }
            });

            // 初始化定位参数
            AMapLocationClientOption locationOption = new AMapLocationClientOption();
            // 设置定位模式为高精度模式，Battery_Saving为低功耗模式，Device_Sensors是仅设备模式
            locationOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
            // 设置是否返回地址信息（默认返回地址信息）
            locationOption.setNeedAddress(true);
            // 设置是否只定位一次,默认为false
            locationOption.setOnceLocation(true);
            // 设置是否强制刷新WIFI，默认为强制刷新
            locationOption.setWifiActiveScan(true);
            // 设置是否允许模拟位置,默认为false，不允许模拟位置
            locationOption.setMockEnable(false);
            // 设置定位间隔,单位毫秒,默认为2000ms
            locationOption.setInterval(2000);
            // 给定位客户端对象设置定位参数
            locationClient.setLocationOption(locationOption);
            // 启动定位
            locationClient.startLocation();
        } catch (Exception e) {
            Log.e("MapActivity", "初始化定位失败", e);
            Toast.makeText(this, "定位服务初始化失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveMerchantLocation(Location location) {
        User user = db.getUserById(userId);
        if (user != null) {
            user.setLatitude(location.getLatitude());
            user.setLongitude(location.getLongitude());
            user.setAddress(getAddressFromLocation(location));

            boolean success = db.updateUserLocation(user);
            if (success) {
                Toast.makeText(this, "位置已更新", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getAddressFromLocation(Location location) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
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
            Log.e("MapActivity", "获取地址时出错", e);
        }
        return String.format(Locale.getDefault(), "纬度: %.6f, 经度: %.6f",
                location.getLatitude(), location.getLongitude());
    }

    private void setupUserMap() {
        if (aMap == null) {
            return;
        }
        
        try {
            aMap.getUiSettings().setZoomControlsEnabled(true);
            
            // 显示所有商户位置
            List<User> merchants = db.getAllMerchants();

            if (merchants != null && !merchants.isEmpty()) {
                for (User merchant : merchants) {
                    if (merchant != null && merchant.getLatitude() != 0 && merchant.getLongitude() != 0) {
                        LatLng merchantLocation = new LatLng(merchant.getLatitude(), merchant.getLongitude());
                        aMap.addMarker(new MarkerOptions()
                                .position(merchantLocation)
                                .title(merchant.getName())
                                .snippet(merchant.getAddress()));
                    }
                }

                // 如果有商户，移动到第一个商户位置
                if (merchants.get(0).getLatitude() != 0) {
                    LatLng firstMerchant = new LatLng(
                            merchants.get(0).getLatitude(),
                            merchants.get(0).getLongitude());
                    aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(firstMerchant, 12));
                } else {
                    // 默认位置（例如北京）
                    LatLng defaultLocation = new LatLng(39.9042, 116.4074);
                    aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
                }
            } else {
                // 默认位置（例如北京）
                LatLng defaultLocation = new LatLng(39.9042, 116.4074);
                aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
            }
        } catch (Exception e) {
            Log.e("MapActivity", "设置用户地图失败", e);
            Toast.makeText(this, "地图设置失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            boolean granted = false;
            if (grantResults.length > 0) {
                // 检查是否至少有一个位置权限被授予
                for (int i = 0; i < grantResults.length; i++) {
                    if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                        granted = true;
                        break;
                    }
                }
            }
            
            if (granted && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                if (isMerchantMode) {
                    setupMerchantMap();
                } else {
                    setupUserMap();
                }
            } else {
                Toast.makeText(this, "位置权限被拒绝，部分功能可能无法使用", Toast.LENGTH_LONG).show();
                // 如果没有权限，至少显示用户地图（商户位置）
                if (!isMerchantMode) {
                    setupUserMap();
                } else {
                    // 商户模式需要位置权限，显示提示
                    Toast.makeText(this, "商户模式需要位置权限，请前往设置中授予", Toast.LENGTH_LONG).show();
                    // 显示默认位置
                    if (aMap != null) {
                        LatLng defaultLocation = new LatLng(39.9042, 116.4074);
                        aMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
                    }
                }
            }
        }
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                    Manifest.permission.ACCESS_FINE_LOCATION)) {
                // 显示权限请求说明
                new android.app.AlertDialog.Builder(this)
                        .setTitle("位置权限")
                        .setMessage("需要位置权限来提供地图服务。请在设置中授予位置权限。")
                        .setPositiveButton("确定", (dialog, which) -> {
                            // 请求位置权限
                            ActivityCompat.requestPermissions(MapActivity.this,
                                    new String[]{
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                    }, 1);
                        })
                        .setNegativeButton("取消", (dialog, which) -> {
                            // 即使没有权限，也显示地图（用户模式）
                            if (!isMerchantMode) {
                                setupUserMap();
                            } else {
                                Toast.makeText(this, "商户模式需要位置权限", Toast.LENGTH_LONG).show();
                            }
                        })
                        .show();
            } else {
                // 直接请求权限
                ActivityCompat.requestPermissions(this,
                        new String[]{
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        }, 1);
            }
        } else {
            if (isMerchantMode) {
                setupMerchantMap();
            } else {
                setupUserMap();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause();
        }
        if (locationClient != null) {
            locationClient.stopLocation();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) {
            mapView.onSaveInstanceState(outState);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationClient != null) {
            locationClient.onDestroy();
        }
        if (mapView != null) {
            mapView.onDestroy();
        }
    }
}

