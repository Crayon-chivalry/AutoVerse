# 奔驰 · Mercedes-Benz / Mercedes me

本地模拟车型为S 级、EQS。本报告整理界面参考和设计决策，具体车辆的支持项以模拟器配置为准。

## 公开参考

[美国移动应用介绍](https://www.mbusa.com/en/mobile-applications)列举了远程启动、上车前预调温、车锁与定位，具体能力受车型限制。印度公开主页采用深色背景，车辆形象与设备状态相邻。

## AutoVerse 1.1 的设计

品牌入口首次直达 S 级。衬线车型名称、深蓝聚光背景、车锁和空调双卡。行程与控制移入正文，固定底栏以车辆为当前项。此品牌未提供新参考截图，保留原有深色视觉。

底部导航仅作展示，页面顶部没有车辆切换和编辑功能。使用系统返回键回到品牌列表，由外层车库管理车辆。

## 图像索引

图像按公开展示页归档，点来源查看上下文，点原图查看发布者提供的图像。没有将第三方截图打包进应用。展示页跨地区和版本，包含宣传合成图及社区示例。检索日为 2026-12-29，拍摄时间、客户端确切版本及未标注的车型均未知。地区按发布页面识别，不能据此推定中国区当前版本。未取得实机录屏。

| 页面或场景 | 发布站点 | 图像 |
|---|---|---|
| 主页 · 车辆概览 | [www.mercedes-benz.com.my](<https://www.mercedes-benz.com.my/passengercars/buy/digital-extras-overview/apps.html>) | [原图](<https://www.mercedes-benz.com.my/content/dam/australia/passengercars/buy/mercedes-benz-app.jpg/1751435761938.jpg?im=Crop%2Crect%3D%280%2C235%2C1884%2C1413%29%3BResize%3D%28900%2C675%29>) |
| 主页 · EQE SUV | [www.mercedes-benz.co.in](<https://www.mercedes-benz.co.in/passengercars/services/mercedes-me/apps.html>) | [原图](<https://www.mercedes-benz.co.in/content/dam/retail/india/Digital_Extras_Macro_Mercedes-Benz%20App_Homescreen_Smartphone_Galaxy_Android_M3_RGB%20preview.jpg/1770024795958.jpg?im=Crop%2Crect%3D%280%2C240%2C825%2C618%29%3BResize%3D%28900%2C674%29>) |
| 主页 · 应用入口 | [www.mercedes-benz.co.in](<https://www.mercedes-benz.co.in/passengercars/services/mercedes-me/apps.html>) | [原图](<https://www.mercedes-benz.co.in/content/dam/retail/india/Digital_Extras_Macro_Mercedes-Benz%20App_Homescreen_Smartphone_Galaxy_Android_M3_RGB%20preview.jpg/1770024255015.jpg?im=Crop%2Crect%3D%285%2C190%2C817%2C612%29%3BResize%3D%282730%2C2045%29>) |
| 状态 · 车窗 | [www.mercedes-benz.es](<https://www.mercedes-benz.es/passengercars/buy/digital-extras-overview/comfort.html>) | [原图](<https://www.mercedes-benz.es/content/dam/hq/passengercars/buy/digital-extras/comfort/remote-functions/12-2025/images/mercedes-benz-digital-extras-comfort-remote-remote-window-closing-764x573-12-2025.jpg/1771326935550.jpg?im=Crop%2Crect%3D%280%2C0%2C764%2C573%29%3BResize%3D%28512%2C384%29>) |
| 状态 · 胎压 | [www.computerbase.de](<https://www.computerbase.de/news/mobilitaet/mercedes-me-apps-2020-android-ios.73056/>) | [原图](<https://pics.computerbase.de/9/4/2/3/8/article-600x600.5c9f6b86.jpg>) |
| 控制 · 门锁 | [www.mercedes-benz.co.th](<https://www.mercedes-benz.co.th/en/passengercars/buy/digital-extras-overview/remote.html>) | [原图](<https://www.mercedes-benz.co.th/content/dam/thailand/passenger%20cars/Image/MercedesME/digital-extras/img-textmedia-remotelockingunlocking_3000.jpg/1740040895982.jpg?im=Crop%2Crect%3D%28478%2C462%2C2060%2C2060%29%3BResize%3D%28800%2C800%29>) |
| 控制 · 寻车 | [www.mercedes-benz.sk](<https://www.mercedes-benz.sk/passengercars/buy/digital-extras-overview/excellence-package.html>) | [原图](<https://www.mercedes-benz.sk/content/dam/hq/passengercars/services/mercedes-me/img-textmedia-remotevehiclefinder.jpg/1753972781682.jpg?im=Crop%2Crect%3D%28235%2C0%2C1413%2C1884%29%3BResize%3D%28600%2C800%29>) |
| 控制 · 车载功能 | [www.mercedes-benz.co.th](<https://www.mercedes-benz.co.th/en/passengercars/buy/digital-extras-overview/apps.html>) | [原图](<https://www.mercedes-benz.co.th/content/dam/thailand/aftersales/digital-extras/mercedes-benz-app-3.jpg/1743045976131.jpg?im=Crop%2Crect%3D%280%2C0%2C1260%2C1260%29%3BResize%3D%281500%2C1500%29>) |
| 空调预调节 | [www.mercedes-benz.com.au](<https://www.mercedes-benz.com.au/passengercars/services/mercedes-me/digital-extras/remote.html>) | [原图](<https://www.mercedes-benz.com.au/content/dam/australia/passengercars/services/programming-of-charging-settings-and-pre-entry-climate-control.jpg/1740123579717.jpg?im=Crop%2Crect%3D%280%2C0%2C764%2C573%29%3BResize%3D%28512%2C384%29>) |
| 信息 · 车辆状态 | [www.financialexpress.com](<https://www.financialexpress.com/auto/car-news/mercedes-me-smartphone-app-explained-over-30-features-and-other-digital-initiatives-by-mercedes-benz/1723511/>) | [原图](<https://financialexpresswpcontent.s3.amazonaws.com/uploads/2019/10/mercedes-me-smartphone-app-2007-onwards-main.jpg>) |
| 入口图标 | [apps.apple.com](<https://apps.apple.com/ie/app/mercedes-benz/id1487652920>) | [原图](<https://is1-ssl.mzstatic.com/image/thumb/Purple211/v4/aa/91/6b/aa916bb2-375a-5a7c-5747-bde5dda72a48/MyStarAppIcon-0-0-1x_U007ephone-0-1-0-sRGB-0-85-220.jpeg/1200x630wa.png>) |

[品牌功能说明](https://www.mbusa.com/en/mobile-applications)

