# AutoVerse · 多品牌 Android 车库

用 Kotlin 和 Jetpack Compose 开发的离线车库，收录比亚迪、奥迪、奔驰、宝马 4 个品牌的 9 款车型。选择品牌即可进入对应的车辆首页，切换车身视角、查看车况，或试用门锁、空调等功能。

![从左到右依次为比亚迪、奥迪、奔驰、宝马的车辆首页](Screenshots/preview.png)

> AutoVerse 是非官方的界面与交互演示项目。无需登录，车辆状态、行程和位置均为本地示例数据。应用未接入厂商服务，无法读取或控制真实车辆。

## 车型一览

| 品牌 | 首次进入的车型 | 车库可添加的其他车型 |
| --- | --- | --- |
| [比亚迪](Screenshots/ocean.png) | 宋 PLUS EV | 汉 EV、唐 DM-i |
| [奥迪](Screenshots/audi0.png) | A6L | e-tron GT |
| [奔驰](Screenshots/benz0.png) | S 级 | EQS |
| [宝马](Screenshots/bmw0.png) | i7 | X5 |

## 上手体验

1. **选择品牌**。首次打开时，点选品牌直达车辆首页。点击车图可在前侧视角与正侧视角之间切换。应用会记住每个品牌上次使用的车辆。
2. **试用车控**。在比亚迪首页左右滑动快捷按钮，点击空调卡片的空白区域进入温度与风量设置。奥迪可从「Audi Connect服务」展开更多控制。
3. **查看车况**。解锁后打开车门，再进入车况页查看变化。重新上锁前，需要关闭动力、车门和后备箱。
4. **管理车库**。在车辆首页使用系统返回手势，回到品牌选择页。点击右上角「我的车库」→「添加车辆」选择车型。车库支持编辑昵称、车牌和车身颜色，也可将常用车辆置顶。即使是同款车，每辆车也会独立保存状态。

| 品牌选择 | 我的车库 | 空调控制 | 车辆状态 |
| :---: | :---: | :---: | :---: |
| ![品牌选择页](Screenshots/brands.png) | ![车库中的四辆车](Screenshots/garage.png) | ![比亚迪空调控制页](Screenshots/climate.png) | ![奥迪车辆状态页](Screenshots/status.png) |

各品牌的底部导航栏仅作展示，点击不会切换页面。停车地图为示意图，哨兵模式、遥控驾驶、日历等栏目未接入实际服务。

## 本地运行

当前版本为 **1.1.0**，支持 Android 8.0（API 26）及以上。准备好 JDK 17、Android SDK Platform 34 和 Build Tools 34.0.0。项目自带 Gradle 8.9 Wrapper，首次同步需要联网下载依赖。

使用 Android Studio 打开包含 `settings.gradle` 的项目根目录，等待同步完成，选择设备后运行 `app`。也可以配置 `ANDROID_HOME` 或在本地 `local.properties` 中设置 `sdk.dir`，然后在项目根目录执行以下命令。

**Windows · PowerShell**

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

**macOS / Linux**

```sh
sh ./gradlew :app:assembleDebug :app:testDebugUnitTest
```

构建成功后，调试安装包位于 `app/build/outputs/apk/debug/app-debug.apk`。

### 测试

上述命令同时运行 JVM 单元测试。1.1 版已通过 6 项单元测试，并在 Android 15 虚拟设备上检查了品牌切换、底栏、空调和车况。完整的自动化界面测试尚未跑完，详见[验证记录](Verification.md)。

如需运行设备测试，请仅连接专用测试设备，再执行 `:app:connectedDebugAndroidTest` 任务。测试会向车库写入示例车辆并保存截图。

## 代码导览

应用使用 Kotlin 1.9.24、Jetpack Compose 和 Material 3 构建界面，通过 Navigation Compose 管理页面跳转。各品牌共享一套车辆状态规则，分别实现首页和车控界面。

| 位置 | 职责 |
| --- | --- |
| [MainActivity.kt](app/src/main/java/studio/autoverse/garage/MainActivity.kt) | 应用入口、页面导航与品牌主题 |
| [brandui](app/src/main/java/studio/autoverse/garage/brandui) | 四个品牌各自的首页、车况、车控与空调页面 |
| [core](app/src/main/java/studio/autoverse/garage/core) | 品牌界面注册表与共用组件 |
| [feature](app/src/main/java/studio/autoverse/garage/feature) | 车库管理、车型选择、车辆档案与行程 |
| [domain](app/src/main/java/studio/autoverse/garage/domain) | 车型目录、车控条件与车辆状态变化规则 |
| [data](app/src/main/java/studio/autoverse/garage/data) | 使用 Room 保存车辆，使用 DataStore 记录上次选择 |
| [vehicles](app/src/main/assets/vehicles) | 车型图片与不同视角的素材 |

## 素材与品牌说明

车辆图片由 AI 生成，详见[车辆素材说明](BrandResearch/VehicleAssets.md)。车身换色采用整图着色，玻璃和轮毂也可能轻微变色。

界面参考资料按品牌整理，见[比亚迪](BrandResearch/BYD/UI_Research.md)、[奥迪](BrandResearch/Audi/UI_Research.md)、[奔驰](BrandResearch/Mercedes/UI_Research.md)和[宝马](BrandResearch/BMW/UI_Research.md)。品牌名称与商标归各自权利人所有。公开分发前请核对相关素材与商标的使用授权。
