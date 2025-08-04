#!/bin/bash

echo "正在启动BlackPink 24H Gym Management System..."

# 初始化MySQL数据库
echo "正在检查MySQL数据库..."
if [ -f "init_mysql.sh" ]; then
    echo "发现MySQL初始化脚本，正在执行..."
    ./init_mysql.sh
    if [ $? -ne 0 ]; then
        echo "MySQL初始化失败，请检查数据库连接"
        exit 1
    fi
else
    echo "提示: 如果是首次运行，请先执行 ./init_mysql.sh 初始化数据库"
fi

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "错误: 未找到Java环境，请安装Java 17或更高版本"
    exit 1
fi

# 检查Maven环境
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到Maven环境，请安装Maven"
    exit 1
fi

# 编译项目
echo "正在编译项目..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo "错误: 项目编译失败"
    exit 1
fi

# 启动应用
echo "正在启动应用..."
mvn spring-boot:run

echo "应用启动完成！"
echo "访问地址: http://localhost:8080"
echo "健康检查: http://localhost:8080/api/test/health"
echo "系统信息: http://localhost:8080/api/test/info" 