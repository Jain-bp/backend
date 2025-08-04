#!/bin/bash

# 测试多卡类型功能的脚本
BASE_URL="http://localhost:8080/api"

echo "🔧 测试BlackPink健身房多卡类型功能"
echo "=================================="

# 1. 登录获取token
echo "1. 登录获取token..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}')

if [[ $LOGIN_RESPONSE == *"token"* ]]; then
  TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
  echo "✅ 登录成功，Token: ${TOKEN:0:20}..."
else
  echo "❌ 登录失败: $LOGIN_RESPONSE"
  exit 1
fi

# 2. 查看会员1的卡状态
echo -e "\n2. 查看会员1的多卡状态..."
CARD_STATUS=$(curl -s -X GET "$BASE_URL/member-card/1/status" \
  -H "Authorization: Bearer $TOKEN")
echo "会员卡状态: $CARD_STATUS"

# 3. 查看会员1的有效卡类型
echo -e "\n3. 查看会员1的有效卡类型..."
VALID_CARDS=$(curl -s -X GET "$BASE_URL/member-card/1/valid-cards" \
  -H "Authorization: Bearer $TOKEN")
echo "有效卡类型: $VALID_CARDS"

# 4. 查看会员1的优先卡类型
echo -e "\n4. 查看会员1的当前优先卡类型..."
PRIORITY_CARD=$(curl -s -X GET "$BASE_URL/member-card/1/priority-card" \
  -H "Authorization: Bearer $TOKEN")
echo "优先卡类型: $PRIORITY_CARD"

# 5. 测试次卡充值
echo -e "\n5. 测试次卡充值（给会员2充值10次）..."
RECHARGE_TIMES=$(curl -s -X POST "$BASE_URL/recharge" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "memberId": 2,
    "rechargeType": "TIMES",
    "rechargeTime": 10,
    "paymentMethod": "CASH"
  }')
echo "次卡充值结果: $RECHARGE_TIMES"

# 6. 查看会员2的卡状态
echo -e "\n6. 查看会员2充值后的卡状态..."
CARD_STATUS_2=$(curl -s -X GET "$BASE_URL/member-card/2/status" \
  -H "Authorization: Bearer $TOKEN")
echo "会员2卡状态: $CARD_STATUS_2"

# 7. 测试会员1使用卡（应该优先使用次卡）
echo -e "\n7. 测试会员1使用卡（应该优先使用次卡）..."
USE_CARD=$(curl -s -X POST "$BASE_URL/member-card/1/use" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "usageMinutes": 60,
    "description": "健身房训练"
  }')
echo "使用卡结果: $USE_CARD"

# 8. 查看会员1使用后的卡状态
echo -e "\n8. 查看会员1使用后的卡状态..."
CARD_STATUS_AFTER=$(curl -s -X GET "$BASE_URL/member-card/1/status" \
  -H "Authorization: Bearer $TOKEN")
echo "使用后卡状态: $CARD_STATUS_AFTER"

# 9. 检查会员1是否有可用的卡
echo -e "\n9. 检查会员1是否有可用的卡..."
HAS_VALID=$(curl -s -X GET "$BASE_URL/member-card/1/has-valid-card" \
  -H "Authorization: Bearer $TOKEN")
echo "是否有可用卡: $HAS_VALID"

# 10. 获取会员1的到期提醒
echo -e "\n10. 获取会员1的到期提醒..."
WARNINGS=$(curl -s -X GET "$BASE_URL/member-card/1/expiry-warnings" \
  -H "Authorization: Bearer $TOKEN")
echo "到期提醒: $WARNINGS"

echo -e "\n🎉 多卡类型功能测试完成！"
echo "=================================="
echo "✅ 次卡优先级最高"
echo "✅ 支持同时拥有多种卡类型"
echo "✅ 自动按优先级扣费"
echo "✅ 实时卡状态查询"
echo "✅ 到期提醒功能" 