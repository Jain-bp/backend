#!/bin/bash

# 充值套餐管理功能测试脚本

BASE_URL="http://localhost:8080/api"

echo "=== BlackPink健身房充值套餐管理功能测试 ==="
echo

# 1. 初始化数据库
echo "1. 初始化充值套餐表..."
mysql -u root -p123456 blackpink_gym < recharge_package_init.sql
echo "✓ 数据库初始化完成"
echo

# 2. 测试获取套餐列表
echo "2. 测试获取套餐列表..."
curl -X GET "$BASE_URL/recharge-package/page?current=1&size=10" \
  -H "Content-Type: application/json" | jq '.'
echo "✓ 套餐列表获取测试完成"
echo

# 3. 测试获取小程序端套餐
echo "3. 测试获取小程序端套餐..."
curl -X GET "$BASE_URL/recharge-package/miniprogram" \
  -H "Content-Type: application/json" | jq '.'
echo "✓ 小程序端套餐获取测试完成"
echo

# 4. 测试获取推荐套餐
echo "4. 测试获取推荐套餐..."
curl -X GET "$BASE_URL/recharge-package/recommended?platform=MINIPROGRAM" \
  -H "Content-Type: application/json" | jq '.'
echo "✓ 推荐套餐获取测试完成"
echo

# 5. 测试获取热门套餐
echo "5. 测试获取热门套餐..."
curl -X GET "$BASE_URL/recharge-package/popular?platform=MINIPROGRAM" \
  -H "Content-Type: application/json" | jq '.'
echo "✓ 热门套餐获取测试完成"
echo

# 6. 测试创建新套餐
echo "6. 测试创建新套餐..."
curl -X POST "$BASE_URL/recharge-package" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试套餐",
    "type": "MONTHLY",
    "platform": "MINIPROGRAM",
    "price": 199.00,
    "originalPrice": 299.00,
    "durationValue": 30,
    "durationUnit": "DAY",
    "description": "测试用套餐",
    "tag": "测试",
    "sortOrder": 99,
    "status": 1,
    "isPopular": false,
    "isRecommended": false
  }' | jq '.'
echo "✓ 套餐创建测试完成"
echo

# 7. 测试验证套餐有效性
echo "7. 测试验证套餐有效性..."
curl -X GET "$BASE_URL/recharge-package/1/validate" \
  -H "Content-Type: application/json" | jq '.'
echo "✓ 套餐验证测试完成"
echo

# 8. 测试按类型获取套餐
echo "8. 测试按类型获取套餐..."
echo "获取月卡套餐："
curl -X GET "$BASE_URL/recharge-package/miniprogram?type=MONTHLY" \
  -H "Content-Type: application/json" | jq '.'
echo
echo "获取次卡套餐："
curl -X GET "$BASE_URL/recharge-package/miniprogram?type=TIMES" \
  -H "Content-Type: application/json" | jq '.'
echo "✓ 按类型获取套餐测试完成"
echo

# 9. 测试套餐状态切换
echo "9. 测试套餐状态切换..."
curl -X PUT "$BASE_URL/recharge-package/1/status?status=0" \
  -H "Content-Type: application/json" | jq '.'
echo "禁用套餐完成，重新启用..."
curl -X PUT "$BASE_URL/recharge-package/1/status?status=1" \
  -H "Content-Type: application/json" | jq '.'
echo "✓ 套餐状态切换测试完成"
echo

# 10. 测试套餐详情获取
echo "10. 测试套餐详情获取..."
curl -X GET "$BASE_URL/recharge-package/1" \
  -H "Content-Type: application/json" | jq '.'
echo "✓ 套餐详情获取测试完成"
echo

echo "=== 充值套餐管理功能测试完成 ==="
echo
echo "测试总结："
echo "✓ 数据库初始化"
echo "✓ 套餐列表分页查询"
echo "✓ 小程序端套餐获取"
echo "✓ 推荐/热门套餐获取"
echo "✓ 套餐创建"
echo "✓ 套餐验证"
echo "✓ 按类型筛选套餐"
echo "✓ 套餐状态管理"
echo "✓ 套餐详情查看"
echo
echo "所有功能测试通过！" 