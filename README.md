# 社团管理系统 (Club Management System)

一个基于 Spring Boot + Vue.js 的现代化社团管理平台，提供完整的社团活动管理、成员管理、财务管理等功能。

## 🌟 项目特色

- **现代化界面**: 采用 Vue.js 3 + Element Plus 设计，界面美观大方
- **完整功能**: 涵盖社团管理的各个方面
- **前后端分离**: RESTful API 设计，便于维护和扩展
- **响应式设计**: 支持多端访问，适配各种屏幕尺寸

## 🛠️ 技术栈

### 后端技术
- **框架**: Spring Boot 2.3.4
- **数据库**: MySQL 8.0
- **ORM**: MyBatis Plus 3.4.2
- **连接池**: Druid 1.2.1
- **缓存**: EhCache 3.8.1
- **文档导出**: Apache POI (Excel) + iText (PDF)
- **实时通信**: WebSocket

### 前端技术
- **框架**: Vue.js 3.4.0
- **UI组件**: Element Plus 2.4.4
- **路由**: Vue Router 4.2.5
- **状态管理**: Pinia 2.1.7
- **HTTP客户端**: Axios 1.6.2
- **图表**: ECharts 5.4.3
- **构建工具**: Vite 5.0.10
- **样式预处理**: Sass 1.69.5

## 📋 系统功能

### 用户管理
- 多角色权限控制（超级管理员、社团管理员、普通用户）
- 用户注册、登录、权限管理
- 个人信息管理

### 社团管理
- 社团创建、审核、管理
- 社团信息维护
- 社团分类管理

### 成员管理
- 成员加入申请审核
- 成员信息管理
- 成员权限分配

### 活动管理
- 活动发布、报名、管理
- 活动进度跟踪
- 活动总结报告

### 财务管理
- 社团经费管理
- 收支明细记录
- 财务报表生成

### 数据统计
- 社团活跃度统计
- 成员参与度分析
- 可视化图表展示

## 🚀 快速开始

### 环境要求
- **Java**: JDK 17+
- **Node.js**: 16.0+
- **MySQL**: 5.7+ 或 8.0+
- **Maven**: 3.6+ (可选，项目包含 Maven Wrapper)

### 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE association_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 导入数据：
```bash
mysql -u root -p association_manager < association_manager.sql
```

3. 修改数据库配置（如需要）：
编辑 `AssociationManager/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    username: root
    password: root
    url: jdbc:mysql://localhost:3306/association_manager?zeroDateTimeBehavior=convertToNull&serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true
```

### 后端启动

```bash
# 进入后端目录
cd AssociationManager

# 使用 Maven Wrapper 构建项目
./mvnw.cmd clean package -DskipTests  # Windows
./mvnw clean package -DskipTests     # Linux/Mac

# 启动应用
java -jar target/api.jar
```

后端服务将在 **http://localhost:9211/association** 启动

### 前端启动

```bash
# 进入前端目录
cd web

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端应用将在 **http://localhost:8080** 启动

## 📦 项目结构

```
社团管理系统毕设1/
├── AssociationManager/          # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/rabbiter/association/
│   │   │   │   ├── controller/     # 控制器层
│   │   │   │   ├── service/        # 业务逻辑层
│   │   │   │   ├── mapper/         # 数据访问层
│   │   │   │   ├── entity/         # 实体类
│   │   │   │   └── config/         # 配置类
│   │   │   └── resources/
│   │   │       ├── application.yml # 应用配置
│   │   │       └── log4j2.xml      # 日志配置
│   │   └── test/                   # 测试代码
│   ├── pom.xml                     # Maven 配置
│   └── mvnw.cmd                    # Maven Wrapper
├── web/                           # 前端项目
│   ├── src/
│   │   ├── views/                 # 页面组件
│   │   ├── components/             # 公共组件
│   │   ├── api/                    # API 接口
│   │   ├── router/                 # 路由配置
│   │   ├── stores/                 # 状态管理
│   │   ├── styles/                 # 全局样式
│   │   └── assets/                 # 静态资源
│   ├── public/                     # 公共资源
│   ├── package.json                # 依赖配置
│   └── vite.config.js              # Vite 配置
├── dist/                          # 构建输出
├── association_manager.sql         # 数据库脚本
└── README.md                      # 项目说明
```

## 🔐 默认账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| superadmin | 123456 | 超级管理员 | 拥有系统所有权限 |
| admin1 | 123456 | 社团管理员 | 管理指定社团 |

## 📱 接口文档

后端采用 RESTful API 设计，主要接口包括：

- **用户认证**: `/association/auth/*`
- **用户管理**: `/association/user/*`
- **社团管理**: `/association/club/*`
- **成员管理**: `/association/member/*`
- **活动管理**: `/association/activity/*`
- **财务管理**: `/association/finance/*`

## 🎨 界面预览

### 登录页面
- 现代化设计风格
- 自定义背景图片
- 响应式布局

### 主要功能页面
- 仪表板：数据统计概览
- 社团管理：社团信息维护
- 成员管理：成员信息管理
- 活动管理：活动发布与管理
- 财务管理：经费收支管理

## 🔧 开发指南

### 后端开发
- 遵循 RESTful API 设计规范
- 使用 MyBatis Plus 简化数据库操作
- 统一异常处理和响应格式
- 添加适当的日志记录

### 前端开发
- 使用 Vue 3 Composition API
- 遵循 Element Plus 设计规范
- 组件化开发，提高代码复用性
- 使用 Pinia 进行状态管理

### 代码规范
- 后端遵循阿里巴巴 Java 开发手册
- 前端使用 ESLint + Prettier 格式化代码
- 提交前进行代码检查

## 🐛 常见问题

### 1. 数据库连接失败
- 检查 MySQL 服务是否启动
- 确认数据库用户名密码正确
- 检查数据库是否已创建

### 2. 前端无法访问后端接口
- 确认后端服务已启动
- 检查 Vite 代理配置
- 查看浏览器控制台错误信息

### 3. 图片资源无法加载
- 确认图片路径正确
- 检查 public 目录结构
- 清除浏览器缓存

## 📈 性能优化

- 后端使用数据库连接池
- 前端使用 Vite 快速构建
- 图片资源压缩优化
- API 接口缓存策略

## 🤝 贡献指南

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 👥 作者

- **开发者**: [Your Name]
- **邮箱**: [your.email@example.com]
- **项目链接**: [https://github.com/yourusername/club-management-system]

## 🙏 致谢

感谢以下开源项目的支持：
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [MyBatis Plus](https://baomidou.com/)

---

⭐ 如果这个项目对你有帮助，请给它一个星标！
