#!/bin/bash

echo "正在初始化MySQL数据库..."

# MySQL连接信息
MYSQL_HOST="localhost"
MYSQL_PORT="3306"
MYSQL_USER="root"
MYSQL_PASSWORD="Vvj!3344179"
DATABASE_NAME="blackpink_gym"

# 检查MySQL是否运行
if ! mysqladmin ping -h"$MYSQL_HOST" -P"$MYSQL_PORT" -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" --silent; then
    echo "错误: 无法连接到MySQL服务器。请确保MySQL正在运行。"
    exit 1
fi

echo "MySQL连接成功！"

# 执行初始化脚本
echo "执行数据库初始化脚本..."
mysql -h"$MYSQL_HOST" -P"$MYSQL_PORT" -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" < mysql_init.sql

if [ $? -eq 0 ]; then
    echo "✅ 数据库初始化成功！"
    echo "数据库名称: $DATABASE_NAME"
    echo "现在可以启动Spring Boot应用了。"
else
    echo "❌ 数据库初始化失败！"
    exit 1
fi 