package com.example.agriplatform.models;

import java.io.Serializable;

// 实现Serializable以支持Intent传递
public class CartItem implements Serializable {
    private int id;
    private int userId;
    private Product product; // 关联的商品
    private int quantity; // 商品数量
    private int productId;
    private String createdAt; // 添加创建时间字段

    // 默认构造函数
    public CartItem() {
    }

    // 完整构造函数
    public CartItem(int id, int userId, Product product, int quantity, int productId, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.product = product;
        this.quantity = quantity;
        this.productId = productId;
        this.createdAt = createdAt;
    }

    // 简洁构造函数（用于新建购物车项）
    public CartItem(int userId, int productId, int quantity) {
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // 实用方法：增加数量
    public void increaseQuantity() {
        this.quantity++;
    }

    // 实用方法：减少数量（最小为1）
    public void decreaseQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
        }
    }

    // 实用方法：计算小计
    public double getSubtotal() {
        if (product != null) {
            return product.getPrice() * quantity;
        }
        return 0.0;
    }

    // 实用方法：检查库存是否充足
    public boolean isStockAvailable() {
        if (product != null) {
            return quantity <= product.getStock();
        }
        return false;
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "id=" + id +
                ", userId=" + userId +
                ", product=" + (product != null ? product.getName() : "null") +
                ", quantity=" + quantity +
                ", productId=" + productId +
                ", createdAt='" + createdAt + '\'' +
                ", subtotal=" + getSubtotal() +
                '}';
    }

    // 重写equals和hashCode方法，基于id比较
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;
        return id == cartItem.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}