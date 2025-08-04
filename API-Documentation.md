# BlackPink 24H健身房管理系统 - API文档

## 📖 接口概览

本文档详细描述了BlackPink 24H健身房管理系统的所有后端API接口。

**基础URL**: `http://localhost:8080/api`

**认证方式**: JWT Bearer Token

## 🔐 认证模块 (AuthController)

### 1.1 用户登录
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userInfo": {
      "id": 1,
      "username": "admin",
      "realName": "BlackPink管理员",
      "role": "ADMIN",
      "email": "admin@blackpink.gym",
      "phone": "13800138000",
      "avatar": "https://via.placeholder.com/100x100",
      "status": 1,
      "permissions": ["admin:read", "admin:write", "member:read", "member:write"]
    }
  }
}
```

### 1.2 用户登出
```http
POST /api/auth/logout
Authorization: Bearer {token}
```

### 1.3 获取用户信息
```http
GET /api/auth/user-info
Authorization: Bearer {token}
```

### 1.4 刷新Token
```http
POST /api/auth/refresh-token
Authorization: Bearer {token}
```

### 1.5 修改密码
```http
POST /api/auth/change-password
Authorization: Bearer {token}
Content-Type: application/json

{
  "oldPassword": "admin123",
  "newPassword": "newpassword"
}
```

### 1.6 忘记密码
```http
POST /api/auth/forgot-password
Content-Type: application/json

{
  "email": "admin@blackpink.gym"
}
```

### 1.7 验证Token
```http
POST /api/auth/verify-token
Authorization: Bearer {token}
```

## 👥 管理员管理 (AdminController)

### 2.1 分页查询管理员列表
```http
GET /api/admin/page?current=1&size=10&username=admin&realName=&role=&status=1
Authorization: Bearer {token}
```

**查询参数**:
- `current`: 当前页码 (默认: 1)
- `size`: 每页数量 (默认: 10)
- `username`: 用户名 (可选)
- `realName`: 真实姓名 (可选)
- `role`: 角色 (可选)
- `status`: 状态 (可选)

### 2.2 创建管理员
```http
POST /api/admin
Authorization: Bearer {token}
Content-Type: application/json

{
  "username": "newadmin",
  "password": "password123",
  "realName": "新管理员",
  "email": "newadmin@blackpink.gym",
  "phone": "13800138001",
  "role": "ADMIN"
}
```

### 2.3 更新管理员信息
```http
PUT /api/admin/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "realName": "更新后的姓名",
  "email": "updated@blackpink.gym",
  "phone": "13800138002",
  "role": "STAFF"
}
```

### 2.4 删除管理员
```http
DELETE /api/admin/{id}
Authorization: Bearer {token}
```

### 2.5 重置密码
```http
POST /api/admin/{id}/reset-password
Authorization: Bearer {token}
Content-Type: application/json

"newpassword123"
```

### 2.6 统计管理员数量
```http
GET /api/admin/count?status=1
Authorization: Bearer {token}
```

## 👤 会员管理 (MemberController)

### 3.1 分页查询会员列表
```http
GET /api/member/page?current=1&size=10&memberNo=&name=&phone=&membershipType=&status=1
Authorization: Bearer {token}
```

**查询参数**:
- `current`: 当前页码 (默认: 1)
- `size`: 每页数量 (默认: 10)
- `memberNo`: 会员编号 (可选)
- `name`: 姓名 (可选)
- `phone`: 手机号 (可选)
- `membershipType`: 会员类型 (可选)
- `status`: 状态 (可选)

### 3.2 根据ID获取会员详情
```http
GET /api/member/{id}
Authorization: Bearer {token}
```

### 3.3 创建会员
```http
POST /api/member
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Lisa Manoban",
  "phone": "13800138002",
  "gender": 0,
  "age": 24,
  "idCard": "123456789012345678",
  "emergencyContact": "紧急联系人",
  "emergencyPhone": "13800138003",
  "address": "K-POP Avenue, Seoul",
  "membershipType": "MONTH"
}
```

### 3.4 更新会员信息
```http
PUT /api/member/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Lisa Manoban Updated",
  "phone": "13800138002",
  "age": 25,
  "address": "Updated Address"
}
```

### 3.5 删除会员
```http
DELETE /api/member/{id}
Authorization: Bearer {token}
```

### 3.6 会员充值
```http
POST /api/member/{id}/recharge
Authorization: Bearer {token}
Content-Type: application/json

