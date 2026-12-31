# AutoVerse 1.7.0 · 验证记录

- versionCode 11，签名与 1.6.0 相同。包中已注册两个小组件，包含点火音效和 32 张载具图片。
- 16 项 JVM 单元测试通过，新增机库状态限制与小组件按钮分配测试。
- Android 15 虚拟设备通过 GarageFlowTest#newShowrooms，覆盖 Apollo 启停与计时，F-35A 启停、舱盖、航灯、展灯、视角与档案。音频文件已单独试听，虚拟设备未开启音频输出。
- WidgetPreviewTest 在样例桌面中渲染实际 RemoteViews。WidgetHostTest 绑定了两个大组件及一个小组件，验证快捷操作、同款车辆互不影响、换绑及删除后的状态。首次测试未收到预期的飞机状态，调整事件标识与刷新流程后复测通过。
- 未覆盖实体手机、各厂商桌面的拖放与尺寸差异、全车型回归。
- 调试 APK SHA-256 为 876D51FF32BC4869CC660BFCD75891F078EE3842AEC3FC98E26299CCBFA9BB55

---

# AutoVerse 1.6.0 · 验证记录

- versionCode 10，调试包签名与 1.5.0 一致。安装包中 32 张载具图与源码对应文件逐一核对一致。未声明定位权限，未注册桌面小组件。
- 14 项 JVM 单元测试通过，包含 16 个条目及 10 个桌面入口之间的切换。
- Android 15 虚拟设备上通过 GarageFlowTest#newShowrooms、LauncherDeviceTest 和 WidgetPreviewTest。已测试新增载具的添加与打开，Apollo 解锁、动力启停、视角切换和计时操作，F-35A 切换角度、切换至落日余晖、关闭展灯并打开档案。小组件测试仅验证设计稿渲染。
- 未进行实体手机测试及全车型回归。
- APK SHA-256 为 CDE71ED96719D0C5BFBE0F784EB3EBB0E06EFF4FF26008DA762ED4805B366F6A

---

# AutoVerse 1.5.0 · 验证记录

- 已完成调试构建和签名校验，versionCode 为 9，与 1.4.1 版使用同一签名。安装包中的 28 张车图与源码逐一核对一致。
- 14 项 JVM 单元测试通过。新增用例验证空车库、同品牌与同名车辆的独立选择、重名编号在列表重排时保持一致。
- Android 15 虚拟设备上，sameBrandPicker 验证了从旧版升级、保留已有车辆、添加两辆奔驰、分别进入对应车控页、返回列表及重建页面后保留选择。emptyPicker 独立验证了空车库提示与添加按钮。全新虚拟设备在测试中掉线，未完成该设备上的完整回归。
- 本次没有进行实体手机验证或全车型界面回归。
- 调试 APK SHA-256 为 819EA5A4198695D1275A20D527D0DCFDB72623708F74305DDFBABD0FD9D035B3

---

# AutoVerse 1.4.1 · 验证记录

- 调试构建与 APK 签名校验通过，versionCode 为 8。签名与 1.4.0 一致。
- 12 项 JVM 单元测试均通过，新增测试覆盖车牌位置缩放、居中、侧视图及其他车型排除逻辑。
- Android 15 虚拟设备上的 FrontPlateDeviceTest 通过。测试使用实际 CarImage 组件绘制两款车，对前牌横向取样并确认像素为白色。[查看渲染结果](Screenshots/chery-plates.png)
- 白牌在车身着色之后绘制。原始 PNG 保留原样，更换素材时应同步更新 Elements.kt 中的车牌坐标。本次仅回归车牌相关组件，未在实体手机上验证。
- 调试 APK SHA-256 为 2010EF82D21B16A9CD0F21F919C94802E090ABB2CB3D8D73FAE39D9FF1C466A0

---

# AutoVerse 1.4.0 · 验证记录

- 版本 1.4.0，versionCode 7。已完成调试构建和 APK 签名验证。已逐一核对安装包内 14 款车型的 28 张图与源码中的 PNG 文件。
- 10 项 JVM 单元测试全部通过，覆盖车型目录、旧车型过滤、2027 款艾瑞泽8 PRO 初始状态、车辆控制和桌面入口切换。
- Android 15 虚拟设备已通过 LauncherDeviceTest。逐一切换全部 8 套入口，检查当前只有一个启动项，核对名称并恢复初始入口。[查看系统读取的图标](Screenshots/launcher-grid.png)
- 更新车图之前，奇瑞首页定位文字的保存、重新选择后读取、恢复默认均通过了设备测试。[早期首页](Screenshots/chery-home.png)及[早期设置页](Screenshots/chery-settings.png)仅展示布局，车图以新版 README 为准。
- 最终 APK 在 Android 15 虚拟设备冷启动成功。设备在截图时多次断开，未完成新版定位设置和全部新增车型的界面回归。
- 没有在实体手机上验证各厂商桌面的遮罩、缓存刷新或快捷方式位置。车辆图片为参考渲染，未对每个配置和年款进行实车核验。
- 调试 APK SHA-256 为 65FD7DD9DA0E0E1C89169DE81206829C1AE83F4E00E22AB4D732C4C9ECE9E48F

