package com.example.agriplatform.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.agriplatform.models.CartItem;
import com.example.agriplatform.models.Product;
import com.example.agriplatform.models.User;
import com.example.agriplatform.models.Order;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // 数据库信息
    private static final String DATABASE_NAME = "AgriPlatform.db";
    private static final int DATABASE_VERSION = 1;

    // 表名
    private static final String TABLE_USERS = "users";
    private static final String TABLE_PRODUCTS = "products";
    private static final String TABLE_CART = "cart_items";
    private static final String TABLE_ORDERS = "orders";

    // 用户表列名
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_NAME = "name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PHONE = "phone";
    private static final String COLUMN_USER_PASSWORD = "password";
    private static final String COLUMN_USER_ROLE = "role"; // user or merchant
    private static final String COLUMN_USER_ADDRESS = "address";
    private static final String COLUMN_USER_LAT = "latitude";
    private static final String COLUMN_USER_LNG = "longitude";
    private static final String COLUMN_USER_PROFILE_IMAGE = "profile_image";
    private static final String COLUMN_USER_VERIFIED = "verified";

    // 产品表列名
    private static final String COLUMN_PRODUCT_ID = "id";
    private static final String COLUMN_PRODUCT_MERCHANT_ID = "merchant_id";
    private static final String COLUMN_PRODUCT_NAME = "name";
    private static final String COLUMN_PRODUCT_DESC = "description";
    private static final String COLUMN_PRODUCT_PRICE = "price";
    private static final String COLUMN_PRODUCT_CATEGORY = "category";
    private static final String COLUMN_PRODUCT_IMAGE = "image_url";
    private static final String COLUMN_PRODUCT_AVAILABLE = "available";
    private static final String COLUMN_PRODUCT_STOCK = "stock";
    private static final String COLUMN_PRODUCT_UNIT = "unit";
    private static final String COLUMN_PRODUCT_HARVEST = "harvest_date";
    private static final String COLUMN_PRODUCT_ORGANIC = "organic";

    // 购物车表列名
    private static final String COLUMN_CART_ID = "id";
    private static final String COLUMN_CART_USER_ID = "user_id";
    private static final String COLUMN_CART_PRODUCT_ID = "product_id";
    private static final String COLUMN_CART_QUANTITY = "quantity";

    // 订单表列名
    private static final String COLUMN_ORDER_ID = "id";
    private static final String COLUMN_ORDER_USER_ID = "user_id";
    private static final String COLUMN_ORDER_PRODUCT_ID = "product_id";
    private static final String COLUMN_ORDER_QUANTITY = "quantity";
    private static final String COLUMN_ORDER_TOTAL = "total";
    private static final String COLUMN_ORDER_STATUS = "status"; // pending, confirmed, delivered
    private static final String COLUMN_ORDER_DATE = "order_date";
    private static final String COLUMN_ORDER_ADDRESS = "delivery_address";
    private static final String COLUMN_ORDER_PHONE = "contact_phone";

    // 创建用户表SQL
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_NAME + " TEXT,"
            + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
            + COLUMN_USER_PHONE + " TEXT,"
            + COLUMN_USER_PASSWORD + " TEXT,"
            + COLUMN_USER_ROLE + " TEXT,"
            + COLUMN_USER_ADDRESS + " TEXT,"
            + COLUMN_USER_LAT + " REAL DEFAULT 0,"
            + COLUMN_USER_LNG + " REAL DEFAULT 0,"
            + COLUMN_USER_PROFILE_IMAGE + " TEXT,"
            + COLUMN_USER_VERIFIED + " INTEGER DEFAULT 0" + ")";

    // 创建产品表SQL
    private static final String CREATE_TABLE_PRODUCTS = "CREATE TABLE " + TABLE_PRODUCTS + "("
            + COLUMN_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_PRODUCT_MERCHANT_ID + " INTEGER,"
            + COLUMN_PRODUCT_NAME + " TEXT,"
            + COLUMN_PRODUCT_DESC + " TEXT,"
            + COLUMN_PRODUCT_PRICE + " REAL,"
            + COLUMN_PRODUCT_CATEGORY + " TEXT,"
            + COLUMN_PRODUCT_IMAGE + " TEXT,"
            + COLUMN_PRODUCT_AVAILABLE + " INTEGER DEFAULT 1,"
            + COLUMN_PRODUCT_STOCK + " INTEGER DEFAULT 100,"
            + COLUMN_PRODUCT_UNIT + " TEXT DEFAULT 'kg',"
            + COLUMN_PRODUCT_HARVEST + " TEXT,"
            + COLUMN_PRODUCT_ORGANIC + " INTEGER DEFAULT 0,"
            + "FOREIGN KEY(" + COLUMN_PRODUCT_MERCHANT_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "))";

    // 创建购物车表SQL
    private static final String CREATE_TABLE_CART = "CREATE TABLE " + TABLE_CART + "("
            + COLUMN_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_CART_USER_ID + " INTEGER,"
            + COLUMN_CART_PRODUCT_ID + " INTEGER,"
            + COLUMN_CART_QUANTITY + " INTEGER DEFAULT 1,"
            + "FOREIGN KEY(" + COLUMN_CART_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "),"
            + "FOREIGN KEY(" + COLUMN_CART_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COLUMN_PRODUCT_ID + "))";

    // 创建订单表SQL
    private static final String CREATE_TABLE_ORDERS = "CREATE TABLE " + TABLE_ORDERS + "("
            + COLUMN_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_ORDER_USER_ID + " INTEGER,"
            + COLUMN_ORDER_PRODUCT_ID + " INTEGER,"
            + COLUMN_ORDER_QUANTITY + " INTEGER,"
            + COLUMN_ORDER_TOTAL + " REAL,"
            + COLUMN_ORDER_STATUS + " TEXT DEFAULT 'pending',"
            + COLUMN_ORDER_DATE + " TEXT DEFAULT CURRENT_TIMESTAMP,"
            + COLUMN_ORDER_ADDRESS + " TEXT,"
            + COLUMN_ORDER_PHONE + " TEXT,"
            + "FOREIGN KEY(" + COLUMN_ORDER_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "),"
            + "FOREIGN KEY(" + COLUMN_ORDER_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COLUMN_PRODUCT_ID + "))";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_PRODUCTS);
        db.execSQL(CREATE_TABLE_CART);
        db.execSQL(CREATE_TABLE_ORDERS);
        addTestData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * 添加测试数据
     * @param db 数据库实例（由调用方传入，避免重复获取连接）
     */
    private void addTestData(SQLiteDatabase db) {
        // 添加测试用户 (普通用户)
        User user1 = new User("张三", "user1@example.com", "13800138000", "123456", "user");
        user1.setAddress("北京市海淀区中关村");
        user1.setLatitude(39.9975);
        user1.setLongitude(116.3376);
        long userId1 = addUser(user1, db); // 使用返回的ID

        // 添加测试商户
        User merchant1 = new User("新鲜农场", "merchant1@example.com", "13700137000", "123456", "merchant");
        merchant1.setAddress("北京市朝阳区农业路1号");
        merchant1.setLatitude(39.9042);
        merchant1.setLongitude(116.4074);
        merchant1.setVerified(true);
        long merchantId1 = addUser(merchant1, db); // 使用返回的ID

        User merchant2 = new User("绿色田园", "merchant2@example.com", "13600136000", "123456", "merchant");
        merchant2.setAddress("上海市浦东新区田园路2号");
        merchant2.setLatitude(31.2304);
        merchant2.setLongitude(121.4737);
        merchant2.setVerified(true);
        long merchantId2 = addUser(merchant2, db); // 使用返回的ID

        // 添加测试产品（存储产品ID用于后续订单）
        List<Long> productIds = new ArrayList<>();
        productIds.add(addProduct(new Product((int) merchantId1, "有机西红柿", "新鲜采摘的有机西红柿", 8.5, "蔬菜"), db));
        productIds.add(addProduct(new Product((int) merchantId1, "红富士苹果", "山东红富士，甜脆多汁", 12.0, "水果"), db));
        productIds.add(addProduct(new Product((int) merchantId1, "散养鸡蛋", "农家散养鸡蛋，营养丰富", 15.0, "禽蛋"), db));
        addProduct(new Product((int) merchantId2, "东北大米", "五常大米，清香软糯", 25.0, "粮油"), db);
        addProduct(new Product((int) merchantId2, "干香菇", "优质干香菇，香味浓郁", 35.0, "干货"), db);
        addProduct(new Product((int) merchantId2, "有机菠菜", "有机认证，无农药残留", 6.8, "蔬菜"), db);

        // 添加测试订单 (使用上面创建的用户ID和产品ID)
        if (!productIds.isEmpty()) {
            Order order1 = new Order();
            order1.setUserId((int) userId1);
            order1.setProductId(productIds.get(0).intValue()); // 第一个产品ID
            order1.setQuantity(2);
            order1.setTotal(17.0); // 2 * 8.5
            order1.setDeliveryAddress("北京市海淀区测试地址");
            order1.setContactPhone("13800138000");
            order1.setStatus("delivered");
            addOrder(order1, db);

            Order order2 = new Order();
            order2.setUserId((int) userId1);
            order2.setProductId(productIds.get(1).intValue()); // 第二个产品ID
            order2.setQuantity(1);
            order2.setTotal(12.0);
            order2.setDeliveryAddress("北京市海淀区测试地址");
            order2.setContactPhone("13800138000");
            order2.setStatus("confirmed");
            addOrder(order2, db);
        }
    }

    //region 用户相关方法
    /**
     * 添加用户（对外公开方法）
     */
    public long addUser(User user) {
        try (SQLiteDatabase db = getWritableDatabase()) {
            return addUser(user, db); // 调用内部重载方法
        }
    }

    /**
     * 添加用户（内部重载方法，接收外部传入的db实例，避免重复获取）
     */
    private long addUser(User user, SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, user.getName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PHONE, user.getPhone());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_ROLE, user.getRole());
        values.put(COLUMN_USER_ADDRESS, user.getAddress());
        values.put(COLUMN_USER_LAT, user.getLatitude());
        values.put(COLUMN_USER_LNG, user.getLongitude());
        values.put(COLUMN_USER_PROFILE_IMAGE, user.getProfileImage());
        values.put(COLUMN_USER_VERIFIED, user.isVerified() ? 1 : 0);
        return db.insert(TABLE_USERS, null, values);
    }

    /**
     * 根据ID获取用户
     */
    public User getUserById(int userId) {
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(
                     TABLE_USERS,
                     null,
                     COLUMN_USER_ID + "=?",
                     new String[]{String.valueOf(userId)},
                     null, null, null)) {

            if (cursor.moveToFirst()) {
                return cursorToUser(cursor);
            }
        }
        return null;
    }

    /**
     * 根据邮箱获取用户（用于登录验证）
     */
    public User getUserByEmail(String email) {
        User user;
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(
                     TABLE_USERS,
                     null,
                     COLUMN_USER_EMAIL + "=?",
                     new String[]{email},
                     null, null, null)) {

            if (cursor.moveToFirst()) {
                user = new User(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE))
                );
                user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
                user.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ADDRESS)));
                user.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_USER_LAT)));
                user.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_USER_LNG)));
                user.setProfileImage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PROFILE_IMAGE)));
                user.setVerified(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_VERIFIED)) == 1);
                return cursorToUser(cursor);
            }
        }
        return null;
    }

    /**
     * 更新用户位置信息
     */
    public boolean updateUserLocation(User user) {
        try (SQLiteDatabase db = getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_ADDRESS, user.getAddress());
            values.put(COLUMN_USER_LAT, user.getLatitude());
            values.put(COLUMN_USER_LNG, user.getLongitude());

            // 更新成功返回受影响的行数 > 0
            int rows = db.update(
                    TABLE_USERS,
                    values,
                    COLUMN_USER_ID + "=?",
                    new String[]{String.valueOf(user.getId())}
            );
            return rows > 0;
        }
    }

    /**
     * 获取所有商户
     */
    public List<User> getAllMerchants() {
        List<User> merchants = new ArrayList<>();
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(
                     TABLE_USERS,
                     null,
                     COLUMN_USER_ROLE + "=?",
                     new String[]{"merchant"},
                     null, null, null)) {

            while (cursor.moveToNext()) {
                merchants.add(cursorToUser(cursor));
            }
        }
        return merchants;
    }
    //endregion

    //region 产品相关方法
    /**
     * 添加产品（对外公开方法）
     */
    public long addProduct(Product product) {
        try (SQLiteDatabase db = getWritableDatabase()) {
            return addProduct(product, db);
        }
    }

    /**
     * 添加产品（内部重载方法）
     */
    private long addProduct(Product product, SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCT_MERCHANT_ID, product.getMerchantId());
        values.put(COLUMN_PRODUCT_NAME, product.getName());
        values.put(COLUMN_PRODUCT_DESC, product.getDescription());
        values.put(COLUMN_PRODUCT_PRICE, product.getPrice());
        values.put(COLUMN_PRODUCT_CATEGORY, product.getCategory());
        values.put(COLUMN_PRODUCT_IMAGE, product.getImageUrl());
        values.put(COLUMN_PRODUCT_AVAILABLE, product.isAvailable() ? 1 : 0);
        values.put(COLUMN_PRODUCT_STOCK, product.getStock());
        values.put(COLUMN_PRODUCT_UNIT, product.getUnit());
        values.put(COLUMN_PRODUCT_HARVEST, product.getHarvestDate());
        values.put(COLUMN_PRODUCT_ORGANIC, product.isOrganic() ? 1 : 0);
        return db.insert(TABLE_PRODUCTS, null, values);
    }

    /**
     * 根据ID获取产品
     */
    public Product getProductById(int productId) {
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(
                     TABLE_PRODUCTS,
                     null,
                     COLUMN_PRODUCT_ID + "=?",
                     new String[]{String.valueOf(productId)},
                     null, null, null)) {

            if (cursor.moveToFirst()) {
                return cursorToProduct(cursor);
            }
        }
        return null;
    }

    /**
     * 根据商户ID获取产品
     */
    public List<Product> getProductsByMerchant(int merchantId) {
        List<Product> products = new ArrayList<>();
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(
                     TABLE_PRODUCTS,
                     null,
                     COLUMN_PRODUCT_MERCHANT_ID + "=?",
                     new String[]{String.valueOf(merchantId)},
                     null, null, null)) {

            while (cursor.moveToNext()) {
                products.add(cursorToProduct(cursor));
            }
        }
        return products;
    }

    /**
     * 获取推荐产品（随机10条）
     */
    public List<Product> getFeaturedProducts() {
        List<Product> products = new ArrayList<>();
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.rawQuery(
                     "SELECT * FROM " + TABLE_PRODUCTS + " ORDER BY RANDOM() LIMIT 10",
                     null)) {

            while (cursor.moveToNext()) {
                products.add(cursorToProduct(cursor));
            }
        }
        return products;
    }

    /**
     * 获取所有产品
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(TABLE_PRODUCTS, null, null, null, null, null, null)) {

            while (cursor.moveToNext()) {
                products.add(cursorToProduct(cursor));
            }
        }
        return products;
    }

    /**
     * 搜索产品（根据名称或描述模糊匹配）
     */
    public List<Product> searchProducts(String query) {
        List<Product> products = new ArrayList<>();
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(
                     TABLE_PRODUCTS,
                     null,
                     COLUMN_PRODUCT_NAME + " LIKE ? OR " + COLUMN_PRODUCT_DESC + " LIKE ?",
                     new String[]{"%" + query + "%", "%" + query + "%"},
                     null, null, null)) {

            while (cursor.moveToNext()) {
                products.add(cursorToProduct(cursor));
            }
        }
        return products;
    }

    /**
     * 更新产品信息
     */
    public boolean updateProduct(Product product) {
        try (SQLiteDatabase db = getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_PRODUCT_NAME, product.getName());
            values.put(COLUMN_PRODUCT_DESC, product.getDescription());
            values.put(COLUMN_PRODUCT_PRICE, product.getPrice());
            values.put(COLUMN_PRODUCT_CATEGORY, product.getCategory());
            values.put(COLUMN_PRODUCT_AVAILABLE, product.isAvailable() ? 1 : 0);
            values.put(COLUMN_PRODUCT_STOCK, product.getStock());
            values.put(COLUMN_PRODUCT_UNIT, product.getUnit());
            values.put(COLUMN_PRODUCT_HARVEST, product.getHarvestDate());
            values.put(COLUMN_PRODUCT_ORGANIC, product.isOrganic() ? 1 : 0);

            int rows = db.update(
                    TABLE_PRODUCTS,
                    values,
                    COLUMN_PRODUCT_ID + "=?",
                    new String[]{String.valueOf(product.getId())}
            );
            return rows > 0;
        }
    }

    //endregion

    //region 购物车相关方法
    public void addOrUpdateCartItem(int userId, int productId, int quantity) {
        if (userId == -1 || productId == -1) {
            return;
        }
        if (quantity < 1) {
            quantity = 1;
        }

        try (SQLiteDatabase db = getWritableDatabase()) {
            String selection = COLUMN_CART_USER_ID + "=? AND " + COLUMN_CART_PRODUCT_ID + "=?";
            String[] args = {String.valueOf(userId), String.valueOf(productId)};
            try (Cursor cursor = db.query(
                    TABLE_CART,
                    new String[]{COLUMN_CART_ID, COLUMN_CART_QUANTITY},
                    selection,
                    args,
                    null, null, null)) {

                if (cursor.moveToFirst()) {
                    int cartId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_ID));
                    int existing = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY));
                    ContentValues values = new ContentValues();
                    values.put(COLUMN_CART_QUANTITY, existing + quantity);
                    db.update(TABLE_CART, values, COLUMN_CART_ID + "=?", new String[]{String.valueOf(cartId)});
                } else {
                    ContentValues values = new ContentValues();
                    values.put(COLUMN_CART_USER_ID, userId);
                    values.put(COLUMN_CART_PRODUCT_ID, productId);
                    values.put(COLUMN_CART_QUANTITY, quantity);
                    db.insert(TABLE_CART, null, values);
                }
            }
        }
    }

    public boolean updateCartItemQuantity(int userId, int productId, int quantity) {
        if (userId == -1 || productId == -1) {
            return false;
        }
        if (quantity < 1) {
            return removeCartItem(userId, productId);
        }

        ContentValues values = new ContentValues();
        values.put(COLUMN_CART_QUANTITY, quantity);
        String where = COLUMN_CART_USER_ID + "=? AND " + COLUMN_CART_PRODUCT_ID + "=?";
        String[] args = {String.valueOf(userId), String.valueOf(productId)};

        try (SQLiteDatabase db = getWritableDatabase()) {
            return db.update(TABLE_CART, values, where, args) > 0;
        }
    }

    public boolean removeCartItem(int userId, int productId) {
        if (userId == -1 || productId == -1) {
            return false;
        }
        String where = COLUMN_CART_USER_ID + "=? AND " + COLUMN_CART_PRODUCT_ID + "=?";
        String[] args = {String.valueOf(userId), String.valueOf(productId)};
        try (SQLiteDatabase db = getWritableDatabase()) {
            return db.delete(TABLE_CART, where, args) > 0;
        }
    }

    public List<CartItem> getCartItemsByUser(int userId) {
        List<CartItem> items = new ArrayList<>();
        if (userId == -1) {
            return items;
        }

        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(
                     TABLE_CART,
                     null,
                     COLUMN_CART_USER_ID + "=?",
                     new String[]{String.valueOf(userId)},
                     null, null,
                     COLUMN_CART_ID + " DESC")) {

            while (cursor.moveToNext()) {
                int productId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_PRODUCT_ID));
                Product product = getProductById(productId);
                if (product == null) {
                    continue;
                }
                CartItem cartItem = new CartItem();
                cartItem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_ID)));
                cartItem.setUserId(userId);
                cartItem.setProduct(product);
                cartItem.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY)));
                items.add(cartItem);
            }
        }
        return items;
    }

    public void clearCart(int userId) {
        if (userId == -1) {
            return;
        }
        try (SQLiteDatabase db = getWritableDatabase()) {
            db.delete(TABLE_CART, COLUMN_CART_USER_ID + "=?", new String[]{String.valueOf(userId)});
        }
    }
    //endregion

    //region 订单相关方法
    /**
     * 添加订单（对外公开方法）
     */
    public long addOrder(Order order) {
        try (SQLiteDatabase db = getWritableDatabase()) {
            return addOrder(order, db);
        }
    }

    /**
     * 添加订单（内部重载方法）
     */
    private long addOrder(Order order, SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_USER_ID, order.getUserId());
        values.put(COLUMN_ORDER_PRODUCT_ID, order.getProductId());
        values.put(COLUMN_ORDER_QUANTITY, order.getQuantity());
        values.put(COLUMN_ORDER_TOTAL, order.getTotal());
        values.put(COLUMN_ORDER_STATUS, order.getStatus());
        values.put(COLUMN_ORDER_ADDRESS, order.getDeliveryAddress());
        values.put(COLUMN_ORDER_PHONE, order.getContactPhone());
        return db.insert(TABLE_ORDERS, null, values);
    }

    /**
     * 根据ID获取订单
     */
    public Order getOrderById(int orderId) {
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(
                     TABLE_ORDERS,
                     null,
                     COLUMN_ORDER_ID + "=?",
                     new String[]{String.valueOf(orderId)},
                     null, null, null)) {

            if (cursor.moveToFirst()) {
                return cursorToOrder(cursor);
            }
        }
        return null;
    }

    /**
     * 根据用户ID获取所有订单（按订单日期降序）
     */
    public List<Order> getOrdersByUser(int userId) {
        List<Order> orders = new ArrayList<>();
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(
                     TABLE_ORDERS,
                     null,
                     COLUMN_ORDER_USER_ID + "=?",
                     new String[]{String.valueOf(userId)},
                     null, null, COLUMN_ORDER_DATE + " DESC")) {

            while (cursor.moveToNext()) {
                orders.add(cursorToOrder(cursor));
            }
        }
        return orders;
    }
    //endregion

    //region 辅助方法（Cursor转模型对象）
    private User cursorToUser(Cursor cursor) {
        User user = new User(
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE))
        );
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
        user.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ADDRESS)));
        user.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_USER_LAT)));
        user.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_USER_LNG)));
        user.setProfileImage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PROFILE_IMAGE)));
        user.setVerified(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_VERIFIED)) == 1);
        return user;
    }

    private Product cursorToProduct(Cursor cursor) {
        Product product = new Product(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_MERCHANT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DESC)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_CATEGORY))
        );
        product.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)));
        product.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_IMAGE)));
        product.setAvailable(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_AVAILABLE)) == 1);
        product.setStock(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_STOCK)));
        product.setUnit(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_UNIT)));
        product.setHarvestDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_HARVEST)));
        product.setOrganic(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ORGANIC)) == 1);
        return product;
    }

    private Order cursorToOrder(Cursor cursor) {
        Order order = new Order();
        order.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ID)));
        order.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_USER_ID)));
        order.setProductId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_PRODUCT_ID)));
        order.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_QUANTITY)));
        order.setTotal(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ORDER_TOTAL)));
        order.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_STATUS)));
        order.setOrderDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_DATE)));
        order.setDeliveryAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ADDRESS)));
        order.setContactPhone(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_PHONE)));
        return order;
    }


    //补充购物车查询方法（在原有代码基础上添加）
    public List<CartItem> getCartItemsByUserId(int userId) {
        List<CartItem> cartItems = new ArrayList<>();
        if (userId == -1) {
            return cartItems;
        }

        try (SQLiteDatabase db = getReadableDatabase()) {
            String selection = COLUMN_CART_USER_ID + "=?";
            String[] selectionArgs = {String.valueOf(userId)};

            try (Cursor cursor = db.query(
                    TABLE_CART,
                    null,
                    selection,
                    selectionArgs,
                    null, null, null)) {

                if (cursor.moveToFirst()) {
                    do {
                        CartItem item = new CartItem();
                        item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_ID)));
                        item.setUserId(userId);
                        item.setProductId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_PRODUCT_ID)));
                        item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY)));

                        // 获取商品详情
                        Product product = getProductById(item.getProductId());
                        item.setProduct(product);

                        cartItems.add(item);
                    } while (cursor.moveToNext());
                }
            }
        }
        return cartItems;
    }

    // 补充删除购物车项方法
    public void deleteCartItem(int cartItemId) {
        try (SQLiteDatabase db = getWritableDatabase()) {
            db.delete(TABLE_CART, COLUMN_CART_ID + "=?", new String[]{String.valueOf(cartItemId)});
        }
    }

    // 补充商户商品数量统计
    public int getProductCountByMerchant(int merchantId) {
        try (SQLiteDatabase db = getReadableDatabase()) {
            String[] columns = {"COUNT(*)"};
            String selection = COLUMN_PRODUCT_MERCHANT_ID + "=?";
            String[] args = {String.valueOf(merchantId)};

            try (Cursor cursor = db.query(TABLE_PRODUCTS, columns, selection, args, null, null, null)) {
                if (cursor.moveToFirst()) {
                    return cursor.getInt(0);
                }
            }
        }
        return 0;
    }
    // 在 DatabaseHelper.java 中添加以下方法
    public List<Product> getProductsByCategory(String category) {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // 假设商品表名为 "products"，分类列名为 "category"，根据实际表结构调整
        String query = "SELECT * FROM products WHERE category = ?";
        Cursor cursor = db.rawQuery(query, new String[]{category});

        if (cursor.moveToFirst()) {
            do {
                // 从Cursor中读取商品信息，字段索引需根据实际表结构调整
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                int merchantId = cursor.getInt(cursor.getColumnIndexOrThrow("merchant_id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                String productCategory = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                String imageUrl = cursor.getString(cursor.getColumnIndexOrThrow("image_url"));
                boolean available = cursor.getInt(cursor.getColumnIndexOrThrow("available")) == 1;
                int stock = cursor.getInt(cursor.getColumnIndexOrThrow("stock"));
                String unit = cursor.getString(cursor.getColumnIndexOrThrow("unit"));
                String harvestDate = cursor.getString(cursor.getColumnIndexOrThrow("harvest_date"));
                boolean organic = cursor.getInt(cursor.getColumnIndexOrThrow("organic")) == 1;

                // 创建Product对象并添加到列表
                Product product = new Product(merchantId, name, description, price, productCategory);
                product.setId(id);
                product.setImageUrl(imageUrl);
                product.setAvailable(available);
                product.setStock(stock);
                product.setUnit(unit);
                product.setHarvestDate(harvestDate);
                product.setOrganic(organic);

                products.add(product);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return products;
    }
    //endregion
}