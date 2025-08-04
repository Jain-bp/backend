package com.blackpink.gym.config;

import lombok.Data;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MQTT配置类
 */
@Configuration
@ConfigurationProperties(prefix = "mqtt")
@Data
public class MqttConfig {
    
    /**
     * MQTT服务器地址
     */
    private String server = "localhost";
    
    /**
     * MQTT端口
     */
    private Integer port = 1883;
    
    /**
     * MQTT用户名
     */
    private String username;
    
    /**
     * MQTT密码
     */
    private String password;
    
    /**
     * 客户端ID
     */
    private String clientId = "blackpink-gym-server";
    
    /**
     * 连接超时时间（秒）
     */
    private Integer connectionTimeout = 30;
    
    /**
     * 心跳间隔（秒）
     */
    private Integer keepAliveInterval = 60;
    
    /**
     * 是否自动重连
     */
    private Boolean automaticReconnect = true;
    
    /**
     * 是否清理会话
     */
    private Boolean cleanSession = true;
    
    /**
     * 创建MQTT连接选项
     */
    @Bean
    public MqttConnectOptions mqttConnectOptions() {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[]{getServerUrl()});
        options.setConnectionTimeout(connectionTimeout);
        options.setKeepAliveInterval(keepAliveInterval);
        options.setAutomaticReconnect(automaticReconnect);
        options.setCleanSession(cleanSession);
        
        if (username != null && !username.isEmpty()) {
            options.setUserName(username);
        }
        if (password != null && !password.isEmpty()) {
            options.setPassword(password.toCharArray());
        }
        
        return options;
    }
    
    /**
     * 创建MQTT客户端
     */
    @Bean
    public MqttClient mqttClient() throws MqttException {
        String serverUrl = getServerUrl();
        MqttClient client = new MqttClient(serverUrl, clientId, new MemoryPersistence());
        return client;
    }
    
    /**
     * 获取服务器URL
     */
    public String getServerUrl() {
        return "tcp://" + server + ":" + port;
    }
} 