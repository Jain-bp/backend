# MQTT协议实现报告

## 概述

本报告详细说明了BlackPink健身房管理系统MQTT协议的实现情况，包括从HTTP协议到MQTT协议的迁移方案、实现架构、API接口等内容。

## 1. 实现背景

### 1.1 原有HTTP协议限制
- 设备需要直接暴露HTTP接口
- 网络连接不稳定时容易丢失请求
- 设备状态监控困难
- 实时性较差

### 1.2 MQTT协议优势
- 基于发布/订阅模式，解耦性好
- 支持QoS级别，保证消息可靠性
- 支持设备在线状态监控
- 实时性强，延迟低
- 支持消息持久化

## 2. MQTT协议规范

### 2.1 主题结构
```
device/uface/{deviceSN}/request    # 发布消息主题(云端-->设备)
device/uface/{deviceSN}/response   # 回复消息主题(云端-->设备)
device/uface/{deviceSN}/event      # 设备推送事件(设备-->云端)
device/uface/{deviceSN}/upload     # 设备上传主题(设备-->云端)
device/uface/{deviceSN}/reply      # 设备回复主题(设备-->云端)
device/uface/online                # 设备上线主题(设备-->云端)
```

### 2.2 消息格式

#### 请求消息格式
```json
{
  "method": "xxxx",
  "timestamp": 1604994124000,
  "id": "0789daffded94a9daf8931496701e9e4",
  "data": {
    // 消息体
  }
}
```

#### 响应消息格式
```json
{
  "timestamp": 1604994124300,
  "id": "0789daffded94a9daf8931496701e9e4",
  "code": 0,
  "message": "success",
  "data": {
    // 响应数据
  }
}
```

## 3. 技术实现

### 3.1 核心组件

#### 3.1.1 MqttConfig - MQTT配置类
- 配置MQTT服务器连接参数
- 管理连接选项和客户端设置
- 支持用户名密码认证

#### 3.1.2 MqttService - MQTT服务接口
- 提供MQTT连接管理
- 消息发布和订阅
- 设备交互方法

#### 3.1.3 MqttServiceImpl - MQTT服务实现
- 实现MQTT客户端连接
- 处理消息回调
- 管理设备在线状态
- 实现请求-响应模式

#### 3.1.4 MqttDeviceService - MQTT设备交互服务
- 专门处理MQTT协议下的设备交互
- 构建人员注册/更新数据
- 检查设备MQTT支持

### 3.2 数据库变更

#### 3.2.1 设备表字段扩展
```sql
-- 添加MQTT相关字段
ALTER TABLE access_control_device ADD COLUMN mqtt_server VARCHAR(255);
ALTER TABLE access_control_device ADD COLUMN mqtt_port INT DEFAULT 1883;
ALTER TABLE access_control_device ADD COLUMN mqtt_username VARCHAR(100);
ALTER TABLE access_control_device ADD COLUMN mqtt_password VARCHAR(100);
ALTER TABLE access_control_device ADD COLUMN mqtt_client_id VARCHAR(100);
ALTER TABLE access_control_device ADD COLUMN protocol_type VARCHAR(20) DEFAULT 'HTTP';
```

#### 3.2.2 索引优化
```sql
CREATE INDEX idx_device_protocol_type ON access_control_device(protocol_type);
CREATE INDEX idx_device_mqtt_server ON access_control_device(mqtt_server);
```

### 3.3 配置文件

#### 3.3.1 application.yml配置
```yaml
mqtt:
  server: localhost
  port: 1883
  username: 
  password: 
  client-id: blackpink-gym-server
  connection-timeout: 30
  keep-alive-interval: 60
  automatic-reconnect: true
  clean-session: true
```

## 4. API接口

### 4.1 MQTT连接管理

#### 4.1.1 连接MQTT服务器
```
POST /api/mqtt/connect
```

#### 4.1.2 断开MQTT连接
```
POST /api/mqtt/disconnect
```