---

# AutoVerse 1.3.1 · 验证记录

- 版本 1.3.1，versionCode 6。包名及调试签名与 1.2.1 一致。
- 9 项 JVM 单元测试通过。新增用例覆盖 7 种桌面入口之间的 49 种切换组合、恢复默认入口、修复中断状态和按车辆保存奥迪名称。
- Android 15 虚拟设备上的 LauncherDeviceTest 通过。测试逐一切换入口，向系统查询启动项、核对标签、绘制[图标预览](Screenshots/launcher-grid.png)，最后恢复初始入口。每次查询仅返回一个启动项。
- 未逐一测试各手机厂商的桌面快捷方式缓存、图标位置和最近任务显示。未在实体手机或 Android 8–12 上进行验证。
- 调试 APK SHA-256 为 A3725ADD2BF170B437A0702D608749CBF06F68DA83315B065AF34E9741DB77C6

---

# AutoVerse 1.2.1 · 验证记录

- 版本 1.2.1，versionCode 4。重绘奔驰首页、玻璃光带、车身阴影、车控状态灯和底栏。位置卡片保持隐藏。
- 调试构建成功，6 项 JVM 单元测试通过。在 Android 15 虚拟设备检查了本轮首版的迈巴赫 S 480 的[锁止](Screenshots/maybach.png)和[解锁](Screenshots/maybach-unlocked.png)状态。之后微调了扇叶、留白与底栏下方的卡片位置。虚拟设备离线，未完成微调后的运行复核，所附两张截图为微调前的界面。未做全车型回归或实体手机验证。
- 调试 APK SHA-256 为 4569F34238C6D9F91015A8284FAE631498AEB716C500C6FA2B7E80117D115FEC

---

# AutoVerse 1.2 · 验证记录

- 版本 1.2.0，versionCode 3。新增奔驰迈巴赫 S 480、小米 SU7，保留原有车型和数据库结构。
- 调试构建成功，6 项 JVM 单元测试通过。在 Android 15 虚拟设备上检查了[品牌选择](Screenshots/brands.png)、奔驰和[小米](Screenshots/su7.png)。虚拟设备多次离线，未完成 SU7 视角与空调交互复测。本轮未做全车型自动化回归或实体手机验证。
- 位置卡片固定隐藏，未接入地图。小米的车位、附近充电站和泊车信息为静态示例。
- 调试 APK SHA-256 为 8F04B3A107C6635BD0D1AD2E4DBD2688D24F99FCFA50999BF6771A26A8E4BAED

---

# AutoVerse 1.1 · 验证记录

- 安装包 AutoVerse-1.1-debug.apk，为 Android 8.0 及以上的本地调试版。包名 studio.autoverse.garage，版本号 1.1.0，versionCode 2。
- 与 1.0 的 SHA-256 签名证书摘要一致。使用 Android Build Tools 检查签名和 zipalign 对齐。清单未请求网络、蓝牙或定位权限。
- 构建环境为 JDK 17、Gradle 8.9 和 Android SDK 34。六项 JVM 单元测试通过，覆盖车型目录、独立车辆、门锁、空调、座椅、能源与告警。
- 车辆数据使用原 Room 表结构。DataStore 新增各品牌的使用记录，首次进入某品牌时优先使用已在车库的该品牌车辆。
- 界面验证采用独立的 Android 15 x86_64 虚拟设备，640 × 1280 像素。原先另一台虚拟设备中途离线。未在实体手机上验证。不同系统的字体、手势条和状态栏会影响留白。

## 首页参考与差异

首张参考图中仅明确显示海洋系列。为对应白色 SUV 外形，默认选取宋 PLUS EV，并使用图中的昵称作为可编辑的示例值。第二张参考图中的奥迪 A6L 使用黑色外观。两张图中的具体渲染、图标、状态数值与部分文案为应用自绘或本地生成。没有使用截图中的位置、平台水印或双重系统状态栏。奔驰、宝马沿用既有设计，底栏为展示布局，未收到对应的目标版本截图。

## 运行记录

- 使用系统点按和截图命令从品牌选择页分别进入比亚迪、奔驰、宝马和奥迪，无中间车型选择步骤。检查各品牌主页没有车库和车辆编辑入口。
- 逐一点击底栏五个位置，点击结束后仍停留在对应车辆首页。比亚迪的浮动底栏已阻止点击穿透至行程和能源卡片。
- 实测比亚迪空调卡片进入调温页，奥迪解锁后从车辆状态进入详情并显示未锁车。系统返回后从外层车库可见四辆车。
- 自动化界面测试曾因虚拟设备离线中断，上述交互检查通过系统点按与截图另行完成。未完成 9 款车和所有控制组合的全量回归。

## 截图

[比亚迪](Screenshots/ocean.png) · [奥迪](Screenshots/audi0.png) · [奔驰](Screenshots/benz0.png) · [宝马](Screenshots/bmw0.png) · [车库](Screenshots/garage.png) · [空调](Screenshots/climate.png) · [车况](Screenshots/status.png)

APK SHA-256 为 `7DC633ECD8EEE6D383697BB3D2EB7BE17A8BC136EB1C3CCF285F8559CC217F4B`。