{
  "rechargeType": "MONTH",
  "rechargeTime": 1,
  "paymentMethod": "ALIPAY"
}
```

**充值类型说明**:
- `MINUTE`: 按分钟计费
- `WEEK`: 周卡
- `MONTH`: 月卡
- `YEAR`: 年卡

**支付方式**:
- `CASH`: 现金
- `ALIPAY`: 支付宝
- `WECHAT`: 微信
- `CARD`: 银行卡

### 3.7 会员签到
```http
POST /api/member/{id}/checkin
Authorization: Bearer {token}
```

### 3.8 根据手机号查找会员
```http
GET /api/member/phone/{phone}
Authorization: Bearer {token}
```

### 3.9 获取会员统计信息
```http
GET /api/member/stats
Authorization: Bearer {token}
```

### 3.10 获取即将过期的会员
```http
GET /api/member/expiring?days=7
Authorization: Bearer {token}
```

### 3.11 导出会员数据
```http
GET /api/member/export
Authorization: Bearer {token}
```

## 💰 充值记录管理 (RechargeRecordController)

### 4.1 分页查询充值记录
```http
GET /api/recharge/page?current=1&size=10&memberName=&memberPhone=&rechargeType=&paymentStatus=&startTime=&endTime=
Authorization: Bearer {token}
```

**查询参数**:
- `current`: 当前页码 (默认: 1)
- `size`: 每页数量 (默认: 10)
- `memberName`: 会员姓名 (可选)
- `memberPhone`: 会员手机号 (可选)
- `rechargeType`: 充值类型 (可选)
- `paymentStatus`: 支付状态 (可选)
- `startTime`: 开始时间 (可选)
- `endTime`: 结束时间 (可选)

### 4.2 根据ID获取充值记录详情
```http
GET /api/recharge/{id}
Authorization: Bearer {token}
```

### 4.3 创建充值记录
```http
POST /api/recharge
Authorization: Bearer {token}
Content-Type: application/json

