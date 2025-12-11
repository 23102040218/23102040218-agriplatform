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
    private OnImageClickListener imageClickListener;

    // 删除监听接口
    public interface OnDeleteListener {
        void onDelete(int position);
    }

    // 点击监听接口
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    // 图片点击监听接口
    public interface OnImageClickListener {
        void onImageClick(int position);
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

    public void setOnImageClickListener(OnImageClickListener listener) {
        this.imageClickListener = listener;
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

        // 加载商品图片 - 修改的核心部分
        loadProductImage(product, holder);

        // 图片点击事件（更换图片）
        holder.ivProductImage.setOnClickListener(v -> {
            if (imageClickListener != null) {
                imageClickListener.onImageClick(position);
            }
        });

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

    /**
     * 加载商品图片，优先使用本地assets图片
     */
    private void loadProductImage(Product product, CartViewHolder holder) {
        if (product == null) {
            holder.ivProductImage.setImageResource(R.drawable.placeholder_product);
            return;
        }

        String localImageName = getLocalImageNameByProduct(product);

        if (localImageName != null && !localImageName.isEmpty()) {
            // 尝试加载assets中的本地图片
            try {
                String assetPath = "file:///android_asset/Pictures/" + localImageName;
                Glide.with(holder.itemView.getContext())
                        .load(assetPath)
                        .placeholder(R.drawable.placeholder_product)
                        .error(R.drawable.placeholder_product)
                        .into(holder.ivProductImage);
                return; // 加载成功，直接返回
            } catch (Exception e) {
                e.printStackTrace();
                // 如果assets加载失败，继续尝试网络图片
            }
        }

        // 如果没有本地图片或者加载失败，尝试加载网络图片
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(product.getImageUrl())
                    .placeholder(R.drawable.placeholder_product)
                    .error(R.drawable.placeholder_product)
                    .into(holder.ivProductImage);
        } else {
            // 都没有，显示默认占位图
            holder.ivProductImage.setImageResource(R.drawable.placeholder_product);
        }
    }

    /**
     * 根据商品名称获取本地图片文件名
     * 这里的逻辑应该和ProductAdapter、ProductDetailActivity中保持一致
     */
    private String getLocalImageNameByProduct(Product product) {
        if (product == null) {
            return null;
        }

        String productName = product.getName().trim();

        // 根据商品名称进行精确匹配
        switch (productName) {
            case "有机西红柿":
                return "tomato_organic.png";

            case "红富士苹果":
                return "red_fuji_apple.png";

            case "散养鸡蛋":
                return "free_range_eggs.png";

            case "东北大米":
                return "northeast_rice.png";

            case "干香菇":
                return "dried_shiitake.png";

            case "有机菠菜":
                return "spinach_organic.png";

            default:
                // 如果没有匹配到，尝试根据关键词进行匹配
                if (productName.contains("苹果")) {
                    return "red_fuji_apple.png";
                } else if (productName.contains("西红柿") || productName.contains("番茄")) {
                    return "tomato_organic.png";
                } else if (productName.contains("鸡蛋") || productName.contains("蛋")) {
                    return "free_range_eggs.png";
                } else if (productName.contains("大米") || productName.contains("米")) {
                    return "northeast_rice.png";
                } else if (productName.contains("香菇") || productName.contains("蘑菇")) {
                    return "dried_shiitake.png";
                } else if (productName.contains("菠菜") || productName.contains("青菜")) {
                    return "spinach_organic.png";
                } else {
                    return null;
                }
        }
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