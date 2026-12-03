<p align="center">
  <img src="./docs/images/cover.jpg" alt="幕间 CinemaSeat 头图，银幕前的红色影院座椅">
</p>

<h1 align="center">幕间 · CinemaSeat</h1>

<p align="center">面向观众、影院与平台管理员的电影票务系统</p>

<p align="center">
  <img src="./docs/images/tech-stack.svg" alt="Java 17、Spring Boot 3、Vue 3、MySQL、MIT License">
</p>

<p align="center">
  <a href="#核心功能">核心功能</a> ·
  <a href="#界面预览">界面预览</a> ·
  <a href="#本地运行">本地运行</a> ·
  <a href="#代码结构">代码结构</a>
</p>

## 核心功能

观众从浏览影片、挑选场次和座位到完成下单。影院负责安排放映与办理取票，平台管理员负责影院入驻审核和票房统计。

| 角色 | 功能 |
| --- | --- |
| 观众 | 筛选影片和场次、选座下单、查询订单与退票、收藏、评分与评论影片 |
| 影院管理员 | 提交影院资质、维护影厅、设置放映时间与票价、办理取票 |
| 平台管理员 | 审核影院资质、维护影片与公告、管理用户和票务记录、查看票房与影片分类统计 |

## 界面预览

### 观众选座

座位图标出可选、已售和已选座位，票价随选择更新。

<p align="center">
  <img src="./docs/images/seat-selection.jpg" alt="选座页面，左侧是座位图，右侧是影片、场次和票价" width="680">
</p>

### 票房看板

后台汇总影片、影院和票房，按日期和影片类型展示统计。

![管理员票房看板，包含票房趋势、影片分类与分类票房图表](./docs/images/box-office-dashboard.jpg)

## 本地运行

准备 JDK 17、Maven、Node.js（含 npm）和 MySQL。以下命令从仓库根目录开始执行。

### 1. 初始化数据库

准备项目的 MySQL 初始化脚本，将表结构和所需数据导入 `xm_film_ticket`，并在 [application.yml](./springboot/src/main/resources/application.yml) 中配置数据源。仓库随附的 SQL 用于测试。

### 2. 启动后端

```sh
mvn -f springboot/pom.xml package -DskipTests
java -jar springboot/target/springboot-0.0.1-SNAPSHOT.jar
```

后端默认监听 `9090`。从仓库根目录启动时，服务会从 [`files/`](./files/) 读取影片图片等业务素材。

### 3. 启动前端

在另一个终端中启动前端。

```sh
cd vue
npm ci
npm run dev
```

前端默认使用 `5173` 端口，API 地址由 [`vue/.env.development`](./vue/.env.development) 中的 `VITE_BASE_URL` 配置。

- [观众首页](http://localhost:5173/front/home)
- [后台登录](http://localhost:5173/login)

## 代码结构

| 目录 | 内容 |
| --- | --- |
| [`springboot/`](./springboot/) | Spring Boot API、业务逻辑与 MyBatis 映射 |
| [`springboot/src/test/`](./springboot/src/test/) | 后端测试与测试数据 |
| [`vue/`](./vue/) | Vue 3 与 Vite，使用 Element Plus 构建界面、ECharts 绘制统计图表 |
| [`files/`](./files/) | 影片及影院素材 |

## 许可证

本项目采用 [MIT License](./LICENSE)。
