package com.example.agriplatform.models;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;

public class Product implements Parcelable {
    private int id;
    private int merchantId;
    private String name;
    private String description;
    private double price;
    private String category;
    private String imageUrl; // 存储本地相册图片的URI或网络URL
    private boolean available;
    private int stock;
    private String unit; // kg, piece, etc.
    private String harvestDate;
    private boolean organic;

    // 默认构造函数
    public Product() {
    }

    public Product(int merchantId, String name, String description, double price, String category) {
        this.merchantId = merchantId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.available = true;
        this.stock = 100;
        this.unit = "kg";
        this.organic = false;
        this.imageUrl = ""; // 初始化空字符串
    }

    // 带图片URI的构造函数
    public Product(int merchantId, String name, String description, double price, String category, String imageUrl) {
        this.merchantId = merchantId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageUrl = imageUrl;
        this.available = true;
        this.stock = 100;
        this.unit = "kg";
        this.organic = false;
    }

    // Parcelable 实现（用于在Activity之间传递对象）
    protected Product(Parcel in) {
        id = in.readInt();
        merchantId = in.readInt();
        name = in.readString();
        description = in.readString();
        price = in.readDouble();
        category = in.readString();
        imageUrl = in.readString();
        available = in.readByte() != 0;
        stock = in.readInt();
        unit = in.readString();
        harvestDate = in.readString();
        organic = in.readByte() != 0;
    }

    public static final Creator<Product> CREATOR = new Creator<Product>() {
        @Override
        public Product createFromParcel(Parcel in) {
            return new Product(in);
        }

        @Override
        public Product[] newArray(int size) {
            return new Product[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeInt(merchantId);
        dest.writeString(name);
        dest.writeString(description);
        dest.writeDouble(price);
        dest.writeString(category);
        dest.writeString(imageUrl);
        dest.writeByte((byte) (available ? 1 : 0));
        dest.writeInt(stock);
        dest.writeString(unit);
        dest.writeString(harvestDate);
        dest.writeByte((byte) (organic ? 1 : 0));
    }

    // 辅助方法：检查是否有图片
    public boolean hasImage() {
        return imageUrl != null && !imageUrl.isEmpty();
    }

    // 辅助方法：获取图片URI（如果是本地URI）
    public Uri getImageUri() {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            return Uri.parse(imageUrl);
        }
        return null;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMerchantId() { return merchantId; }
    public void setMerchantId(int merchantId) { this.merchantId = merchantId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getHarvestDate() { return harvestDate; }
    public void setHarvestDate(String harvestDate) { this.harvestDate = harvestDate; }

    public boolean isOrganic() { return organic; }
    public void setOrganic(boolean organic) { this.organic = organic; }

    // 用于显示价格的格式化方法
    public String getFormattedPrice() {
        return String.format("¥%.2f/%s", price, unit);
    }

    // 用于在ListView/RecyclerView中显示
    @Override
    public String toString() {
        return name + " - " + getFormattedPrice();
    }
}