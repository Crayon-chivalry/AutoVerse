# AutoVerse · 多品牌 Android 车库

用 Kotlin 和 Jetpack Compose 开发的离线车库，收录比亚迪、奥迪、奔驰、宝马、小米、奇瑞和阿波罗 7 个品牌的 15 款汽车，另设 F-35A 互动机库。在「我的车辆」点选已添加的车，即可进入对应的车辆首页，切换车身视角、查看车况，或试用门锁、空调等功能。

| 空车库 | 我的车辆 | 奔驰 E 300 L |
| :---: | :---: | :---: |
| ![空车库](Screenshots/picker-empty.png) | ![同品牌直接切换](Screenshots/picker-cars.png) | ![立标版 E 300 L](Screenshots/e300l.png) |

> AutoVerse 是非官方的界面与交互演示项目。无需登录，车辆状态、行程和位置均为本地示例数据。应用未接入厂商服务，无法读取或控制真实车辆。

## Project EVO 与 F-35A

| Apollo Project EVO | F-35A · 冰蓝机库 | F-35A · 落日余晖 |
| :---: | :---: | :---: |
| ![Apollo](Screenshots/apollo-run.png) | ![机库](Screenshots/flight.png) | ![舱盖](Screenshots/canopy.png) |

在「添加车辆」中选择「阿波罗」或「战斗机」，加入后从[我的车辆](Screenshots/picker16.png)打开。两套界面均为独立设计，所有交互都在本机完成。

- Project EVO 先点「解锁」，再点「启动动力」。[点火时](Screenshots/apollo-run.png)播放约 4.2 秒的原创超跑音效，转速条升高后回落，地面灯带随之变化。点击「启动音效」可静音。音效由 Sound 生成并经裁剪和淡入淡出处理，并非实车录音。
- F-35A 支持引擎启停、舱盖开合、航灯、展灯和机身视角。引擎运行时无法开启舱盖，舱盖开启时无法启动引擎。机库内可切换冰蓝、极光和落日三种环境。引擎、舱盖和航灯状态按飞机保存。舱盖使用轮廓示意。
- 停车位置仍使用本地示意图和手动文字。

## Android 桌面小组件

1. 在车库添加至少一辆车或一架飞机。长按手机桌面空白处，打开「小组件」或「桌面工具」，查找 AutoVerse。
2. 放置「爱车展示」或「快捷控制」，在弹出的列表中选择载具。
3. 点车图进入对应页面。点组件左上方名称可以重新绑定，移除车辆后组件会提示重新选择。

| 大小 | 用途 |
| --- | --- |
| 2×2 爱车展示 | 展示车辆续航或飞机运行状态 |
| 4×2 快捷控制 · 汽车 | 车锁、空调、闪灯、鸣笛 |
| 4×2 快捷控制 · 飞机 | 引擎、舱盖、航灯、视角 |

每个组件独立绑定车库记录。多个组件也可以绑定同一辆车。闪灯和鸣笛会显示本地提示并写入操作记录。不同桌面可用尺寸可能有差异。

[查看组件布局](Screenshots/widgets.png)

## 车辆列表与切换

首页只展示自己添加的车辆。升级后沿用原有车库，每辆车保留独立的设置和记录。添加新车时会选中它，点击车辆卡片即可打开对应的品牌界面。

## 新增车型预览

| 2027 款艾瑞泽8 PRO 与艾瑞泽8 | 奥迪 A8L 霍希创始人版 |
| :---: | :---: |
| ![艾瑞泽8 PRO 和艾瑞泽8 白色前牌](Screenshots/chery-plates.png) | ![A8L 霍希前侧](app/src/main/assets/vehicles/horch_0.png) |
| ![艾瑞泽8 PRO 侧面](app/src/main/assets/vehicles/arrizoPro_1.png) | ![A8L 霍希侧面](app/src/main/assets/vehicles/horch_1.png) |

## 奇瑞汽车与停车位置

艾瑞泽8 PRO 和艾瑞泽8 的前车牌均显示为纯白空牌，切换车漆后保持白色。车辆档案里填写的车牌号只用于车库信息。

点击奇瑞或奥迪首页右上角的六边形，输入地址并保存。地址按车辆单独保存，支持恢复默认。奇瑞使用随应用打包的静态街道图，修改文字不会移动图钉或请求定位权限。奔驰的位置卡片仍保持隐藏。

## 桌面图标与名称

![Android 15 读取的各套桌面图标和名称](Screenshots/launcher-grid.png)

默认启用「桌面图标和名称跟随品牌」。选择车辆后，桌面启动入口和最近任务使用对应品牌的图标和名称。返回车辆列表会保留当前车辆。图中展示了可切换的全部样式，每次只启用一个入口。

| 当前车辆 | 桌面名称 |
| --- | --- |
| 阿波罗 | Apollo EVO |
| 战斗机 | F-35 |
| 奇瑞 | 奇瑞汽车（红底白色车标和 CHERY 字标） |
| 小米 | 小米汽车 |
| 奔驰 | 梅赛德斯-奔驰 |
| 宝马 | My BMW |
| 比亚迪 | 比亚迪 |
| 奥迪 | 一汽奥迪（默认）或上汽奥迪 |

点击「管理」，在奥迪车辆卡片中点选桌面名称，每辆车单独记忆。关闭车库顶部的跟随开关或移除全部车辆后，入口恢复为 AutoVerse。系统应用信息仍使用 AutoVerse，切换入口不会生成多个应用。部分桌面可能延迟刷新或移除旧快捷方式，可从应用列表重新拖到桌面。

