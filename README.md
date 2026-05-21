# 社区团购项目

这是一个学校作业用的社区团购系统，包含 Spring Boot 后端、Thymeleaf + LayUI 后台管理页面，以及 Vue3 前台购买页面。

## 技术栈

- 后端：Spring Boot 4、MyBatis Plus、MySQL
- 后台管理：Spring Boot、Thymeleaf、LayUI、jQuery
- 前台购买：Vue3、Vite、Axios、Vue Router、Pinia

## 目录结构

```text
community-group-buy
├─ backend      Spring Boot 后端和后台管理页面
├─ frontend     Vue3 前台购买页面
└─ database     数据库脚本
```

## 环境要求

- JDK 21
- MySQL 8
- Maven：`D:\javatool\apache-maven-3.9.9\bin\mvn.cmd`
- Node.js / npm：使用 `npm.cmd`

## 数据库配置

```text
数据库名：community_group_buy
用户名：root
密码：123456
端口：3306
```

导入数据库：

```sql
CREATE DATABASE IF NOT EXISTS community_group_buy DEFAULT CHARSET utf8mb4;
USE community_group_buy;
source D:/java_project/community_group_buy_work/community-group-buy/database/database.sql;
```

默认账号：

```text
后台管理员：admin / 123456
前台用户：user01 / 123456
```

## 后端启动

```bat
cd /d D:\java_project\community_group_buy_work\community-group-buy\backend
D:\javatool\apache-maven-3.9.9\bin\mvn.cmd spring-boot:run
```

访问地址：

```text
后台登录：http://localhost:8099/admin/login
健康检查：http://localhost:8099/api/health
静态图片：http://localhost:8099/images/apple.jpg
```

## 前端启动

首次启动先安装依赖：

```bat
cd /d D:\java_project\community_group_buy_work\community-group-buy\frontend
npm.cmd install
```

启动前台：

```bat
npm.cmd run dev
```

前台访问地址：

```text
http://localhost:5173
```

Vite 已配置代理：

```text
/api    -> http://localhost:8099
/images -> http://localhost:8099
```

## 测试与构建

后端测试：

```bat
cd /d D:\java_project\community_group_buy_work\community-group-buy\backend
D:\javatool\apache-maven-3.9.9\bin\mvn.cmd test
```

前端构建：

```bat
cd /d D:\java_project\community_group_buy_work\community-group-buy\frontend
npm.cmd run build
```

## 已实现功能

### 后台管理

- 管理员登录、退出、当前用户接口
- 用户管理：查询、分页、新增、编辑、删除、批量删除
- 商品类型管理：查询、分页、新增、编辑、删除、批量删除
- 商品管理：查询、分页、新增、编辑、删除、批量删除
- 团购管理：查询、分页、新增、编辑、删除、批量删除
- 订单管理：查询、分页、修改状态和收货信息、删除
- 订单明细：后台订单列表点击“明细”查看 order_item
- 社区资讯管理：查询、分页、新增、编辑、删除、批量删除

### 前台购买

- 团购商品列表
- 商品分类筛选和商品名称搜索
- 商品详情
- 前台用户注册、登录、退出、当前用户状态
- 购买数量选择
- 确认订单
- 登录用户真实提交订单，写入 `orders` 和 `order_item`
- 我的订单从后端读取真实订单和订单明细
- 我的订单支持按状态筛选、状态颜色标识、已支付订单取消
- 取消订单会把订单状态改为“已取消”，并把订单明细中的商品库存加回去
- 商品和资讯图片静态资源

## 主要接口

```text
POST /admin/login
GET  /admin/logout
GET  /admin/current-user

GET    /user/list
POST   /user/add
GET    /user/get/{id}
POST   /user/update
GET    /user/delete/{id}
DELETE /user/batchDelete/{ids}

GET    /goodsType/list
POST   /goodsType/add
GET    /goodsType/get/{id}
POST   /goodsType/update
GET    /goodsType/delete/{id}
DELETE /goodsType/batchDelete/{ids}

GET    /goods/list
POST   /goods/add
GET    /goods/get/{id}
POST   /goods/update
GET    /goods/delete/{id}
DELETE /goods/batchDelete/{ids}

GET    /groupBuy/list
POST   /groupBuy/add
GET    /groupBuy/get/{id}
POST   /groupBuy/update
GET    /groupBuy/delete/{id}
DELETE /groupBuy/batchDelete/{ids}

GET  /orders/list
GET  /orders/get/{id}
GET  /orders/items/{orderId}
POST /orders/update
GET  /orders/delete/{id}

GET    /communityInfo/list
POST   /communityInfo/add
GET    /communityInfo/get/{id}
POST   /communityInfo/update
GET    /communityInfo/delete/{id}
DELETE /communityInfo/batchDelete/{ids}

POST /front/user/register
POST /front/user/login
GET  /front/user/logout
GET  /front/user/current

POST /front/orders/submit
GET  /front/orders/list
POST /front/orders/cancel/{id}
```

## 前台提交订单参数

`POST /front/orders/submit`

```json
{
  "groupBuyId": "1",
  "quantity": "1",
  "receiverName": "张三",
  "receiverPhone": "13800000000",
  "address": "社区自提点"
}
```

提交成功后会写入 `orders` 和 `order_item` 表。用户登录时订单绑定当前登录用户；未登录时保留默认 `userId=2` 的兼容逻辑。

## 最终验收流程

1. 导入 `database/database.sql`
2. 启动后端：`mvn.cmd spring-boot:run`
3. 启动前端：`npm.cmd run dev`
4. 后台登录 `admin / 123456`
5. 前台登录 `user01 / 123456`
6. 首页选择商品并提交订单
7. 前台“我的订单”能看到真实订单和明细
8. 前台“我的订单”可按状态筛选，已支付订单点击“取消订单”后变为“已取消”
9. 后台“订单管理”能看到新订单和取消后的状态，点击“明细”能看到商品明细
10. 取消订单后回到商品列表，可以看到对应商品库存已恢复
