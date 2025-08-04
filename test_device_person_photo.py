#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
设备人员照片显示功能测试脚本
验证设备人员管理页面是否正确显示Base64照片
"""

import requests
import json
import time

# 配置
BASE_URL = "http://localhost:8080/api"
HEADERS = {
    "Content-Type": "application/json"
}

def test_device_person_list():
    """测试设备人员列表API，检查返回的照片数据"""
    print("=== 测试设备人员列表API ===")
    
    try:
        # 获取设备列表
        response = requests.get(f"{BASE_URL}/access-control-device/list")
        if response.status_code != 200:
            print("获取设备列表失败")
            return
        
        devices = response.json().get('data', [])
        if not devices:
            print("没有找到设备")
            return
        
        device_id = devices[0]['id']
        device_name = devices[0]['deviceName']
        print(f"使用设备: {device_name} (ID: {device_id})")
        
        # 获取设备人员列表
        response = requests.get(f"{BASE_URL}/device-person/device-primary-page", {
            'params': {
                'page': 1,
                'size': 5,
                'deviceId': device_id
            }
        })
        
        print(f"API响应状态: {response.status_code}")
        
        if response.status_code == 200:
            data = response.json()
            print(f"响应数据: {json.dumps(data, ensure_ascii=False, indent=2)}")
            
            records = data.get('data', {}).get('records', [])
            print(f"找到 {len(records)} 条记录")
            
            for i, record in enumerate(records):
                print(f"\n--- 记录 {i+1} ---")
                print(f"会员姓名: {record.get('memberName', 'N/A')}")
                print(f"会员编号: {record.get('memberNumber', 'N/A')}")
                print(f"是否有设备照片: {record.get('hasDevicePhoto', False)}")
                
                if record.get('hasDevicePhoto'):
                    base64_data = record.get('devicePhotoBase64', '')
                    if base64_data:
                        print(f"Base64照片数据长度: {len(base64_data)} 字符")
                        print(f"Base64数据预览: {base64_data[:50]}...")
                    else:
                        print("Base64照片数据为空")
                else:
                    print("没有设备照片数据")
                    
        else:
            print(f"API调用失败: {response.text}")
            
    except Exception as e:
        print(f"测试失败: {e}")

def test_device_query():
    """测试直接从设备查询人员数据"""
    print("\n=== 测试直接从设备查询人员数据 ===")
    
    try:
        # 获取设备列表
        response = requests.get(f"{BASE_URL}/access-control-device/list")
        if response.status_code != 200:
            print("获取设备列表失败")
            return
        
        devices = response.json().get('data', [])
        if not devices:
            print("没有找到设备")
            return
        
        device_id = devices[0]['id']
        device_name = devices[0]['deviceName']
        print(f"使用设备: {device_name} (ID: {device_id})")
        
        # 直接从设备查询人员
        response = requests.get(f"{BASE_URL}/device-person/from-device", {
            'params': {
                'deviceId': device_id
            }
        })
        
        print(f"设备查询API响应状态: {response.status_code}")
        
        if response.status_code == 200:
            data = response.json()
            persons = data.get('data', [])
            print(f"设备中找到 {len(persons)} 个人员")
            
            for i, person in enumerate(persons):
                print(f"\n--- 设备人员 {i+1} ---")
                print(f"ID: {person.get('id', 'N/A')}")
                print(f"姓名: {person.get('name', 'N/A')}")
                print(f"电话: {person.get('phone', 'N/A')}")
                
                # 检查照片数据
                photo_data = person.get('photo', '')
                if photo_data:
                    print(f"照片数据长度: {len(photo_data)} 字符")
                    print(f"照片数据预览: {photo_data[:50]}...")
                else:
                    print("没有照片数据")
                    
        else:
            print(f"设备查询失败: {response.text}")
            
    except Exception as e:
        print(f"设备查询测试失败: {e}")

def main():
    """主测试函数"""
    print("🏋️ BlackPink健身房管理系统 - 设备人员照片显示功能测试")
    print("=" * 80)
    
    # 等待应用程序启动
    print("等待应用程序启动...")
    time.sleep(15)
    
    # 测试设备人员列表API
    test_device_person_list()
    
    # 测试直接从设备查询
    test_device_query()
    
    print("\n" + "=" * 80)
    print("测试完成")
    print("\n说明:")
    print("• 如果hasDevicePhoto为true且devicePhotoBase64有数据，说明修改成功")
    print("• 前端页面应该优先显示设备返回的Base64照片")
    print("• 如果没有设备照片，会回退到HTTP链接方式")

if __name__ == "__main__":
    main() 