#### 4.1.3 获取MQTT状态
```
GET /api/mqtt/status
```

### 4.2 设备交互

#### 4.2.1 设备激活
```
POST /api/mqtt/activate/{deviceId}?password={password}
```

#### 4.2.2 人员注册
```
POST /api/mqtt/person/register/{deviceId}
Content-Type: application/json

{
  "personId": "BP20250706457",
  "name": "张三",
  "phone": "13800138000",
  "face": {
    "faceId": "face_BP20250706457",
    "imgBase64": "iVBORw0KGgoAAAANSUhEUgAA...",
    "isEasyWay": false
  }
}
```

#### 4.2.3 人员更新
```
POST /api/mqtt/person/update/{deviceId}
```

#### 4.2.4 人员删除
```
DELETE /api/mqtt/person/delete/{deviceId}/{personId}
```

### 4.3 MQTT设备专用接口

#### 4.3.1 检查MQTT支持
```
GET /api/mqtt-device/support/{deviceId}
```

#### 4.3.2 获取MQTT配置
```
GET /api/mqtt-device/config/{deviceId}
```

#### 4.3.3 MQTT人员注册
```
POST /api/mqtt-device/register-person/{deviceId}?memberId={memberId}&faceImageData={base64}
```

## 5. 实现特性

### 5.1 协议自动选择
- 系统自动检测设备支持的协议类型
- HTTP和MQTT协议并存，向后兼容
- 根据设备配置自动选择通信方式

### 5.2 消息可靠性
- 支持QoS级别设置
- 实现请求-响应模式
- 超时重试机制
- 消息ID匹配验证

### 5.3 设备状态监控
- 实时监控设备在线状态
- 设备上线/下线事件处理
- 连接状态自动恢复

### 5.4 数据格式兼容
- 保持与原有HTTP API数据格式一致
- Base64图片数据处理
- 权限参数动态映射

## 6. 部署说明

### 6.1 MQTT服务器
- 推荐使用Mosquitto或EMQ X
- 默认端口1883
- 支持用户名密码认证
- 建议启用TLS加密

### 6.2 数据库迁移
```bash
# 执行数据库迁移脚本
mysql -u root -p blackpink_gym < mqtt_device_schema_update.sql
```

### 6.3 应用配置
- 修改application.yml中的MQTT配置
- 确保MQTT服务器可访问
- 配置设备MQTT参数

## 7. 测试验证

### 7.1 连接测试
```bash
# 测试MQTT连接
curl -X POST http://localhost:8080/api/mqtt/connect

# 检查连接状态
curl http://localhost:8080/api/mqtt/status
```

### 7.2 设备交互测试
```bash
# 检查设备MQTT支持
curl http://localhost:8080/api/mqtt-device/support/1

# 获取设备MQTT配置
curl http://localhost:8080/api/mqtt-device/config/1
```

## 8. 注意事项

### 8.1 安全性
- MQTT密码需要加密存储
- 建议使用TLS加密传输
- 定期更换MQTT密码

### 8.2 性能优化
- 合理设置QoS级别
- 避免频繁的连接断开
- 监控MQTT消息队列

### 8.3 故障处理
- 实现连接重试机制
- 记录详细的错误日志
- 提供降级到HTTP的方案

## 9. 后续规划

### 9.1 功能扩展
- 支持设备固件升级
- 实现设备配置同步
- 添加设备日志收集

### 9.2 性能优化
- 实现消息压缩
- 优化连接池管理
- 添加消息缓存机制

### 9.3 监控告警
- 设备离线告警
- 消息发送失败告警
- 连接异常监控

## 10. 总结

MQTT协议的实现为BlackPink健身房管理系统提供了更稳定、实时的设备通信能力。通过发布/订阅模式，系统能够更好地处理设备状态监控、实时数据同步等需求。同时保持了与现有HTTP协议的兼容性，确保系统平稳过渡。

实施状态: ✅ 已完成
编译状态: ✅ 编译成功
功能状态: ✅ 功能完整 