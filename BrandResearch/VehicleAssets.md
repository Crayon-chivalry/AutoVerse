# 1.1 车辆与背景素材

根据用户提供的两张截图，通过内置 ImageGen 生成玻璃建筑背景和两张双角度车图。未打包截图原件、真实位置或水印。黑色 A6L 替换了 1.0 的银色素材，新增宋 PLUS EV。车辆图片以 PNG 形式存放在 app/src/main/assets/vehicles/，0 为前侧视角，1 为侧面。以下为新增素材的路径与生成提示词。

## app/src/main/assets/glass.png

Create a square background asset ONLY from the TOP SCENE of the reference app screenshot. Match the exact background photograph/CG render behind the vehicle. Completely remove car, text, numbers, controls, buttons, icons, status bar, UI, people, shadows of car. Square 1:1 full bleed. Airy pale sky-blue sky from muted sky blue at top to white horizon, subtle soft cloudy variation. Futuristic clear transparent angular pale blue folded glass building with thin blue edges concentrated in far right half. Its rightmost edge rises to y=39%, its left edge starts at x=41%, y=50%. Almost empty sky on left. Horizon at y=70%. Very pale blue reflective pool floor with soft horizontal ripples on bottom 30%, building reflected, fading to near white at bottom edge. Precisely echo the reference background. No vehicles or typography anywhere.

## vehicles/ocean_0.png 和 ocean_1.png

Transparent PNG wide 1:1 square product sprite sheet with two individual realistic full cutouts of the white BYD Song PLUS EV (BYD Seal U) SUV from the screenshot. TOP HALF: reproduce the exact vehicle from the image, keep same front three-quarter angle facing left, identical slim double black headlights, black glass roof, dark windows, chrome, silver white body, black rims, realistic soft shadow under wheels. BOTTOM HALF: exact same car but pure side view nose left. Both centered horizontally in respective halves with transparent separation, occupy 85% width each, show WHOLE cars. Remove all UI, all text, all background. Soft studio light, black blank plates. Only two cars on true transparent background.

## vehicles/audi0_0.png 和 audi0_1.png

Make a square transparent PNG sprite sheet with TWO renders of the exact glossy BLACK Audi A6L sedan from the attached phone screenshot. TOP half is identical to reference in make, slim headlights, black grille with four rings, wheel style, broad shadow, same front three quarter angle facing left. BOTTOM HALF: exact same black car seen from side profile facing left. Both centered horizontally in respective halves with transparent separation, occupy 91% width each, show WHOLE cars and include dark shadow under wheels. Clean realistic automotive product photography, silver reflections, black paint, neutral studio light. Remove all UI, all text, all backgrounds. Just the two isolated cars on transparent.

## 1.0 原始素材记录

# 车辆图像来源

由内置 ImageGen 生成四张透明图集，各按行列分成 4 张 PNG。项目路径为 `app/src/main/assets/vehicles/`，文件名的第一个数字表示车型顺序，下划线后的 0 为前侧，1 为侧面。换色采用运行时色彩矩阵，会一并影响玻璃和轮毂。车身细节为生成示意。以下是实际使用的提示词。

## byd0_0.png 至 byd1_1.png

Use case: product-mockup. Deliver ONE panoramic 2:1 transparent PNG sprite sheet for Android vehicle configurator, 2048 x 1024, an immaculate regular 2-column, 2-row grid. EXACTLY FOUR individual full car cutouts total, each centered in its own equal quadrant. Top row: a pearl white 2024 BYD Han EV sedan with narrow chrome front blade and slim headlights shown twice. Bottom row: a glacier silver 2024 BYD Tang DM-i 7-seater SUV with its large horizontally lined grille shown twice. In BOTH rows the LEFT quadrant shows the front three quarter view from a slightly low realistic perspective, front pointing LEFT towards viewer with ample side body visible, and RIGHT quadrant shows the identical vehicle in a precise side profile, nose to left. All four same large width, approximately 44% of canvas each. Every vehicle entirely visible, sharp and photorealistic, correct body proportions and alloy wheels. Tiny blank dark plates. Studio automotive advertising quality, softbox reflections, dark smoked windows, subtle dark contact shadow beneath tires fading into transparency. Generous transparent separation between cells, outside margins. Floating on genuine transparent canvas with no floor, no background, no grid lines, no labels, no captions, no watermarks.

## benz0_0.png 至 benz1_1.png

Use case: product-mockup. Deliver ONE panoramic 2:1 transparent PNG sprite sheet for Android vehicle configurator, 2048 x 1024, an immaculate regular 2-column, 2-row grid. EXACTLY FOUR individual full car cutouts total, each centered in its own equal quadrant. Top row: a platinum silver 2024 Mercedes Benz S-Class W223 luxury sedan with classic chrome grille and tiny standing hood ornament shown twice. Bottom row: an iridium silver 2024 Mercedes Benz EQS electric liftback V297 with a glossy black full face EV grille shown twice. In BOTH rows the LEFT quadrant shows the front three quarter view from a slightly low realistic perspective, front pointing LEFT towards viewer with ample side body visible, and RIGHT quadrant shows the identical vehicle in a precise side profile, nose to left. All four same large width, approximately 44% of canvas each. Every vehicle entirely visible, sharp and photorealistic, correct body proportions and alloy wheels. Tiny blank dark plates. Studio automotive advertising quality, softbox reflections, dark smoked windows, subtle dark contact shadow beneath tires fading into transparency. Generous transparent separation between cells, outside margins. Floating on genuine transparent canvas with no floor, no background, no grid lines, no labels, no captions, no watermarks.

