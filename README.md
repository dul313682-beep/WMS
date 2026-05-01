# 仓库管理系统（WMS）

本项目是一个适合课程设计展示的前后端分离仓库管理系统，后端采用 `Spring Boot + JdbcTemplate + MySQL`，前端采用 `Vue3 + Element Plus + ECharts`，界面风格统一为绿色后台管理风格。

## 1. 项目整体结构（前端 + 后端）

```text
mimo-project
├─ backend                         # Spring Boot 后端
│  ├─ pom.xml
│  └─ src/main
│     ├─ java/com/example/wms
│     │  ├─ common                # 统一返回结果、分页结果
│     │  ├─ config                # 跨域、登录拦截器
│     │  ├─ controller            # 接口层
│     │  ├─ dao                   # 数据访问层（JdbcTemplate）
│     │  ├─ dto                   # 请求参数对象
│     │  ├─ entity                # 实体类
│     │  ├─ exception             # 全局异常处理
│     │  ├─ service               # 业务层
│     │  ├─ util                  # 工具类
│     │  └─ vo                    # 返回视图对象
│     └─ resources
│        └─ application.yml
├─ frontend                        # Vue3 前端
│  ├─ package.json
│  └─ src
│     ├─ layout                   # 整体布局 / 侧边栏 / 顶部导航
│     ├─ router                   # 路由
│     ├─ styles                   # 全局样式和 Element Plus 主题配置
│     ├─ utils/request.js         # Axios 封装
│     └─ views                    # 页面模块
├─ sql
│  └─ wms.sql                     # 完整建表和初始化数据
└─ README.md
```

## 2. 数据库 SQL

完整 SQL 建表语句在 [sql/wms.sql](E:\测试\mimo-project\sql\wms.sql)。

包含以下核心表：

- `user`：用户表
- `goods`：商品表
- `warehouse`：仓库表
- `inbound_order`：入库单
- `inbound_detail`：入库明细
- `outbound_order`：出库单
- `outbound_detail`：出库明细

默认测试账号：

- 管理员：`admin / 123456`
- 员工：`staff / 123456`

## 3. 后端代码（按模块说明）

### 3.1 通用基础功能

- 统一返回结果：[Result.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\common\Result.java)
- 分页结果：[PageResult.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\common\PageResult.java)
- 全局异常处理：[GlobalExceptionHandler.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\exception\GlobalExceptionHandler.java)
- 登录拦截器：[AuthInterceptor.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\config\AuthInterceptor.java)

### 3.2 用户模块

- 登录 / 注册：[AuthController.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\controller\AuthController.java)
- 用户 CRUD：[UserController.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\controller\UserController.java)

### 3.3 商品库存模块

- 商品 CRUD：[GoodsController.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\controller\GoodsController.java)
- 库存预警：`GET /api/goods/warning`

### 3.4 入库模块

- 入库接口：[InboundController.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\controller\InboundController.java)
- 核心逻辑：[InboundService.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\service\InboundService.java)

业务流程：

1. 新建入库单
2. 保存入库明细
3. 根据明细循环更新商品库存 `stock = stock + quantity`

### 3.5 出库模块

- 出库接口：[OutboundController.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\controller\OutboundController.java)
- 核心逻辑：[OutboundService.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\service\OutboundService.java)

业务流程：

1. 新建出库单
2. 校验商品库存是否足够
3. 使用 `update goods set stock = stock - ? where id = ? and stock >= ?`
4. 更新失败则提示库存不足，防止负库存

### 3.6 仓库模块

- 仓库 CRUD：[WarehouseController.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\controller\WarehouseController.java)

### 3.7 统计模块

- 仪表盘统计：[StatisticsController.java](E:\测试\mimo-project\backend\src\main\java\com\example\wms\controller\StatisticsController.java)
- 包含：
  - 入库统计
  - 出库统计
  - 库存分类统计
  - 库存预警列表

## 4. 前端代码（按页面逐步说明）

### 4.1 整体布局与主题

- 布局主文件：[Layout.vue](E:\测试\mimo-project\frontend\src\layout\Layout.vue)
- 侧边栏：[AppSidebar.vue](E:\测试\mimo-project\frontend\src\layout\components\AppSidebar.vue)
- 顶部导航：[AppHeader.vue](E:\测试\mimo-project\frontend\src\layout\components\AppHeader.vue)
- 全局样式：[global.css](E:\测试\mimo-project\frontend\src\styles\global.css)
- Element Plus 主题配置：[element-theme.css](E:\测试\mimo-project\frontend\src\styles\element-theme.css)

配色规范：

- 主色：`#2E7D32`
- 辅助色：`#4CAF50`
- 背景色：`#F5F7FA`
- 卡片背景：`#FFFFFF`
- 危险色：`#E53935`

### 4.2 页面模块

