# 演示数据扩充说明

## 当前数据量

`database/database.sql` 已扩充演示数据：

- 商品分类：4 个
- 商品：16 个
- 启用团购：14 个
- 社区资讯：8 条
- 默认账号：`admin / 123456`、`user01 / 123456`

商品图片继续复用现有静态资源：

- `/images/apple.jpg`
- `/images/greens.jpg`
- `/images/eggs.jpg`
- `/images/rice.jpg`
- `/images/news-1.jpg`
- `/images/news-2.jpg`

## 使用方式

如果可以重建数据库，直接重新导入：

```sql
source D:/java_project/community_group_buy_work/community-group-buy/database/database.sql;
```

如果已经导入过旧版数据库，并且不想清空已有订单，可以只导入增量脚本：

```sql
source D:/java_project/community_group_buy_work/community-group-buy/database/extra-data.sql;
```

`extra-data.sql` 只用于旧库补充演示数据；如果已经重新导入新版 `database.sql`，不需要再执行增量脚本。

## 验收点

1. 前台首页能看到更多团购商品。
2. 商品分类筛选后，各分类都有可展示商品。
3. 社区资讯区域有多条资讯。
4. 后台商品管理、团购管理、社区资讯管理中能看到更多数据。