{
  "memberId": 1,
  "memberName": "Lisa Manoban",
  "memberPhone": "13800138002",
  "rechargeType": "MONTH",
  "rechargeAmount": 299.00,
  "rechargeTime": 30,
  "paymentMethod": "ALIPAY",
  "operatorId": 1,
  "operatorName": "管理员",
  "orderNo": "BP20250606001"
}
```

### 4.4 获取收入统计
```http
GET /api/recharge/revenue-stats
Authorization: Bearer {token}
```

### 4.5 获取充值类型统计
```http
GET /api/recharge/type-stats
Authorization: Bearer {token}
```

### 4.6 获取近期充值趋势
```http
GET /api/recharge/trend?days=30
Authorization: Bearer {token}
```

### 4.7 根据会员ID获取充值记录
```http
GET /api/recharge/member/{memberId}
Authorization: Bearer {token}
```

### 4.8 退款
```http
POST /api/recharge/{id}/refund
Authorization: Bearer {token}
```

### 4.9 导出充值记录
```http
GET /api/recharge/export?startTime=2025-06-01&endTime=2025-06-30
Authorization: Bearer {token}
```

## 📊 统计分析 (StatisticsController)

### 5.1 获取首页统计数据
```http
GET /api/statistics/dashboard
Authorization: Bearer {token}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "totalMembers": 125,
    "todayRevenue": 1580.00,
    "monthRevenue": 45600.00,
    "totalRevenue": 156800.00,
    "activeMembers": 98,
    "adminCount": 5
  }
}
```

### 5.2 获取今日数据概览
```http
GET /api/statistics/today
Authorization: Bearer {token}
```

### 5.3 获取会员增长趋势
```http
GET /api/statistics/member-growth?days=30
Authorization: Bearer {token}
```

### 5.4 获取收入趋势
```http
GET /api/statistics/revenue-trend?days=30
Authorization: Bearer {token}
```

### 5.5 获取充值类型统计
```http
GET /api/statistics/recharge-type
Authorization: Bearer {token}
```

### 5.6 获取会员类型分布
```http
GET /api/statistics/member-type
Authorization: Bearer {token}
```

### 5.7 获取综合报表数据
```http
GET /api/statistics/report?startDate=2025-06-01&endDate=2025-06-30
Authorization: Bearer {token}
```

### 5.8 获取实时数据
```http
GET /api/statistics/realtime
Authorization: Bearer {token}
```

## ⚙️ 系统管理 (SystemController)

### 6.1 获取系统配置
```http
GET /api/system/config
Authorization: Bearer {token}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "gymName": "BlackPink 24H健身房",
    "version": "1.0.0",
    "theme": "blackpink",
    "businessHours": "24小时营业",
    "contactPhone": "400-BLACKPINK",
    "address": "K-POP Avenue, Seoul",
    "maxMembers": 10000,
    "supportedPayments": ["CASH", "ALIPAY", "WECHAT", "CARD"]
  }
}
```

### 6.2 获取充值套餐列表
```http
GET /api/system/packages
Authorization: Bearer {token}
```

### 6.3 获取支付方式列表
```http
GET /api/system/payment-methods
Authorization: Bearer {token}
```

### 6.4 获取会员状态选项
```http
GET /api/system/member-status
Authorization: Bearer {token}
```

### 6.5 获取管理员角色选项
```http
GET /api/system/admin-roles
Authorization: Bearer {token}
```

### 6.6 系统健康检查
```http
GET /api/system/health
Authorization: Bearer {token}
```

### 6.7 获取字典数据
```http
GET /api/system/dictionaries
Authorization: Bearer {token}
```

### 6.8 获取BlackPink主题配置
```http
GET /api/system/theme
Authorization: Bearer {token}
```

## 🧪 测试接口 (TestController)

### 7.1 健康检查
```http
GET /api/test/health
```

### 7.2 系统信息
```http
GET /api/test/info
```

## 📝 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权访问 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 🎨 数据字典

### 会员状态 (Member Status)
- `0`: 禁用
- `1`: 正常
- `2`: 过期

### 会员类型 (Membership Type)
- `MINUTE`: 按分钟计费
- `WEEK`: 周卡
- `MONTH`: 月卡
- `YEAR`: 年卡

### 支付方式 (Payment Method)
- `CASH`: 现金
- `ALIPAY`: 支付宝
- `WECHAT`: 微信支付
- `CARD`: 银行卡

### 支付状态 (Payment Status)
- `0`: 待支付
- `1`: 已支付
- `2`: 已退款

### 管理员角色 (Admin Role)
- `SUPER_ADMIN`: 超级管理员
- `ADMIN`: 管理员
- `STAFF`: 员工

### 性别 (Gender)
- `0`: 女
- `1`: 男

## 💡 使用示例

### 前端调用示例 (JavaScript)
```javascript
// 登录
const loginResponse = await fetch('/api/auth/login', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    username: 'admin',
    password: 'admin123'
  })
});

const loginData = await loginResponse.json();
const token = loginData.data.token;

// 获取会员列表
const memberResponse = await fetch('/api/member/page?current=1&size=10', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json',
  }
});

const memberData = await memberResponse.json();
console.log(memberData.data.records); // 会员列表
```

### 会员充值流程示例
```javascript
// 1. 根据手机号查找会员
const member = await fetch(`/api/member/phone/13800138002`, {
  headers: { 'Authorization': `Bearer ${token}` }
});

// 2. 获取充值套餐
const packages = await fetch('/api/system/packages', {
  headers: { 'Authorization': `Bearer ${token}` }
});

// 3. 执行充值
const rechargeResult = await fetch(`/api/member/${memberId}/recharge`, {
  method: 'POST',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    rechargeType: 'MONTH',
    rechargeTime: 1,
    paymentMethod: 'ALIPAY'
  })
});
```

## 🚀 快速测试

**基础测试命令**:
```bash
# 健康检查
curl -X GET http://localhost:8080/api/test/health

# 登录获取token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 使用token访问接口
curl -X GET http://localhost:8080/api/member/page \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## 💖 BlackPink主题特色

这个健身房管理系统专为BlackPink粉丝打造，包含：

- 🎀 **粉色主题设计**
- 💗 **BlackPink成员数据**
- ✨ **K-POP风格命名**
- 🏋️‍♀️ **24小时健身房管理**

**默认测试账户**:
- 用户名: `admin`
- 密码: `admin123`

**测试会员数据**:
- Jennie Kim (BP001)
- Lisa Manoban (BP002)  
- Rosé Park (BP003)
- Jisoo Kim (BP004)

---

**BlackPink 24H Gym Management System** - 让健身管理更简单，更美好！ 🏋️‍♀️✨ 