## bmw0_0.png 至 bmw1_1.png

Use case: product-mockup. Deliver ONE panoramic 2:1 transparent PNG sprite sheet for Android vehicle configurator, 2048 x 1024, an immaculate regular 2-column, 2-row grid. EXACTLY FOUR individual full car cutouts total, each centered in its own equal quadrant. Top row: a metallic ice silver BMW i7 2024 G70 executive electric sedan with split headlights and large twin kidney grilles shown twice. Bottom row: a pearl white BMW X5 2024 G05 LCI muscular SUV shown twice. In BOTH rows the LEFT quadrant shows the front three quarter view from a slightly low realistic perspective, front pointing LEFT towards viewer with ample side body visible, and RIGHT quadrant shows the identical vehicle in a precise side profile, nose to left. All four same large width, approximately 44% of canvas each. Every vehicle entirely visible, sharp and photorealistic, correct body proportions and alloy wheels. Tiny blank dark plates. Studio automotive advertising quality, softbox reflections, dark smoked windows, subtle dark contact shadow beneath tires fading into transparency. Generous transparent separation between cells, outside margins. Floating on genuine transparent canvas with no floor, no background, no grid lines, no labels, no captions, no watermarks.

## audi0_0.png 至 audi1_1.png

Use case: product-mockup. Deliver ONE panoramic 2:1 transparent PNG sprite sheet for Android vehicle configurator, 2048 x 1024, an immaculate regular 2-column, 2-row grid. EXACTLY FOUR individual full car cutouts total, each centered in its own equal quadrant. Top row: a light metallic silver 2024 Audi A6L C8 executive sedan with chrome grille shown twice. Bottom row: a pale silver 2024 Audi e-tron GT low slung sporty electric coupe with black rims shown twice. In BOTH rows the LEFT quadrant shows the front three quarter view from a slightly low realistic perspective, front pointing LEFT towards viewer with ample side body visible, and RIGHT quadrant shows the identical vehicle in a precise side profile, nose to left. All four same large width, approximately 44% of canvas each. Every vehicle entirely visible, sharp and photorealistic, correct body proportions and alloy wheels. Tiny blank dark plates. Studio automotive advertising quality, softbox reflections, dark smoked windows, subtle dark contact shadow beneath tires fading into transparency. Generous transparent separation between cells, outside margins. Floating on genuine transparent canvas with no floor, no background, no grid lines, no labels, no captions, no watermarks.

## 1.2 新增车型

- `maybach` 对应黑色梅赛德斯-迈巴赫 S 480，带竖向镀铬格栅及银色轮毂。
- `su7` 对应银色 Xiaomi SU7，带黑色全景车顶。

两款车均为 AI 生成的透明背景图片，后缀 `_0` 表示左前侧视图，`_1` 表示左侧视图。

## 1.4 新增车型

本版新增 6 组 AI 生成的双视角车辆图，前侧图以 `_0.png` 结尾，侧面图以 `_1.png` 结尾。渲染图的铭牌、轮毂和车身细节可能与实车有差异。

| 文件前缀 | 车型 |
| --- | --- |
| arrizoPro | 2027 款奇瑞艾瑞泽8 PRO |
| arrizo | 奇瑞艾瑞泽8 |
| s680 | 梅赛德斯-迈巴赫 S 680 |
| e300l | 梅赛德斯-奔驰 E 300 L |
| horch | 奥迪 A8L 霍希创始人版 |
| rs7 | 奥迪 RS 7 |

奇瑞的地图为本地矢量图 `app/src/main/res/drawable/chery_street.xml`。远山、渐变背景及控车图标由 Compose 绘制。

艾瑞泽8 PRO 的年款及六边形格栅以提供的 2027 款车型图为依据。霍希参考了[奥迪中国 A8L Horch 创始人版](https://www.audichina.cn/zh/models/a/a8/a8l_horch.html)及实车照片，重点调整了竖向镀铬格栅、银色后视镜和抛光轮毂。未确认年款的车型不显示年份。

## 1.5 E 300 L

根据提供的两张参考图重新生成前侧和正侧素材。使用黑色长轴距车身、引擎盖立标、横向镀铬格栅、银色双辐轮毂和无字黑色前牌。图片用于界面展示，细节可能与实车有差异。

## 1.6 新增展厅

- `evo` 为橙黑配色的 Apollo Project EVO，带交叉灯带与尾部翼片。
- `f35` 为灰色 F-35A，带金色座舱盖。机型名称参考 [F-35 Lightning II](https://www.f35.com/en-us/products/f-35.html)。

两组素材均为 AI 生成的透明背景双视角图，前侧和侧面分别对应文件后缀 _0 和 _1。表盘数据为本地示例值，图片和数据均不作为真实规格依据。
