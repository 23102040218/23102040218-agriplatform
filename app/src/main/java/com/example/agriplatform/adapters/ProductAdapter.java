package com.example.agriplatform.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agriplatform.R;
import com.example.agriplatform.models.Product;
import com.bumptech.glide.Glide;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private Context context;
    private List<Product> productList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.tvProductName.setText(product.getName());
        holder.tvProductPrice.setText(String.format("¥%.2f/%s", product.getPrice(), product.getUnit()));
        holder.tvProductDesc.setText(product.getDescription());

        // 加载产品图片
        loadProductImage(product, holder);

        // 如果是有机产品，显示有机标签
        if (product.isOrganic()) {
            holder.tvOrganic.setVisibility(View.VISIBLE);
        } else {
            holder.tvOrganic.setVisibility(View.GONE);
        }

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position);
            }
        });
    }

    /**
     * 加载产品图片，优先级：本地assets图片 > 网络图片 > 占位图
     */
    private void loadProductImage(Product product, ProductViewHolder holder) {
        String localImageName = getLocalImageNameByProduct(product);

        if (localImageName != null && !localImageName.isEmpty()) {
            // 尝试加载assets中的本地图片
            try {
                String assetPath = "file:///android_asset/Pictures/" + localImageName;
                Glide.with(context)
                        .load(assetPath)
                        .placeholder(R.drawable.placeholder_product)
                        .error(R.drawable.placeholder_product)
                        .into(holder.ivProductImage);
                return; // 加载成功，直接返回
            } catch (Exception e) {
                // 如果assets加载失败，继续尝试网络图片
                e.printStackTrace();
            }
        }

        // 如果没有本地图片或者加载失败，尝试加载网络图片
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(context)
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
     */
    private String getLocalImageNameByProduct(Product product) {
        if (product == null) {
            return null;
        }

        String productName = product.getName().trim();

        // 根据你的商品列表进行精确匹配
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

            // 如果你想支持更多商品，可以继续添加
            case "新鲜黄瓜":
            case "有机黄瓜":
                return "cucumber.png"; // 假设你有这个图片

            case "有机胡萝卜":
                return "carrot.png"; // 假设你有这个图片

            case "优质玉米":
                return "corn.png"; // 假设你有这个图片

            case "农家腊肉":
                return "bacon.png"; // 假设你有这个图片

            case "新鲜牛奶":
                return "milk.png"; // 假设你有这个图片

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
        return productList.size();
    }

    public void updateData(List<Product> newData) {
        this.productList.clear();
        this.productList.addAll(newData);
        notifyDataSetChanged();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName, tvProductPrice, tvProductDesc, tvOrganic;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.iv_product_image);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvProductPrice = itemView.findViewById(R.id.tv_product_price);
            tvProductDesc = itemView.findViewById(R.id.tv_product_desc);
            tvOrganic = itemView.findViewById(R.id.tv_organic);
        }
    }
}