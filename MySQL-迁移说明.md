# MySQL数据源迁移说明

## 迁移完成状态

✅ **已完成的迁移步骤：**

1. **pom.xml更新**
   - 移除了H2数据库依赖
   - 保留MySQL驱动依赖

2. **application.yml配置**
   - 数据源已配置为MySQL
   - 连接池配置优化
   - SQL初始化模式设置为never（避免重复执行）

3. **数据库脚本准备**
   - `mysql_init.sql`: 完整的MySQL数据库初始化脚本
   - `schema.sql`: 表结构脚本（已针对MySQL优化）

4. **自动化脚本**
   - `init_mysql.sh`: MySQL数据库初始化脚本
   - `start.sh`: 更新的启动脚本（包含数据库检查）

## 使用步骤

### 1. 确保MySQL服务运行

```bash
# macOS (使用Homebrew)
brew services start mysql

# 或者检查MySQL状态
mysql --version
mysqladmin ping -u root -p
```

### 2. 初始化数据库（仅首次运行）

```bash
cd backend
./init_mysql.sh
```

### 3. 启动应用

```bash
./start.sh
```

## 数据库配置信息

- **数据库名**: `blackpink_gym`
- **用户名**: `root`
- **密码**: `Vvj!3344179`
- **端口**: `3306`
- **字符集**: `utf8mb4`

## 测试数据

系统会自动创建以下测试数据：

**管理员账号:**
- 用户名: `admin`
- 密码: `admin123`

**会员数据:**
- BP001: Jennie Kim (月卡会员)
- BP002: Lisa Manoban (月卡会员)  
- BP003: Rosé Park (周卡会员)
- BP004: Jisoo Kim (年卡会员)

## 访问地址

- **应用主页**: http://localhost:8080/api
- **健康检查**: http://localhost:8080/api/test/health
- **系统信息**: http://localhost:8080/api/test/info

## 故障排除

### 1. 连接失败
- 检查MySQL服务是否启动
- 验证用户名密码是否正确
- 确认端口3306没有被占用

### 2. 权限问题
```sql
-- 如果遇到权限问题，可以执行：
GRANT ALL PRIVILEGES ON blackpink_gym.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
```

### 3. 字符集问题
- 确保MySQL配置文件中设置了UTF-8支持
- 检查数据库和表的字符集是否为utf8mb4

## 重要提醒

⚠️ **密码安全**: 生产环境请修改默认密码！
⚠️ **数据备份**: 定期备份数据库数据
⚠️ **防火墙**: 确保3306端口的安全配置 