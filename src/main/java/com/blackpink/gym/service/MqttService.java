package com.blackpink.gym.service;

import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.entity.AccessControlDevice;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * MQTT服务接口
 */
public interface MqttService {
    
    /**
     * 连接MQTT服务器
     */
    void connect();
    
    /**
     * 断开MQTT连接
     */
    void disconnect();
    
    /**
     * 发布消息到设备
     * 
     * @param device 设备信息
     * @param topic 主题
     * @param message 消息内容
     * @return 是否发送成功
     */
    boolean publishMessage(AccessControlDevice device, String topic, String message);
    
    /**
     * 发布消息到设备（异步）
     * 
     * @param device 设备信息
     * @param topic 主题
     * @param message 消息内容
     * @return 异步结果
     */
    CompletableFuture<Boolean> publishMessageAsync(AccessControlDevice device, String topic, String message);
    
    /**
     * 订阅主题
     * 
     * @param topic 主题
     * @param qos QoS级别
     */
    void subscribe(String topic, int qos);
    
    /**
     * 取消订阅主题
     * 
     * @param topic 主题
     */
    void unsubscribe(String topic);
    
    /**
     * 发送设备上线响应
     * 
     * @param device 设备信息
     * @param requestMessage 请求消息
     * @return 响应消息
     */
    MqttMessage sendOnlineResponse(AccessControlDevice device, MqttMessage requestMessage);
    
    /**
     * 发送人员注册请求
     * 
     * @param device 设备信息
     * @param personData 人员数据
     * @return 响应消息
     */
    MqttMessage sendPersonRegisterRequest(AccessControlDevice device, Map<String, Object> personData);
    
    /**
     * 发送人员更新请求
     * 
     * @param device 设备信息
     * @param personData 人员数据
     * @return 响应消息
     */
    MqttMessage sendPersonUpdateRequest(AccessControlDevice device, Map<String, Object> personData);
    
    /**
     * 发送人员删除请求
     * 
     * @param device 设备信息
     * @param personId 人员ID
     * @return 响应消息
     */
    MqttMessage sendPersonDeleteRequest(AccessControlDevice device, String personId);
    
    /**
     * 发送设备激活请求
     * 
     * @param device 设备信息
     * @param password 设备密码
     * @return 响应消息
     */
    MqttMessage sendActivationRequest(AccessControlDevice device, String password);
    
    /**
     * 检查设备是否在线
     * 
     * @param device 设备信息
     * @return 是否在线
     */
    boolean isDeviceOnline(AccessControlDevice device);
    
    /**
     * 获取MQTT消息处理统计信息
     * 
     * @return 统计信息
     */
    Map<String, Object> getMessageProcessingStats();
    
    /**
     * 重置MQTT消息处理统计和缓存
     */
    void resetMessageProcessingStats();
    
    /**
     * 手动触发过期消息清理
     */
    void scheduledCleanupExpiredMessages();
} 