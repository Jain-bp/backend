#!/bin/bash

# 人脸上传功能测试脚本
# 测试会员人脸绑定和更新功能

BASE_URL="http://localhost:8080/api"

echo "=== BlackPink 24H健身房 - 人脸上传功能测试 ==="
echo "测试服务器: $BASE_URL"
echo "========================================"

# 1. 测试系统健康状态
echo -e "\n1. 测试系统健康状态..."
curl -s -X GET "$BASE_URL/test/health" | jq '.'

# 2. 获取会员列表
echo -e "\n2. 获取会员列表..."
curl -s -X GET "$BASE_URL/member/page?current=1&size=10" | jq '.data.records[] | {id, name, phone, memberNumber}'

# 3. 创建测试图片文件（Base64编码的1x1像素图片）
echo -e "\n3. 创建测试图片文件..."
cat > test_face.jpg << 'EOF'
/9j/4AAQSkZJRgABAQEAYABgAAD/2wBDAAEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQH/2wBDAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQH/wAARCAABAAEDAREAAhEBAxEB/8QAFQABAQAAAAAAAAAAAAAAAAAAAAv/xAAUEAEAAAAAAAAAAAAAAAAAAAAA/8QAFQEBAQAAAAAAAAAAAAAAAAAAAAX/xAAUEQEAAAAAAAAAAAAAAAAAAAAA/9oADAMBAAIRAxEAPwCdABmX/9k=
EOF

# 将Base64内容转换为二进制文件
echo "$(cat test_face.jpg | base64 -d)" > test_face_binary.jpg

# 4. 测试绑定人脸信息（使用会员ID=1）
echo -e "\n4. 测试绑定人脸信息..."
curl -s -X POST "$BASE_URL/member/bind-face" \
  -F "memberId=1" \
  -F "image=@test_face_binary.jpg" | jq '.'

# 5. 测试更新人脸信息（使用会员ID=1）
echo -e "\n5. 测试更新人脸信息..."
curl -s -X PUT "$BASE_URL/member/update-face" \
  -F "memberId=1" \
  -F "image=@test_face_binary.jpg" | jq '.'

# 6. 测试检查人脸信息
echo -e "\n6. 测试检查人脸信息..."
curl -s -X GET "$BASE_URL/member/1/has-face" | jq '.'

# 7. 测试人脸识别
echo -e "\n7. 测试人脸识别..."
curl -s -X POST "$BASE_URL/member/face-recognition" \
  -F "image=@test_face_binary.jpg" | jq '.'

# 8. 测试删除人脸信息
echo -e "\n8. 测试删除人脸信息..."
curl -s -X DELETE "$BASE_URL/member/1/face" | jq '.'

# 清理临时文件
rm -f test_face.jpg test_face_binary.jpg

echo -e "\n=== 人脸上传功能测试完成 ===" 