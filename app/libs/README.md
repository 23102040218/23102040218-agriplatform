# 高德地图 SDK 文件放置目录

## 下载和配置步骤

1. **访问高德开放平台**
   - 网址：https://lbs.amap.com/api/android-sdk/download

2. **注册/登录账号**
   - 如果没有账号，需要先注册

3. **创建应用并获取 API Key**
   - 访问：https://console.amap.com/
   - 创建新应用
   - 添加 Android 平台的 Key
   - 获取 API Key

4. **下载 2D地图 SDK**
   - 在下载页面选择 "2D地图 SDK"
   - 下载最新版本
   - 解压下载的文件

5. **将 AAR 文件复制到此目录**
   - 从解压的文件夹中找到 `AMap_2DMap_V*.jar` 或 `*.aar` 文件
   - 复制到 `app/libs/` 目录
   - 通常文件名类似：`AMap_2DMap_V6.0.0_AMapLocation_V6.4.1_20231208.jar`

6. **配置 API Key**
   - 在 `app/src/main/AndroidManifest.xml` 中
   - 找到 `<meta-data android:name="com.amap.api.v2.apikey" android:value="YOUR_AMAP_API_KEY" />`
   - 将 `YOUR_AMAP_API_KEY` 替换为你的实际 API Key

## 注意事项

- 确保下载的是 2D地图 SDK（不是 3D地图）
- 2D地图 SDK 已经包含了定位功能，不需要单独下载定位 SDK
- 如果下载的是 JAR 文件，直接放入 libs 目录即可
- 如果下载的是 AAR 文件，也放入 libs 目录

## 文件结构示例

```
app/libs/
  ├── AMap_2DMap_V6.0.0_AMapLocation_V6.4.1_20231208.jar
  └── README.md (本文件)
```

完成以上步骤后，重新同步 Gradle 项目即可使用高德地图功能。

