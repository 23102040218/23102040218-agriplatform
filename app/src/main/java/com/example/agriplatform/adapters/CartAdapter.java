package com.example.agriplatform.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agriplatform.R;
import com.example.agriplatform.models.CartItem;
import com.example.agriplatform.models.Product;
import com.bumptech.glide.Glide;

import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private final List<CartItem> cartItems;
    private OnDeleteListener deleteListener;
    private OnItemClickListener itemClickListener;

    // 删除监听接口
    public interface OnDeleteListener {
        void onDelete(int position);
    }

    // 点击监听接口
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    // 构造函数接收CartItem列表
    public CartAdapter(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    public void setOnDeleteListener(OnDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);
        Product product = cartItem.getProduct();
        if (product == null) return; // 避免空指针

        // 绑定商品数据
        holder.tvProductName.setText(product.getName());
        // 计算单项总价（单价 × 数量）
        double itemTotal = product.getPrice() * cartItem.getQuantity();
        holder.tvProductPrice.setText(String.format(Locale.getDefault(), "¥%.2f", itemTotal));
        // 显示数量（使用字符串资源格式化）
        holder.tvProductQuantity.setText(holder.itemView.getContext()
                .getString(R.string.quantity_format, cartItem.getQuantity()));

        // 加载商品图片
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.placeholder_product)
                    .error(R.drawable.placeholder_product)
                    .into(holder.ivProductImage);
        } else {
            holder.ivProductImage.setImageResource(R.drawable.placeholder_product);
        }

        // 删除按钮点击事件
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(position);
            }
        });

        //  item点击事件（跳转到详情）
        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    // 视图持有者（公开访问）
    public static class CartViewHolder extends RecyclerView.ViewHolder {
        public final ImageView ivProductImage;
        public final TextView tvProductName;
        public final TextView tvProductPrice;
        public final TextView tvProductQuantity;
        public final ImageButton btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.iv_product_image);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvProductPrice = itemView.findViewById(R.id.tv_product_price);
            tvProductQuantity = itemView.findViewById(R.id.tv_product_quantity);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}