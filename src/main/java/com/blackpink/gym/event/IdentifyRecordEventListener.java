package com.blackpink.gym.event;

import com.blackpink.gym.dto.MqttMessage;
import com.blackpink.gym.service.MqttPersonManagementService;
import com.blackpink.gym.service.MqttService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 识别记录事件监听器
 * 处理识别记录推送事件，包含增强的并发控制机制
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IdentifyRecordEventListener {
    
    private final MqttPersonManagementService mqttPersonManagementService;
    private final MqttService mqttService;
    private final ObjectMapper objectMapper;
    
    // 并发控制机制
    private final Set<String> processingMessages = ConcurrentHashMap.newKeySet();
    private final Semaphore concurrencyLimiter = new Semaphore(10); // 最多同时处理10个消息
    private final AtomicInteger activeProcessingCount = new AtomicInteger(0);
    private final AtomicInteger totalProcessedCount = new AtomicInteger(0);
    private final AtomicInteger duplicateCount = new AtomicInteger(0);
    
    /**
     * 处理识别记录推送事件
     * 包含消息去重和并发控制
     */
    @Async
    @EventListener
    public void handleIdentifyRecordEvent(IdentifyRecordEvent event) {
        String messageId = event.getMessageId();
        String deviceSN = event.getDevice().getSerialNumber();
        String personId = event.getRecord().getPersonId();
        
        log.info("接收识别记录事件: 设备={}, 人员ID={}, 消息ID={}", deviceSN, personId, messageId);
        
        // 消息去重检查
        if (!isMessageProcessable(messageId)) {
            duplicateCount.incrementAndGet();
            log.info("消息正在处理中或已处理，跳过: 消息ID={}, 设备={}", messageId, deviceSN);
            return;
        }
        
        // 并发控制
        try {
            concurrencyLimiter.acquire();
            activeProcessingCount.incrementAndGet();
            
            log.info("开始处理识别记录: 设备={}, 人员ID={}, 当前活跃处理数={}", 
                deviceSN, personId, activeProcessingCount.get());
            
            // 处理识别记录
            MqttMessage response = mqttPersonManagementService.handleIdentifyRecordPush(
                event.getDevice(), event.getRecord());
            
            // 发送响应回设备
            String responseTopic = event.getTopic().replace("/upload", "/response").replace("/event", "/response");
            String responseJson = objectMapper.writeValueAsString(response);
            
            boolean sent = mqttService.publishMessage(event.getDevice(), responseTopic, responseJson);
            if (sent) {
                log.info("识别记录响应已发送: 设备={}, 消息ID={}", deviceSN, messageId);
            } else {
                log.error("识别记录响应发送失败: 设备={}, 消息ID={}", deviceSN, messageId);
            }
            
            totalProcessedCount.incrementAndGet();
            
        } catch (InterruptedException e) {
            log.warn("等待处理许可被中断: 消息ID={}", messageId);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("处理识别记录事件失败: 设备={}, 消息ID={}, 错误={}", 
                deviceSN, messageId, e.getMessage(), e);
        } finally {
            // 清理处理状态
            processingMessages.remove(messageId);
            activeProcessingCount.decrementAndGet();
            concurrencyLimiter.release();
            
            log.debug("完成识别记录处理: 消息ID={}, 剩余活跃处理数={}", 
                messageId, activeProcessingCount.get());
        }
    }
    
    /**
     * 检查消息是否可以处理（去重检查）
     * @param messageId 消息ID
     * @return true如果可以处理，false如果重复
     */
    private boolean isMessageProcessable(String messageId) {
        if (messageId == null || messageId.trim().isEmpty()) {
            log.warn("消息ID为空，无法进行去重检查");
            return true; // 允许处理，但记录警告
        }
        
        // 使用原子操作检查并添加消息ID
        return processingMessages.add(messageId);
    }
    
    /**
     * 获取处理统计信息
     * @return 包含处理统计的字符串
     */
    public String getProcessingStats() {
        return String.format(
            "事件监听器统计 - 总处理数: %d, 重复数: %d, 当前活跃: %d, 可用许可: %d",
            totalProcessedCount.get(),
            duplicateCount.get(),
            activeProcessingCount.get(),
            concurrencyLimiter.availablePermits()
        );
    }
    
    /**
     * 重置统计计数器
     */
    public void resetStats() {
        totalProcessedCount.set(0);
        duplicateCount.set(0);
        processingMessages.clear();
        log.info("事件监听器统计已重置");
    }
} 