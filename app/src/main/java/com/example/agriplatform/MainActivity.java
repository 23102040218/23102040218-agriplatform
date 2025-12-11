package com.example.agriplatform;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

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

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private int userId;
    private String userRole;
    private DatabaseHelper db;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setContentView(R.layout.activity_main);

        try {
            userId = getIntent().getIntExtra("USER_ID", -1);
            userRole = getIntent().getStringExtra("USER_ROLE");

            Log.d("MainActivity", "用户ID: " + userId + ", 角色: " + userRole);

            if (userId == -1 || userRole == null) {
                Log.w("MainActivity", "用户信息不完整，跳转登录");
                Toast.makeText(this, "登录信息无效，请重新登录", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            // 创建final局部变量供lambda使用
            final int currentUserId = userId;
            final String currentUserRole = userRole;

            AgrPlatformApplication app = (AgrPlatformApplication) getApplication();
            db = app.getDatabaseHelper();

            if (db == null) {
                Log.e("MainActivity", "数据库初始化失败");
                Toast.makeText(this, "数据库初始化失败，请重启应用", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // 使用final局部变量
            executor.execute(() -> {
                try {
                    User currentUser = db.getUserById(currentUserId);

                    mainHandler.post(() -> {
                        if (currentUser == null) {
                            Log.e("MainActivity", "用户不存在，ID: " + currentUserId);
                            Toast.makeText(MainActivity.this, "用户信息错误，请重新登录", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(MainActivity.this, LoginActivity.class));
                            finish();
                            return;
                        }

                        Log.d("MainActivity", "用户验证成功: " + currentUser.getName());
                        initBottomNavigation(currentUserId, currentUserRole);
                        updateCartBadge(currentUserId);
                    });
                } catch (Exception e) {
                    mainHandler.post(() -> {
                        Log.e("MainActivity", "用户验证失败", e);
                        Toast.makeText(MainActivity.this, "用户验证失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            });

        } catch (Exception e) {
            Log.e("MainActivity", "初始化总异常", e);
            Toast.makeText(this, "应用初始化失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initBottomNavigation(final int localUserId, final String localUserRole) {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        if ("merchant".equals(localUserRole)) {
            try {
                bottomNav.getMenu().clear();
                bottomNav.inflateMenu(R.menu.merchant_bottom_menu);
                loadFragment(new MerchantHomeFragment(), localUserId, localUserRole);
                Log.d("MainActivity", "商户菜单加载成功");
            } catch (Exception e) {
                Log.e("MainActivity", "商户菜单加载失败", e);
                Toast.makeText(this, "菜单配置错误，请检查资源文件", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            try {
                bottomNav.getMenu().clear();
                bottomNav.inflateMenu(R.menu.user_bottom_menu);
                loadFragment(new HomeFragment(), localUserId, localUserRole);
                Log.d("MainActivity", "普通用户菜单加载成功");
            } catch (Exception e) {
                Log.e("MainActivity", "用户菜单加载失败", e);
                Toast.makeText(this, "菜单配置错误，请检查资源文件", Toast.LENGTH_SHORT).show();
                finish();
            }
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if ("merchant".equals(localUserRole)) {
                if (itemId == R.id.nav_home) selectedFragment = new MerchantHomeFragment();
                else if (itemId == R.id.nav_products) selectedFragment = new MerchantProductsFragment();
                else if (itemId == R.id.nav_map) {
                    Intent mapIntent = new Intent(MainActivity.this, MapActivity.class);
                    mapIntent.putExtra("USER_ID", localUserId);
                    mapIntent.putExtra("IS_MERCHANT", true);
                    startActivity(mapIntent);
                    return true;
                } else if (itemId == R.id.nav_profile) selectedFragment = new ProfileFragment();
            } else {
                if (itemId == R.id.nav_home) selectedFragment = new HomeFragment();
                else if (itemId == R.id.nav_products) {
                    Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
                    if (currentFragment instanceof ProductsFragment) {
                        ProductsFragment pf = (ProductsFragment) currentFragment;
                        if (pf.getArguments() != null && pf.getArguments().containsKey("CATEGORY")) {
                            return true;
                        }
                    }
                    selectedFragment = new ProductsFragment();
                } else if (itemId == R.id.nav_cart) selectedFragment = new CartFragment();
                else if (itemId == R.id.nav_news) selectedFragment = new NewsFragment();
                else if (itemId == R.id.nav_profile) selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment, localUserId, localUserRole);
                return true;
            }
            return false;
        });
    }

    /**
     * 更新购物车角标 - 完全修复lambda表达式问题
     */
    public void updateCartBadge(final int userIdParam) {
        if (db == null) return;

        // 创建final局部变量供lambda使用
        final DatabaseHelper finalDb = db; // 对db创建final副本
        final int finalUserId = userIdParam;

        executor.execute(() -> {
            try {
                // 在lambda内部定义count变量，这样它对于内部的lambda就是effectively final的
                int count = 0;
                if (finalUserId != -1) {
                    count = finalDb.getCartItemsByUserId(finalUserId).size();
                }

                // 创建一个final的count副本供内部lambda使用
                final int finalCount = count;

                mainHandler.post(() -> {
                    BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
                    if (bottomNav == null || bottomNav.getMenu().findItem(R.id.nav_cart) == null) return;

                    if (finalCount > 0) {
                        bottomNav.getOrCreateBadge(R.id.nav_cart).setNumber(finalCount);
                    } else if (bottomNav.getBadge(R.id.nav_cart) != null) {
                        bottomNav.removeBadge(R.id.nav_cart);
                    }
                });
            } catch (Exception e) {
                Log.w("MainActivity", "更新购物车角标失败", e);
            }
        });
    }

    /**
     * 重载方法，用于onResume
     */
    public void updateCartBadge() {
        updateCartBadge(userId);
    }

    /**
     * 加载Fragment
     */
    private void loadFragment(Fragment fragment, int userId, String userRole) {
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

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (!executor.isShutdown()) {
            executor.shutdown();
        }
        mainHandler.removeCallbacksAndMessages(null);
    }
}