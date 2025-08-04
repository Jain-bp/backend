#!/bin/bash

# BlackPink健身房微信小程序API测试脚本
# 测试微信登录、绑定和充值相关接口

BASE_URL="http://localhost:8080/api"
CONTENT_TYPE="Content-Type: application/json"

echo "======================================"
echo "BlackPink健身房微信小程序API测试"
echo "======================================"

# 1. 测试微信登录
echo -e "\n1. 测试微信登录..."
WX_LOGIN_RESPONSE=$(curl -s -X POST "${BASE_URL}/wx/login" \
  -H "${CONTENT_TYPE}" \
  -d '{
    "code": "mock_wx_code_12345",
    "userInfo": {
      "nickName": "BlackPink粉丝",
      "avatarUrl": "https://example.com/avatar.jpg",
      "gender": 2,
      "country": "中国",
      "province": "广东",
      "city": "深圳",
      "language": "zh_CN"
    }
  }')

echo "微信登录响应: $WX_LOGIN_RESPONSE"

# 提取openId（模拟）
OPEN_ID="mock_openid_$(date +%s)"
echo "模拟OpenID: $OPEN_ID"

# 2. 测试绑定手机号
echo -e "\n2. 测试绑定手机号..."
BIND_PHONE_RESPONSE=$(curl -s -X POST "${BASE_URL}/wx/bind-phone" \
  -H "${CONTENT_TYPE}" \
  -d '{
    "phone": "13800138000",
    "openId": "'$OPEN_ID'"
  }')

echo "绑定手机号响应: $BIND_PHONE_RESPONSE"

# 3. 测试绑定会员
echo -e "\n3. 测试绑定会员..."
BIND_MEMBER_RESPONSE=$(curl -s -X POST "${BASE_URL}/wx/bind-member" \
  -H "${CONTENT_TYPE}" \
  -d '{
    "memberNo": "BP001",
    "openId": "'$OPEN_ID'"
  }')

echo "绑定会员响应: $BIND_MEMBER_RESPONSE"

# 4. 测试获取用户信息（需要token）
echo -e "\n4. 测试获取用户信息..."
TOKEN="mock-jwt-token-member-1"
USER_INFO_RESPONSE=$(curl -s -X GET "${BASE_URL}/wx/user-info" \
  -H "${CONTENT_TYPE}" \
  -H "Authorization: Bearer $TOKEN")

echo "获取用户信息响应: $USER_INFO_RESPONSE"

# 5. 测试会员签到
echo -e "\n5. 测试会员签到..."
CHECKIN_RESPONSE=$(curl -s -X POST "${BASE_URL}/member/checkin" \
  -H "${CONTENT_TYPE}" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{}')

echo "会员签到响应: $CHECKIN_RESPONSE"

# 6. 测试获取会员信息
echo -e "\n6. 测试获取会员信息..."
MEMBER_INFO_RESPONSE=$(curl -s -X GET "${BASE_URL}/member/info" \
  -H "${CONTENT_TYPE}" \
  -H "Authorization: Bearer $TOKEN")

echo "获取会员信息响应: $MEMBER_INFO_RESPONSE"

# 7. 测试创建充值订单
echo -e "\n7. 测试创建充值订单..."
CREATE_ORDER_RESPONSE=$(curl -s -X POST "${BASE_URL}/recharge/create-order" \
  -H "${CONTENT_TYPE}" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "packageId": 2,
    "packageType": "MONTHLY",
    "amount": 298.00,
    "paymentMethod": "wechat",
    "couponId": null
  }')

echo "创建充值订单响应: $CREATE_ORDER_RESPONSE"

# 8. 测试获取充值记录
echo -e "\n8. 测试获取充值记录..."
RECHARGE_RECORDS_RESPONSE=$(curl -s -X GET "${BASE_URL}/recharge/records?current=1&size=5" \
  -H "${CONTENT_TYPE}" \
  -H "Authorization: Bearer $TOKEN")

echo "获取充值记录响应: $RECHARGE_RECORDS_RESPONSE"

# 9. 测试获取签到记录
echo -e "\n9. 测试获取签到记录..."
CHECKIN_RECORDS_RESPONSE=$(curl -s -X GET "${BASE_URL}/member/checkin-records?current=1&size=5" \
  -H "${CONTENT_TYPE}" \
  -H "Authorization: Bearer $TOKEN")

echo "获取签到记录响应: $CHECKIN_RECORDS_RESPONSE"

# 10. 测试获取统计数据
echo -e "\n10. 测试获取统计数据..."
STATS_RESPONSE=$(curl -s -X GET "${BASE_URL}/statistics/member-stats" \
  -H "${CONTENT_TYPE}" \
  -H "Authorization: Bearer $TOKEN")

echo "获取统计数据响应: $STATS_RESPONSE"

echo -e "\n======================================"
echo "微信小程序API测试完成"
echo "======================================"

# 检查服务器状态
echo -e "\n检查服务器状态..."
SERVER_STATUS=$(curl -s -o /dev/null -w "%{http_code}" "${BASE_URL}/health" || echo "连接失败")
if [ "$SERVER_STATUS" = "200" ]; then
    echo "✅ 服务器运行正常"
elif [ "$SERVER_STATUS" = "连接失败" ]; then
    echo "❌ 无法连接到服务器，请确认服务器是否启动"
    echo "   启动命令: cd backend && mvn spring-boot:run"
else
    echo "⚠️  服务器响应异常，状态码: $SERVER_STATUS"
fi

echo -e "\n提示："
echo "1. 确保后端服务已启动 (http://localhost:8080)"
echo "2. 确保数据库已运行并执行了wx_integration.sql脚本"
echo "3. 如果接口返回错误，请检查日志文件"
echo "4. 微信小程序需要配置正确的AppID和密钥" 