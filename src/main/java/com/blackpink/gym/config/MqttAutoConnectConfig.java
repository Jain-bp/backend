package com.blackpink.gym.config;

import com.blackpink.gym.service.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * MQTT自动连接配置
 * 应用程序启动完成后自动连接MQTT服务器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MqttAutoConnectConfig {
    
    @Lazy
    private final MqttService mqttService;
    
    /**
     * 应用程序启动完成后自动连接MQTT
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        try {
            log.info("应用程序启动完成，开始连接MQTT服务器...");
            mqttService.connect();
            log.info("MQTT服务器连接成功，开始监听设备消息");
        } catch (Exception e) {
            log.error("MQTT自动连接失败", e);
        }
    }
} 