- 登录页：[Login.vue](E:\测试\mimo-project\frontend\src\views\Login.vue)
- 首页仪表盘：[Dashboard.vue](E:\测试\mimo-project\frontend\src\views\Dashboard.vue)
- 用户管理：[User.vue](E:\测试\mimo-project\frontend\src\views\User.vue)
- 商品库存：[Goods.vue](E:\测试\mimo-project\frontend\src\views\Goods.vue)
- 入库管理：[Inbound.vue](E:\测试\mimo-project\frontend\src\views\Inbound.vue)
- 出库管理：[Outbound.vue](E:\测试\mimo-project\frontend\src\views\Outbound.vue)
- 仓库管理：[Warehouse.vue](E:\测试\mimo-project\frontend\src\views\Warehouse.vue)
- 数据统计：[Statistics.vue](E:\测试\mimo-project\frontend\src\views\Statistics.vue)

### 4.3 Axios 封装

请求封装在 [request.js](E:\测试\mimo-project\frontend\src\utils\request.js)。

功能包括：

- 自动携带 token
- 全局 loading
- 统一错误提示
- 登录失效自动跳转登录页

## 5. 前后端接口对接示例

### 5.1 接口规范

统一返回 JSON 结构：

```json
{
  "code": 200,
  "msg": "success",
  "data": {}
}
```

分页返回示例：

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 4,
    "list": []
  }
}
```

### 5.2 主要接口列表

| 模块 | URL | 方法 | 说明 |
| --- | --- | --- | --- |
| 登录 | `/api/auth/login` | `POST` | 用户登录 |
| 注册 | `/api/auth/register` | `POST` | 用户注册 |
| 用户管理 | `/api/users?page=1&size=10&keyword=admin` | `GET` | 用户分页 + 模糊查询 |
| 用户新增 | `/api/users` | `POST` | 新增用户 |
| 用户修改 | `/api/users/{id}` | `PUT` | 修改用户 |
| 用户删除 | `/api/users/{id}` | `DELETE` | 删除用户 |
| 商品管理 | `/api/goods?page=1&size=10&keyword=手套` | `GET` | 商品分页 + 模糊查询 |
| 预警商品 | `/api/goods/warning` | `GET` | 查询库存小于 10 的商品 |
| 仓库管理 | `/api/warehouses?page=1&size=10&keyword=一号` | `GET` | 仓库分页 |
| 入库列表 | `/api/inbounds?page=1&size=10` | `GET` | 入库单分页 |
| 新建入库 | `/api/inbounds` | `POST` | 创建入库单并更新库存 |
| 出库列表 | `/api/outbounds?page=1&size=10` | `GET` | 出库单分页 |
| 新建出库 | `/api/outbounds` | `POST` | 创建出库单并扣减库存 |
| 首页统计 | `/api/statistics/dashboard` | `GET` | 仪表盘统计数据 |
| 统计图表 | `/api/statistics` | `GET` | 折线图 + 饼图数据 |

### 5.3 示例：商品分页接口

请求：

```http
GET /api/goods?page=1&size=10
```

返回：

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "total": 4,
    "list": [
      {
        "id": 1,
        "name": "工业扳手",
        "category": "五金工具",
        "price": 38.00,
        "stock": 26,
        "unit": "把",
        "warehouseId": 1,
        "warehouseName": "一号仓库"
      }
    ]
  }
}
```

### 5.4 Axios 调用示例（前端）

```js
import request from '@/utils/request'

export function getGoodsList(params) {
  return request.get('/goods', { params })
}

export function createInbound(data) {
  return request.post('/inbounds', data)
}
```

### 5.5 登录请求示例

```json
POST /api/auth/login
{
  "username": "admin",
  "password": "123456"
}
```

返回：

```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "token": "xxxxxxxxxxxx",
    "userInfo": {
      "id": 1,
      "username": "admin",
      "realName": "系统管理员",
      "role": "admin"
    }
  }
}
```

## 6. 项目运行步骤（新手可运行）

### 6.1 准备环境

- JDK 21
- MySQL 8.x
- Node.js 20+（当前项目已按 Node 24 兼容）
- Maven 3.9+（如果本机没有 Maven，需要先安装并配置环境变量）

### 6.2 初始化数据库

1. 打开 MySQL 客户端或 Navicat。
2. 执行 [sql/wms.sql](E:\测试\mimo-project\sql\wms.sql)。
3. 创建数据库 `wms_db` 和表结构。
4. 如需修改数据库账号密码，请同步修改 [application.yml](E:\测试\mimo-project\backend\src\main\resources\application.yml)。

### 6.3 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端启动地址：

- `http://localhost:8080`

### 6.4 启动前端

```bash
cd frontend
npm install
npm run dev
```

如果 PowerShell 阻止执行 `npm`，可以改用：

```bash
npm.cmd install
npm.cmd run dev
```

前端启动地址：

- `http://localhost:5173`

### 6.5 演示建议

推荐演示顺序：

1. 登录系统
2. 查看首页 Dashboard 数据卡片和图表
3. 进入用户管理，演示搜索、分页、新增、编辑、删除
4. 进入商品库存，演示库存预警红色标记
5. 新建入库单，展示库存增加
6. 新建出库单，展示库存不足校验
7. 查看统计页面折线图和饼图

## 7. 课程设计加分项已实现

- 分页查询
- 模糊查询
- 表单校验
- loading 效果
- 操作消息提示
- 统一后台风格 UI
- 注释和分层结构清晰，适合答辩讲解