## 车型一览

| 品牌 | 代表车型 | 其他可选车型 |
| --- | --- | --- |
| [比亚迪](Screenshots/ocean.png) | 宋 PLUS EV | 汉 EV、唐 DM-i |
| [奥迪](Screenshots/audi0.png) | A6L | A8L 霍希、RS 7 |
| [奔驰](Screenshots/maybach.png) | 迈巴赫 S 480 | 迈巴赫 S 680、E 300 L |
| [奇瑞](Screenshots/chery-plates.png) | 2027 款艾瑞泽8 PRO | 艾瑞泽8 |
| [小米](Screenshots/su7.png) | Xiaomi SU7 | — |
| [宝马](Screenshots/bmw0.png) | i7 | X5 |
| [阿波罗](Screenshots/apollo.png) | Project EVO | — |
| [战斗机](Screenshots/flight.png) | F-35A | — |

1.4 版移除了普通奔驰 S 级、EQS 和奥迪 e-tron GT。这些车型的旧记录保留在本地数据库中，不在车库显示。如上次选择的车辆已下架，启动时会切换到车库中仍可用的车辆。

## 上手体验

1. 首次打开时首页显示「请添加车辆」。点「添加车辆」，选择品牌和车型后回到列表。点选任一车辆进入车控首页，点车图切换前侧或正侧视角。
2. **试用车控**。在比亚迪首页左右滑动快捷按钮，点击空调卡片的空白区域进入温度与风量设置。奥迪可从「Audi Connect服务」展开更多控制。
3. **查看车况**。解锁后打开车门，再进入车况页查看变化。重新上锁前，需要关闭动力、车门和后备箱。
4. 使用系统返回手势回到「我的车辆」。同品牌、同车型的车可分别添加，重名时列表会显示编号。点「管理」可以编辑昵称、车牌、车身颜色、收藏置顶或移除车辆。

| 品牌选择（早期版本） | 我的车库（早期版本） | 空调控制 | 车辆状态 |
| :---: | :---: | :---: | :---: |
| ![品牌选择页](Screenshots/brands.png) | ![车库中的四辆车](Screenshots/garage.png) | ![比亚迪空调控制页](Screenshots/climate.png) | ![奥迪车辆状态页](Screenshots/status.png) |

奔驰首页可左右滑动切换两组车控，解锁后锁扣打开，按钮下沿的状态灯变为红色。首页保留隐藏位置卡片，未接入地图或定位服务。E 300 L 采用黑色车身、引擎盖立标和横向镀铬格栅。小米的车位、快充站、泊车辅助和钥匙信息仅供展示，点击温度卡片可设置空调。

各品牌的底部导航栏仅作展示，点击不会切换页面。停车地图为示意图，哨兵模式、遥控驾驶、日历等栏目未接入实际服务。

## 本地运行

当前版本为 **1.7.0**，支持 Android 8.0（API 26）及以上。准备好 JDK 17、Android SDK Platform 34 和 Build Tools 34.0.0。项目自带 Gradle 8.9 Wrapper，首次同步需要联网下载依赖。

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

上述命令同时运行 JVM 单元测试。1.7.0 版已通过 16 项单元测试。Android 15 上已验证引擎状态切换、机库互动以及小组件布局。未执行全部车型的界面测试，详见[验证记录](Verification.md)。

如需运行设备测试，请仅连接专用测试设备，再执行 `:app:connectedDebugAndroidTest` 任务。测试会向车库写入示例车辆并保存截图。

## 代码导览

应用使用 Kotlin 1.9.24、Jetpack Compose 和 Material 3 构建界面，通过 Navigation Compose 管理页面跳转。各品牌共享一套车辆状态规则，分别实现首页和车控界面。

| 位置 | 职责 |
| --- | --- |
| [MainActivity.kt](app/src/main/java/studio/autoverse/garage/MainActivity.kt) | 应用入口、页面导航与品牌主题 |
| [brandui](app/src/main/java/studio/autoverse/garage/brandui) | 各品牌首页、F-35A 展厅与详情页，奔驰和小米共用车况、车控及空调布局 |
| [widgets](app/src/main/java/studio/autoverse/garage/widgets) | 桌面绑定、载具卡片与快捷按钮 |
| [core](app/src/main/java/studio/autoverse/garage/core) | 品牌界面注册表与共用组件 |
| [feature](app/src/main/java/studio/autoverse/garage/feature) | 车库管理、车型选择、车辆档案与行程 |
| [domain](app/src/main/java/studio/autoverse/garage/domain) | 车型目录、车控条件与车辆状态变化规则 |
| [data](app/src/main/java/studio/autoverse/garage/data) | 使用 Room 保存车辆，使用 DataStore 记录上次选择 |
| [vehicles](app/src/main/assets/vehicles) | 车型图片与不同视角的素材 |

## 素材与品牌说明

车辆图片由 AI 生成，详见[车辆素材说明](BrandResearch/VehicleAssets.md)。车身换色采用整图着色，玻璃和轮毂也可能轻微变色。

界面参考资料按品牌整理，见[比亚迪](BrandResearch/BYD/UI_Research.md)、[奥迪](BrandResearch/Audi/UI_Research.md)、[奔驰](BrandResearch/Mercedes/UI_Research.md)和[宝马](BrandResearch/BMW/UI_Research.md)。品牌名称与商标归各自权利人所有。公开分发前请核对相关素材与商标的使用授权。
