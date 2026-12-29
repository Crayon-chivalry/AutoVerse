# 奥迪 · myAudi / Audi connect

本地模拟车型为A6L、e-tron GT。本报告整理界面参考和设计决策，具体车辆的支持项以模拟器配置为准。

## 公开参考

[美国功能更新](https://www.audiusa.com/en/about-myaudi/whats-new/)展示车辆页、目标温度及座椅等选项。[德国展示页](https://www.audi.de/de/myaudi-informationen/)的充电视图以续航与车辆为中心，不同年代及地区的层级和明暗风格有差异。

## AutoVerse 1.1 的设计

本版以用户提供的 A6L 页面为主要参考。浅灰弧面背景上方左侧是续航和油量，右侧是车辆状态。中央为黑色 A6L。四个圆形按钮独立显示上锁、解锁、闪灯、闪灯鸣笛。下方依次是远程启动、停车位置与服务清单。底部依次为发现、服务、爱车、商城和我的。爱车以车头图标和深色文字突出。

底部导航仅作展示，页面顶部没有车辆切换和编辑功能。使用系统返回键回到品牌列表，由外层车库管理车辆。

## 图像索引

图像按公开展示页归档，点来源查看上下文，点原图查看发布者提供的图像。没有将第三方截图打包进应用。展示页跨地区和版本，包含宣传合成图及社区示例。检索日为 2026-12-29，拍摄时间、客户端确切版本及未标注的车型均未知。地区按发布页面识别，不能据此推定中国区当前版本。未取得实机录屏。

| 页面或场景 | 发布站点 | 图像 |
|---|---|---|
| 主页 · A6 e-tron | [www.audi.de](<https://www.audi.de/de/myaudi-informationen/>) | [原图](<https://emea-dam.audi.com/adobe/assets/urn%3Aaaid%3Aaem%3A194f35eb-827a-4c32-86de-6501eae40a91/as/1920x1080_myAudi-app-dashboard_01.jpg?width=1886>) |
| 主页 · Q5 | [www.audiworld.com](<https://www.audiworld.com/forums/q5-sq5-mkii-discussion-218/myaudi-app-no-longer-has-button-lock-unlock-doors-3089027/>) | [原图](<https://cimg9.ibsrv.net/gimg/www.audiworld.com-vbulletin/864x1939/screenshot_20251211_102719_241bd12a80f37361e6eea0f5de34ee040a295fa2.png>) |
| 主页 · 早期概览 | [www.autoevolution.com](<https://www.autoevolution.com/news/audi-releases-update-for-iphone-and-android-apps-new-features-included-143755.html>) | [原图](<https://s1.cdn.autoevolution.com/images/news/gallery/audi-releases-update-for-iphone-and-android-apps-new-features-included_2.jpg>) |
| 状态 · 整车 | [www.audi.ca](<https://www.audi.ca/en/about-myaudi/>) | [原图](<https://nar-dam.audi.com/adobe/assets/urn%3Aaaid%3Aaem%3A3ec660d0-9953-41bd-b9ac-b1d7a0202a6a/as/Picture20-1920x1920.jpg?auto=webp&width=1886>) |
| 状态 · 车门 | [www.audiworld.com](<https://www.audiworld.com/forums/q7-mkii-discussion-211/audi-connects-keeps-showing-door-opened-2909912/>) | [原图](<https://www.audiworld.com/forums/attachments/q7-mkii-discussion-211/61396d1479853776-audi-connects-keeps-showing-door-opened-img_0531.png.png>) |
| 控制 · 车锁 | [www.audiusa.com](<https://www.audiusa.com/en/inside-audi/innovation/audi-connect/audi-connect-all-features/>) | [原图](<https://nar.media.audi.com/is/image/audinar/nemo/ca/NoMo/Audi-Connect/redesign-2023/v2/833x496_RemoteLock.jpg?width=1886>) |
| 控制 · A6 | [www.motor-talk.de](<https://www.motor-talk.de/forum/blinken-und-hupe-ueber-die-app-aktivieren-t8378723.html>) | [原图](<https://img.motor-talk.de/media/forum-beitraege/bilder/blinken-und-hupe-ueber-die-app-aktivieren-t8378723/72910351/2_max.jpg>) |
| 控制 · 充电 | [www.audi.fr](<https://www.audi.fr/fr/univers-myaudi/les-fonctionnalites/audi-functions-on-demand/audi-smartphone-interface/>) | [原图](<https://emea-dam.audi.com/adobe/assets/urn%3Aaaid%3Aaem%3A4f040dab-2bd2-4c1e-bdba-ba3e357aa7c3/as/1920x1920_myAudi_12062024.png?auto=webp&width=1728>) |
| 空调控制 | [www.audi.ca](<https://www.audi.ca/en/models/q8-e-tron/sq8-e-tron/>) | [原图](<https://nar-dam.audi.com/adobe/assets/urn%3Aaaid%3Aaem%3A3da1359a-d1f7-430e-a89c-5412d41f680e/as/1920x1920-q4_2021_2508.jpg?width=1152>) |
| 信息 · 手机界面 | [www.audi.fr](<https://www.audi.fr/fr/univers-myaudi/les-fonctionnalites/audi-functions-on-demand/audi-smartphone-interface/>) | [原图](<https://media.audi.com/is/image/audi/nemo/fr/myaudi/mmi-navigation/1X1_2.jpg?auto=webp&width=1728>) |
| 入口图标 | [apps.apple.com](<https://apps.apple.com/us/app/myaudi/id440464115>) | [原图](<https://is1-ssl.mzstatic.com/image/thumb/PurpleSource221/v4/3b/cf/6f/3bcf6fc5-20a6-fffc-8345-05bd5a401aa6/Placeholder.mill/1200x630wa.jpg>) |

[品牌功能说明](https://www.audiusa.com/en/about-myaudi/whats-new/)

