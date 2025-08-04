#!/bin/bash

# BlackPink 24H健身房管理系统 - 管理员管理功能测试脚本

BASE_URL="http://localhost:8080/api"

echo "🏋️‍♀️ BlackPink 24H健身房管理系统 - 管理员管理功能测试"
echo "=========================================================="

# 1. 登录获取token
echo "1. 🔐 管理员登录..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}')

echo "登录响应: $LOGIN_RESPONSE"

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
echo "获取到Token: $TOKEN"

if [ -z "$TOKEN" ]; then
    echo "❌ 登录失败，无法获取token"
    exit 1
fi

echo ""

# 2. 查询管理员列表
echo "2. 📋 查询管理员列表..."
ADMIN_LIST_RESPONSE=$(curl -s "$BASE_URL/admin/page?current=1&size=10" \
  -H "Authorization: Bearer $TOKEN")

echo "管理员列表响应: $ADMIN_LIST_RESPONSE"
echo ""

# 3. 创建新管理员
echo "3. ➕ 创建新管理员..."
CREATE_ADMIN_RESPONSE=$(curl -s -X POST "$BASE_URL/admin" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testmanager",
    "password": "password123",
    "realName": "测试管理员",
    "email": "testmanager@blackpink-gym.com",
    "phone": "13800138888",
    "role": "ADMIN",
    "status": 1
  }')

echo "创建管理员响应: $CREATE_ADMIN_RESPONSE"
echo ""

# 4. 再次查询管理员列表，验证创建成功
echo "4. 📋 验证管理员创建 - 再次查询列表..."
ADMIN_LIST_RESPONSE2=$(curl -s "$BASE_URL/admin/page?current=1&size=10" \
  -H "Authorization: Bearer $TOKEN")

echo "更新后的管理员列表: $ADMIN_LIST_RESPONSE2"

# 提取新创建的管理员ID
NEW_ADMIN_ID=$(echo $ADMIN_LIST_RESPONSE2 | grep -o '"id":[0-9]*' | grep -v '"id":1' | head -1 | cut -d':' -f2)
echo "新创建的管理员ID: $NEW_ADMIN_ID"
echo ""

if [ ! -z "$NEW_ADMIN_ID" ]; then
    # 5. 更新管理员信息
    echo "5. ✏️ 更新管理员信息..."
    UPDATE_ADMIN_RESPONSE=$(curl -s -X PUT "$BASE_URL/admin/$NEW_ADMIN_ID" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d '{
        "realName": "测试管理员(已更新)",
        "email": "updated@blackpink-gym.com",
        "phone": "13900139999"
      }')

    echo "更新管理员响应: $UPDATE_ADMIN_RESPONSE"
    echo ""

    # 6. 重置密码
    echo "6. 🔑 重置管理员密码..."
    RESET_PASSWORD_RESPONSE=$(curl -s -X POST "$BASE_URL/admin/$NEW_ADMIN_ID/reset-password" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d '{"newPassword": "newpassword123"}')

    echo "重置密码响应: $RESET_PASSWORD_RESPONSE"
    echo ""

    # 7. 切换管理员状态
    echo "7. 🔄 切换管理员状态..."
    TOGGLE_STATUS_RESPONSE=$(curl -s -X POST "$BASE_URL/admin/$NEW_ADMIN_ID/toggle-status" \
      -H "Authorization: Bearer $TOKEN")

    echo "切换状态响应: $TOGGLE_STATUS_RESPONSE"
    echo ""

    # 8. 查询特定管理员详情
    echo "8. 🔍 查询管理员详情..."
    ADMIN_DETAIL_RESPONSE=$(curl -s "$BASE_URL/admin/$NEW_ADMIN_ID" \
      -H "Authorization: Bearer $TOKEN")

    echo "管理员详情响应: $ADMIN_DETAIL_RESPONSE"
    echo ""

    # 9. 删除管理员
    echo "9. 🗑️ 删除测试管理员..."
    DELETE_ADMIN_RESPONSE=$(curl -s -X DELETE "$BASE_URL/admin/$NEW_ADMIN_ID" \
      -H "Authorization: Bearer $TOKEN")

    echo "删除管理员响应: $DELETE_ADMIN_RESPONSE"
    echo ""
fi

# 10. 统计管理员数量
echo "10. 📊 统计管理员数量..."
COUNT_RESPONSE=$(curl -s "$BASE_URL/admin/count?status=1" \
  -H "Authorization: Bearer $TOKEN")

echo "管理员数量统计: $COUNT_RESPONSE"
echo ""

# 11. 最终验证 - 查询管理员列表
echo "11. ✅ 最终验证 - 查询管理员列表..."
FINAL_ADMIN_LIST=$(curl -s "$BASE_URL/admin/page?current=1&size=10" \
  -H "Authorization: Bearer $TOKEN")

echo "最终管理员列表: $FINAL_ADMIN_LIST"
echo ""

echo "🎉 管理员管理功能测试完成！"
echo "==========================================================" 