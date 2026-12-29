# 宝马 · My BMW

本地模拟车型为i7、X5。本报告整理界面参考和设计决策，具体车辆的支持项以模拟器配置为准。

## 公开参考

[德国展示页](https://www.bmw.de/de/my-bmw-app/my-bmw-app.html)突出整体车况、最后更新时间和大幅车图。[美国操作指南第 2 页](https://www.bmwusa.com/content/dam/bmw/marketUS/common/connected-drive/pdf/GSG_RemoteEngineStart.pdf#page=2)展示了从车辆状态转至远程服务的路径。

## AutoVerse 1.1 的设计

品牌入口首次直达 i7。先显示全车检查结果，车图下方用蓝色能源栏区分能源类型和续航。车控集中于远程服务区。去掉车库和车辆档案入口，底栏以车辆为当前项。此品牌未提供新参考截图，保留原有蓝白分区。

底部导航仅作展示，页面顶部没有车辆切换和编辑功能。使用系统返回键回到品牌列表，由外层车库管理车辆。

## 图像索引

图像按公开展示页归档，点来源查看上下文，点原图查看发布者提供的图像。没有将第三方截图打包进应用。展示页跨地区和版本，包含宣传合成图及社区示例。检索日为 2026-12-29，拍摄时间、客户端确切版本及未标注的车型均未知。地区按发布页面识别，不能据此推定中国区当前版本。未取得实机录屏。

| 页面或场景 | 发布站点 | 图像 |
|---|---|---|
| 主页 · 车况 | [www.toowoombabmw.com.au](<https://www.toowoombabmw.com.au/digital-services/my-bmw-app/>) | [原图](<https://media.adtorqueedge.com/api-landing-pages/bmw-au/service/my-bmw-app/stay-connected.webp>) |
| 主页 · 应用总览 | [www.autoplus.nu](<https://www.autoplus.nu/index.php/merken/bmw/5687-de-nieuwste-generatie-my-bmw-app-nu-beschikbaar-voor-nederlandse-bmw-rijders-en-fans?print=1&tmpl=component>) | [原图](<https://www.autoplus.nu/media/k2/items/cache/3169946584981c10d3371a102cc56bba_XL.jpg>) |
| 主页 · iX | [www.bmw.de](<https://www.bmw.de/de/my-bmw-app/my-bmw-app.html>) | [原图](<https://bmw.scene7.com/is/image/BMW/4.1-All-Good_0009_iOS6_DE_teaser%3A3to2?fit=wrap%2C+1&fmt=webp&wid=1493>) |
| 状态 · 门窗 | [www.motor-talk.de](<https://www.motor-talk.de/forum/kann-fenster-nicht-mehr-schliessen-bzw-oeffnen-ueber-die-app-t7630449.html>) | [原图](<https://img.motor-talk.de/media/forum-beitraege/bilder/kann-fenster-nicht-mehr-schliessen-bzw-oeffnen-ueber-die-app-t7630449/66987310/0_max.jpg>) |
| 状态 · X5 胎压 | [g05.bimmerpost.com](<https://g05.bimmerpost.com/forums/showthread.php?t=2030049>) | [原图](<https://i69.servimg.com/u/f69/12/93/90/57/screen10.png>) |
| 控制 · 门锁 | [www.reisacher.de](<https://www.reisacher.de/bmw/beratung-und-kauf/my-bmw-app/>) | [原图](<https://www.reisacher.de/images/content/1280x852/45779-03_Keyless_Feature_Carousel.jpg>) |
| 控制 · 远程操作 | [www.motor-talk.de](<https://www.motor-talk.de/bilder/remote-funktionen-my-bmw-app-g89916900/screenshot-20240727-221249-i211030290.html>) | [原图](<https://img.motor-talk.de/media/forum-beitraege/bilder/remote-funktionen-my-bmw-app-t7278949/68359731/0_original.jpg>) |
| 控制 · 充电管理 | [www.vertumotors.com](<https://www.vertumotors.com/bmw/info/bmw-app/>) | [原图](<https://www.vertumotors.com/custom/113530.jpg>) |
| 空调预调节 | [www.bmwusa.com](<https://www.bmwusa.com/explore/connecteddrive.html>) | [原图](<https://www.bmwusa.com/content/dam/bmw/marketUS/common/explore/connected-drive/2024/desktop/BMW-ConnectedDrive-Preconditioning.jpg.bmwimg.medium.jpg>) |
| 信息 · X5 | [www.otomoto.pl](<https://www.otomoto.pl/osobowe/oferta/bmw-x5-ID6HVRQy.html>) | [原图](<https://ireland.apollo.olxcdn.com/v1/files/eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJmbiI6ImJuOW1vOWF6Z2l1cTMtT1RPTU9UT1BMIiwidyI6W3siZm4iOiJ3ZzRnbnFwNnkxZi1PVE9NT1RPUEwiLCJzIjoiMTYiLCJhIjoiMCIsInAiOiIxMCwtMTAifV19.A-l8w--pwrqlHtPZt3Q87F72lfjOCJuhvQ7VpiJXDlw/image%3Bs%3D5120x0%3Bq%3D100>) |
| 入口标记 | [support.finn.com](<https://support.finn.com/hc/de-de/articles/13321756193553-My-BMW-App>) | [原图](<https://support.finn.com/hc/article_attachments/13326036502801>) |

[品牌功能说明](https://www.bmw.de/de/my-bmw-app/my-bmw-app.html)

