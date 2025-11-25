package com.example.agriplatform.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.agriplatform.R;
import com.example.agriplatform.activities.MapActivity;
import com.example.agriplatform.activities.NewsActivity;
import com.example.agriplatform.activities.UserOrdersActivity;
import com.example.agriplatform.auth.LoginActivity;
import com.example.agriplatform.models.User;
import com.example.agriplatform.utils.DatabaseHelper;
import com.bumptech.glide.Glide;

public class ProfileFragment extends Fragment {

    private ImageView ivProfileImage;
    private TextView tvUserName, tvUserEmail, tvUserRole, tvUserPhone;
    private Button btnMyOrders, btnMap, btnNews, btnLogout;
    private DatabaseHelper db;
    private User currentUser;
    private int userId;
    private String userRole;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // 获取参数
        if (getArguments() != null) {
            userId = getArguments().getInt("USER_ID", -1);
            userRole = getArguments().getString("USER_ROLE");
        } else {
            userId = -1;
            userRole = null;
        }

        if (userId == -1) {
            return view;
        }

        // 初始化视图
        ivProfileImage = view.findViewById(R.id.iv_profile_image);
        tvUserName = view.findViewById(R.id.tv_user_name);
        tvUserEmail = view.findViewById(R.id.tv_user_email);
        tvUserRole = view.findViewById(R.id.tv_user_role);
        tvUserPhone = view.findViewById(R.id.tv_user_phone);
        btnMyOrders = view.findViewById(R.id.btn_my_orders);
        btnMap = view.findViewById(R.id.btn_map);
        btnNews = view.findViewById(R.id.btn_news);
        btnLogout = view.findViewById(R.id.btn_logout);

        db = new DatabaseHelper(requireContext());

        // 加载用户信息
        currentUser = db.getUserById(userId);
        displayUserInfo();

        // 设置按钮点击事件
        setupButtonListeners();

        return view;
    }

    private void displayUserInfo() {
        if (currentUser != null) {
            tvUserName.setText(currentUser.getName());
            tvUserEmail.setText(currentUser.getEmail());
            tvUserPhone.setText(currentUser.getPhone());

            String roleText = "用户";
            if ("merchant".equals(userRole)) {
                roleText = "商户";
            }
            tvUserRole.setText(roleText);

            if (currentUser.getProfileImage() != null && !currentUser.getProfileImage().isEmpty()) {
                Glide.with(this)
                        .load(currentUser.getProfileImage())
                        .placeholder(R.drawable.ic_person)
                        .into(ivProfileImage);
            } else {
                ivProfileImage.setImageResource(R.drawable.ic_person);
            }
        }
    }

    private void setupButtonListeners() {
        btnMyOrders.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), UserOrdersActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        btnMap.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MapActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        btnNews.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), NewsActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            // 退出登录
            Toast.makeText(requireContext(), "已退出登录", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });
    }
}
