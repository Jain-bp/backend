# BlackPink 24H健身房管理系统 - 后端

## 🎯 项目概述

BlackPink 24H健身房管理系统是一个现代化的健身房管理平台，采用前后端分离架构，为24小时营业的健身房提供完整的会员管理、充值管理、数据统计等功能。

## 🛠 技术栈

### 后端技术
- **Spring Boot 3.2.0** - 主框架
- **Spring Security** - 安全认证
- **MyBatis Plus 3.5.5** - ORM框架
- **MySQL 8.0+** - 数据库
- **Redis** - 缓存
- **JWT** - 令牌认证
- **Maven** - 项目管理

### 前端技术
- **Vue.js 3** - 前端框架
- **Element Plus** - UI组件库
- **ECharts** - 数据可视化
- **Axios** - HTTP客户端

## 📁 项目结构

```
backend/
├── src/main/java/com/blackpink/gym/
│   ├── GymManagementApplication.java    # 启动类
│   ├── common/                          # 公共类
│   │   ├── Result.java                  # 统一响应结果
│   │   └── PageQuery.java               # 分页查询参数
│   ├── config/                          # 配置类
│   │   └── SecurityConfig.java          # 安全配置
│   ├── controller/                      # 控制器层
│   │   ├── AuthController.java          # 认证控制器
│   │   ├── AdminController.java         # 管理员控制器
│   │   └── TestController.java          # 测试控制器
│   ├── entity/                          # 实体类
│   │   ├── Admin.java                   # 管理员实体
│   │   ├── Member.java                  # 会员实体
│   │   └── RechargeRecord.java          # 充值记录实体
│   ├── mapper/                          # 数据访问层
│   │   ├── AdminMapper.java             # 管理员Mapper
│   │   ├── MemberMapper.java            # 会员Mapper
│   │   └── RechargeRecordMapper.java    # 充值记录Mapper
│   ├── service/                         # 服务层接口
│   │   ├── AdminService.java            # 管理员服务
│   │   └── MemberService.java           # 会员服务
│   ├── service/impl/                    # 服务层实现
│   │   └── AdminServiceImpl.java        # 管理员服务实现
│   └── utils/                           # 工具类
│       └── JwtUtils.java                # JWT工具类
├── src/main/resources/
│   ├── application.yml                  # 应用配置
│   └── sql/init.sql                     # 数据库初始化脚本
└── pom.xml                              # Maven配置
```

## 🚀 快速开始

### 1. 环境要求
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

### 2. 数据库配置

#### 创建数据库
```sql
CREATE DATABASE blackpink_gym DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 执行初始化脚本
```bash
mysql -u root -p blackpink_gym < src/main/resources/sql/init.sql
```

### 3. 配置文件

修改 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blackpink_gym?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=GMT%2B8
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
```

### 4. 启动应用

```bash
# 编译项目
mvn clean compile

# 启动应用
mvn spring-boot:run
```

应用将在 `http://localhost:8080` 启动。

## 📊 数据库设计

### 管理员表 (sys_admin)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键ID |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(255) | 密码（加密） |
| real_name | VARCHAR(50) | 真实姓名 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| role | VARCHAR(20) | 角色：SUPER_ADMIN,ADMIN,STAFF |
| status | INT | 状态：0-禁用，1-启用 |

### 会员表 (gym_member)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键ID |
| member_no | VARCHAR(20) | 会员编号 |
| name | VARCHAR(50) | 姓名 |
| phone | VARCHAR(20) | 手机号 |
| membership_type | VARCHAR(20) | 会员类型：MINUTE,WEEK,MONTH,YEAR |
| remaining_time | INT | 剩余时间（分钟） |
| status | INT | 状态：0-禁用，1-正常，2-过期 |

### 充值记录表 (gym_recharge_record)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键ID |
| member_id | BIGINT | 会员ID |
| recharge_type | VARCHAR(20) | 充值类型 |
| recharge_amount | DECIMAL(10,2) | 充值金额 |
| payment_method | VARCHAR(20) | 支付方式：CASH,ALIPAY,WECHAT,CARD |
| payment_status | INT | 支付状态：0-待支付，1-已支付，2-已退款 |

## 🔌 API接口

### 认证接口

#### 用户登录
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

#### 获取用户信息
```http
GET /api/auth/user-info
Authorization: Bearer {token}
```

### 测试接口

#### 健康检查
```http
GET /api/test/health
```

#### 系统信息
```http
GET /api/test/info
```

### 管理员接口

#### 分页查询管理员
```http
GET /api/admin/page?current=1&size=10&username=admin
```

#### 创建管理员
```http
POST /api/admin
Content-Type: application/json

{
  "username": "newadmin",
  "password": "password123",
  "realName": "新管理员",
  "email": "newadmin@blackpink.gym",
  "role": "ADMIN"
}
```

## 🎨 会员类型说明

### 充值类型
1. **按分钟计费 (MINUTE)** - 灵活计费，适合偶尔健身的用户
2. **周卡 (WEEK)** - 7天有效期
3. **月卡 (MONTH)** - 30天有效期  
4. **年卡 (YEAR)** - 365天有效期

### 价格体系
- 按分钟：0.5元/分钟
- 周卡：99元/周
- 月卡：299元/月
- 年卡：2999元/年

## 🔐 安全特性

- **JWT令牌认证** - 无状态认证机制
- **密码加密** - BCrypt加密存储
- **角色权限控制** - 基于角色的访问控制
- **CORS支持** - 跨域资源共享
- **SQL注入防护** - MyBatis Plus参数化查询

## 📈 系统特色

### BlackPink主题
- 🎀 粉色主题设计
- 💗 BlackPink风格UI
- ✨ 现代化界面体验

### 24小时运营支持
- 🕐 全天候会员管理
- 📱 移动端友好
- 🔄 实时数据同步

### 智能统计
- 📊 收入统计分析
- 👥 会员增长趋势
- 💰 充值类型分布

## 🚀 部署说明

### 开发环境
```bash
# 启动MySQL和Redis
docker-compose up -d

# 启动后端
mvn spring-boot:run

# 启动前端（另开终端）
cd frontend
npm run dev
```

### 生产环境
```bash
# 打包应用
mvn clean package

# 运行JAR包
java -jar target/gym-management-1.0.0.jar
```

## 🤝 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📝 更新日志

### v1.0.0 (2025-06-06)
- ✨ 初始版本发布
- 🎯 完整的会员管理功能
- 💰 多种充值类型支持
- 📊 数据统计分析
- 🔐 JWT认证系统
- 🎨 BlackPink主题设计

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 💖 致谢

感谢 BlackPink 为我们带来的音乐灵感！💗

---

**BlackPink 24H Gym Management System** - 让健身管理更简单，更美好！ 🏋️‍♀️✨ 