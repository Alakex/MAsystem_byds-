# 连锁药店运营管理系统

基于 **SpringBoot + MyBatis-Plus + MySQL + Vue3(Element Plus)** 的前后端分离连锁药店运营管理系统，用于连锁药店多门店的商品、库存、采购、销售、会员与数据统计的一体化管理。

## 一、技术栈

| 层次 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 3.5.16 |
| ORM | MyBatis-Plus 3.5.9（Spring Boot 3 专用 starter） |
| 数据库 | MySQL 5.7 / 8.0 |
| 认证鉴权 | JWT（Hutool）+ 拦截器 + 角色注解 |
| 前端框架 | Vue 3 + Vite 5 |
| UI 组件 | Element Plus |
| 状态管理 | Pinia |
| 图表 | ECharts 5 |
| 构建工具 | Maven 3.6+ / npm |

## 二、功能模块

1. **系统管理**：用户管理、角色管理（RBAC 权限）、门店管理、菜单管理、系统参数、操作日志、数据备份与恢复
2. **药品管理**：药品分类、药品档案、供应商管理
3. **库存管理**：库存查询（效期预警、库存预警）、采购管理（审核/入库）、采购计划、药品出库、库存盘点、入库记录
4. **配送管理**：库存调拨、配送计划制定、配送出库、配送收货确认、配送在途跟踪
5. **财务管理**：收付款管理（采购付款/销售收款）、销售对账、财务报表与统计、费用报销
6. **销售管理**：销售收银（POS）、销售记录、销售退货、会员管理（积分/健康档案）、会员优惠活动
7. **数据看板**：今日/本月销售额、销售趋势、分类占比、门店对比、热销排行等

## 三、目录结构

```
chain-pharmacy/
├── backend/                 # 后端 SpringBoot 工程
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/pharmacy/
│       │   ├── PharmacyApplication.java
│       │   ├── common/       # 通用(统一返回/异常/JWT/拦截器/配置)
│       │   ├── entity/       # 实体(31张表)
│       │   ├── mapper/       # Mapper + 联表分页 + 统计SQL
│       │   ├── service/      # 业务层
│       │   ├── controller/   # 接口层
│       │   ├── dto/          # 入参对象
│       │   └── vo/           # 出参对象
│       └── resources/application.yml
├── frontend/                # 前端 Vue3 工程
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/             # 接口封装
│       ├── layout/          # 主布局(侧边栏/头部)
│       ├── router/          # 路由
│       ├── store/           # Pinia
│       ├── utils/           # axios封装
│       └── views/           # 各功能页面
├── sql/init.sql             # 建库建表 + 示例数据
└── docs/                    # 设计文档/论文
```

## 四、环境要求

| 软件 | 版本要求 | 说明 |
| --- | --- | --- |
| JDK | **17 / 21 / 25** | Spring Boot 3.5 要求 Java 17 及以上，官方支持至 Java 25（本项目已在 JDK 25 上验证通过） |
| Maven | 3.6+ | 或用 IntelliJ IDEA 内置 Maven |
| MySQL | 5.7 / 8.0 | 字符集 utf8mb4 |
| Node.js | 16+ | 建议 18/20 |
| npm | 8+ | |

> 💡 **国内网络提示**：仓库提供了阿里云 Maven 镜像配置 `maven/settings.xml`。命令行构建时用 `mvn -s ../maven/settings.xml clean package -DskipTests`；IDEA 中可在「设置 → 构建工具 → Maven → 用户设置文件」里选择它，可大幅加速依赖下载。

## 五、数据库初始化

1. 启动 MySQL，执行 `sql/init.sql`：

```bash
mysql -uroot -p < sql/init.sql
```

或在 Navicat / DataGrip 中直接运行该脚本。脚本会创建数据库 `pharmacy_db`、16 张表及示例数据。

2. 修改后端数据库连接（如密码不是 `root`，改 `backend/src/main/resources/application.yml`）：

```yaml
spring:
  datasource:
    username: root
    password: root   # 改成你的密码
```

## 六、启动后端

方式一（IDEA，推荐）：用 IntelliJ IDEA 打开 `backend` 目录，等待 Maven 依赖下载完成后，运行 `PharmacyApplication.java`。

方式二（命令行）：

```bash
cd backend
mvn -s ../maven/settings.xml clean package -DskipTests
java -jar target/chain-pharmacy-backend-1.0.0.jar
```

启动成功后访问：`http://localhost:8080`（端口 8080）。

## 七、启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器自动打开 `http://localhost:3000`。前端通过 Vite 代理把 `/api` 转发到 `http://localhost:8080`，因此无需额外跨域配置。

生产打包：`npm run build`，产物在 `frontend/dist`，可用 Nginx 部署（`/api` 反代到后端）。

## 八、默认账号

| 账号 | 密码 | 角色 | 说明 |
| --- | --- | --- | --- |
| admin | admin123 | 超级管理员 | 全部功能 |
| manager | 123456 | 店长 | 除系统管理外的全部功能 |
| staff | 123456 | 店员 | 库存查询 + 销售收银/记录 + 会员 |

## 九、接口说明

后端接口统一返回结构：`{ "code": 200, "message": "操作成功", "data": ... }`，分页接口 `data` 为 `{ "total": n, "records": [...] }`。除 `/auth/login` 外均需在请求头携带 `Authorization: <token>`。

## 十、常见问题

- **启动报数据库连接失败**：确认 MySQL 已启动、`init.sql` 已执行、`application.yml` 密码正确。
- **前端报 401 或接口 404**：确认后端已启动在 8080 端口。
- **编译报 `ExceptionInInitializerError` / `TypeTag :: UNKNOWN`**：JDK 版本过低。Spring Boot 3.5 需 JDK 17 及以上，请把 IDEA 的「项目 SDK」和「Maven → 运行程序(Runner) → JRE」都设为 JDK 17+。
- **编译报大量「找不到符号 getXxx()/setXxx()」**：注解处理器未生效。JDK 23 起 javac 不再自动启用 classpath 上的注解处理器，`pom.xml` 已通过 maven-compiler-plugin 的 `annotationProcessorPaths` 显式声明 Lombok，请确认该配置未被改动。
