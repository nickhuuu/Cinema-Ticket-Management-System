![幕间 CinemaSeat 头图，银幕前的红色影院座椅](./docs/images/cover.jpg)

# 幕间 · CinemaSeat

一个面向观众、影院和平台管理员的电影票务系统。观众可以从浏览影片、挑选场次和座位一路走到下单，影院可以安排放映、管理影厅和处理取票，平台管理员可以审核影院入驻并查看票房数据。

![技术栈：Java 17、Spring Boot 3、Vue 3、MySQL](./docs/images/tech-stack.svg)

## 核心功能

| 角色 | 可以做什么 |
| --- | --- |
| 观众 | 浏览和筛选影片，查看影院与场次，选座下单，查询订单并按规则退票，收藏、评分和评论影片 |
| 影院管理员 | 提交影院资质，维护影厅，设置放映时间与票价，查看购票记录并办理取票 |
| 平台管理员 | 审核影院资质，维护影片和公告，管理用户与票务记录，查看近期票房和影片分类统计 |

## 界面预览

### 观众选座

座位图显示可选、已售和已选状态，右侧汇总场次、座位与票价。

<img src="./docs/images/seat-selection.jpg" alt="选座页面，左侧是座位图，右侧是影片、场次和票价" width="680">

### 票房看板

后台汇总影片数量、入驻影院和票房，并按日期和影片类型展示统计。

![管理员票房看板，包含票房趋势、影片分类与分类票房图表](./docs/images/box-office-dashboard.jpg)

## 本地运行

准备 JDK 17、Maven、Node.js（含 npm）和 MySQL。

1. 在 MySQL 中创建 `xm_film_ticket`，导入该项目的 MySQL 初始化脚本，再修改 [后端配置](./springboot/src/main/resources/application.yml) 中的数据源连接。仓库内的 SQL 位于测试资源目录，本地运行需要另外准备 MySQL 初始化脚本。
2. 在仓库根目录构建并启动后端。后端默认监听 `9090`，并从当前工作目录下的 `files/` 读取影片图片等资源。

   ```sh
   mvn -f springboot/pom.xml package -DskipTests
   java -jar springboot/target/springboot-0.0.1-SNAPSHOT.jar
   ```

3. 在另一个终端启动前端。开发环境的 API 地址在 [`vue/.env.development`](./vue/.env.development) 中配置，默认为 `http://localhost:9090`。

   ```sh
   cd vue
   npm ci
   npm run dev
   ```

Vite 默认使用 `5173` 端口。观众入口为 `/front/home`，后台登录入口为 `/login`。

## 代码结构

| 目录 | 内容 |
| --- | --- |
| [`springboot/`](./springboot/) | Spring Boot API、业务逻辑、MyBatis 映射与后端测试 |
| [`vue/`](./vue/) | Vue 3 与 Vite，使用 Element Plus 构建界面、ECharts 绘制统计图表 |
| [`files/`](./files/) | 影片、影院等业务素材 |
