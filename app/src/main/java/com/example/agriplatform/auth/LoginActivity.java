package com.example.agriplatform.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.agriplatform.AgrPlatformApplication;
import com.example.agriplatform.MainActivity;
import com.example.agriplatform.R;
import com.example.agriplatform.models.User;
import com.example.agriplatform.utils.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private RadioGroup rgRole;
    private Button btnLogin, btnRegister;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 初始化视图
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        rgRole = findViewById(R.id.rg_role);
        btnLogin = findViewById(R.id.btn_login);
        btnRegister = findViewById(R.id.btn_register);

        // 从Application获取DatabaseHelper
        try {
            AgrPlatformApplication app = (AgrPlatformApplication) getApplication();
            db = app.getDatabaseHelper();

            if (db == null) {
                Toast.makeText(this, "数据库初始化失败，请重启应用", Toast.LENGTH_SHORT).show();
                Log.e("LoginActivity", "DatabaseHelper is null");
                return;
            }
        } catch (Exception e) {
            Log.e("LoginActivity", "获取DatabaseHelper失败", e);
            Toast.makeText(this, "系统初始化失败", Toast.LENGTH_SHORT).show();
            return;
        }

        // 登录按钮点击事件
        btnLogin.setOnClickListener(v -> loginUser());

        // 注册按钮点击事件
        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        int selectedRoleId = rgRole.getCheckedRadioButtonId();

        if (selectedRoleId == -1) {
            Toast.makeText(this, "请选择用户角色", Toast.LENGTH_SHORT).show();
            return;
        }

        String role = selectedRoleId == R.id.rb_user ? "user" : "merchant";

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入邮箱和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        if (db == null) {
            Toast.makeText(this, "数据库未就绪，请重启应用", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            User user = db.getUserByEmail(email);
            if (user != null && user.getPassword().equals(password) && user.getRole().equals(role)) {
                // 登录成功
                Log.d("LoginActivity", "登录成功，用户ID: " + user.getId() + ", 角色: " + role);

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("USER_ID", user.getId());
                intent.putExtra("USER_ROLE", role);
                startActivity(intent);
                finish();
            } else if (user == null) {
                Toast.makeText(this, "用户不存在（邮箱未注册）", Toast.LENGTH_SHORT).show();
            } else if (!user.getPassword().equals(password)) {
                Toast.makeText(this, "密码不正确", Toast.LENGTH_SHORT).show();
            } else if (!user.getRole().equals(role)) {
                Toast.makeText(this, "角色选择错误", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("LoginActivity", "登录过程出错", e);
            Toast.makeText(this, "登录失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}