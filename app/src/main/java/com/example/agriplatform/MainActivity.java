package com.example.agriplatform;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.agriplatform.activities.MapActivity;
import com.example.agriplatform.auth.LoginActivity;
import com.example.agriplatform.fragments.CartFragment;
import com.example.agriplatform.fragments.HomeFragment;
import com.example.agriplatform.fragments.MerchantHomeFragment;
import com.example.agriplatform.fragments.MerchantProductsFragment;
import com.example.agriplatform.fragments.NewsFragment;
import com.example.agriplatform.fragments.ProfileFragment;
import com.example.agriplatform.fragments.ProductsFragment;
import com.example.agriplatform.models.User;
import com.example.agriplatform.utils.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    private int userId;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 隐藏ActionBar，避免挡住主页面
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setContentView(R.layout.activity_main);

        try {
            // 获取用户信息
            userId = getIntent().getIntExtra("USER_ID", -1);
            userRole = getIntent().getStringExtra("USER_ROLE");

            Log.d("MainActivity", "用户ID: " + userId + ", 角色: " + userRole);

            if (userId == -1 || userRole == null) {
                Log.w("MainActivity", "用户信息不完整，跳转到登录页面");
                Toast.makeText(this, "登录信息无效，请重新登录", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            // 使用 Application 中的 DatabaseHelper
            AgrPlatformApplication app = (AgrPlatformApplication) getApplication();
            DatabaseHelper db = app.getDatabaseHelper();

            if (db == null) {
                Log.e("MainActivity", "数据库未初始化");
                Toast.makeText(this, "数据库初始化失败，请重启应用", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // 验证用户是否存在
            User currentUser = db.getUserById(userId);
            if (currentUser == null) {
                Log.e("MainActivity", "用户不存在，ID: " + userId);
                Toast.makeText(this, "用户信息错误，请重新登录", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            Log.d("MainActivity", "用户验证成功: " + currentUser.getName());

            // 设置底部导航
            BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

            // 根据角色设置不同的导航
            if ("merchant".equals(userRole)) {
                // 检查商户菜单资源是否存在
                try {
                    bottomNav.getMenu().clear();
                    bottomNav.inflateMenu(R.menu.merchant_bottom_menu);
                    loadFragment(new MerchantHomeFragment());
                    Log.d("MainActivity", "商户菜单加载成功");
                } catch (Exception e) {
                    Log.e("MainActivity", "商户菜单资源不存在或加载失败", e);
                    Toast.makeText(this, "菜单配置错误，请检查资源文件", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
            } else {
                // 检查用户菜单资源是否存在
                try {
                    bottomNav.getMenu().clear();
                    bottomNav.inflateMenu(R.menu.user_bottom_menu);
                    loadFragment(new HomeFragment());
                    Log.d("MainActivity", "用户菜单加载成功");
                } catch (Exception e) {
                    Log.e("MainActivity", "用户菜单资源不存在或加载失败", e);
                    Toast.makeText(this, "菜单配置错误，请检查资源文件", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
            }

            // 使用lambda表达式替换匿名内部类
            bottomNav.setOnItemSelectedListener(item -> {
                Fragment selectedFragment = null;
                int itemId = item.getItemId();

                if ("merchant".equals(userRole)) {
                    // 商户导航
                    if (itemId == R.id.nav_home) {
                        selectedFragment = new MerchantHomeFragment();
                    } else if (itemId == R.id.nav_products) {
                        selectedFragment = new MerchantProductsFragment();
                    } else if (itemId == R.id.nav_map) {
                        // 跳转到地图页面
                        Intent mapIntent = new Intent(MainActivity.this, MapActivity.class);
                        mapIntent.putExtra("USER_ID", userId);
                        mapIntent.putExtra("IS_MERCHANT", true);
                        startActivity(mapIntent);
                        return true;
                    } else if (itemId == R.id.nav_profile) {
                        selectedFragment = new ProfileFragment();
                    }
                } else {
                    // 普通用户导航
                    if (itemId == R.id.nav_home) {
                        selectedFragment = new HomeFragment();
                    } else if (itemId == R.id.nav_products) {
                        selectedFragment = new ProductsFragment();
                    } else if (itemId == R.id.nav_cart) {
                        selectedFragment = new CartFragment();
                    } else if (itemId == R.id.nav_news) {
                        selectedFragment = new NewsFragment();
                    } else if (itemId == R.id.nav_profile) {
                        selectedFragment = new ProfileFragment();
                    }
                }

                if (selectedFragment != null) {
                    loadFragment(selectedFragment);
                    return true;
                }
                return false;
            });

        } catch (Exception e) {
            Log.e("MainActivity", "初始化失败", e);
            String errorMessage = "应用初始化失败: " + e.getMessage();
            Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void loadFragment(Fragment fragment) {
        try {
            Bundle args = new Bundle();
            args.putInt("USER_ID", userId);
            args.putString("USER_ROLE", userRole);
            fragment.setArguments(args);

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        } catch (Exception e) {
            Log.e("MainActivity", "加载Fragment失败", e);
            Toast.makeText(this, "页面加载失败", Toast.LENGTH_SHORT).show();
        }
    }
}