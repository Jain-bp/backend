package com.blackpink.gym.websocket;

import com.blackpink.gym.service.MqttService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MQTT WebSocket处理器
 * 处理前端WebSocket连接和MQTT消息转发
 */
@Slf4j
@Component
public class MqttWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    @Lazy
    private MqttService mqttService;

    @Autowired
    private ObjectMapper objectMapper;

    // 存储WebSocket会话
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String sessionId = session.getId();
        sessions.put(sessionId, session);
        log.info("WebSocket连接建立: {}", sessionId);

        // 发送连接成功消息
        sendMessage(session, createResponse("connect", "success", "WebSocket连接成功"));
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String sessionId = session.getId();
        String payload = message.getPayload();
        
        log.info("收到WebSocket消息: sessionId={}, payload={}", sessionId, payload);

        try {
            // 解析消息
            Map<String, Object> messageData = objectMapper.readValue(payload, Map.class);
            String type = (String) messageData.get("type");

            switch (type) {
                case "subscribe":
                    handleSubscribe(session, messageData);
                    break;
                case "unsubscribe":
                    handleUnsubscribe(session, messageData);
                    break;
                case "publish":
                    handlePublish(session, messageData);
                    break;
                case "ping":
                    handlePing(session, messageData);
                    break;
                default:
                    log.warn("未知的消息类型: {}", type);
                    sendError(session, "未知的消息类型: " + type);
            }

        } catch (Exception e) {
            log.error("处理WebSocket消息失败: sessionId={}, error={}", sessionId, e.getMessage(), e);
            sendError(session, "消息处理失败: " + e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String sessionId = session.getId();
        sessions.remove(sessionId);
        log.info("WebSocket连接关闭: sessionId={}, status={}", sessionId, status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String sessionId = session.getId();
        log.error("WebSocket传输错误: sessionId={}, error={}", sessionId, exception.getMessage(), exception);
        sessions.remove(sessionId);
    }

    /**
     * 处理订阅请求
     */
    private void handleSubscribe(WebSocketSession session, Map<String, Object> messageData) {
        try {
            String topic = (String) messageData.get("topic");
            Integer qos = (Integer) messageData.get("qos");

            if (topic == null) {
                sendError(session, "订阅主题不能为空");
                return;
            }

            // 这里可以添加订阅逻辑，将WebSocket会话与MQTT主题关联
            log.info("WebSocket订阅主题: topic={}, qos={}", topic, qos);

            // 发送订阅确认
            sendMessage(session, createResponse("subscribe", "success", "订阅成功", Map.of("topic", topic)));

        } catch (Exception e) {
            log.error("处理订阅请求失败", e);
            sendError(session, "订阅失败: " + e.getMessage());
        }
    }

    /**
     * 处理取消订阅请求
     */
    private void handleUnsubscribe(WebSocketSession session, Map<String, Object> messageData) {
        try {
            String topic = (String) messageData.get("topic");

            if (topic == null) {
                sendError(session, "取消订阅主题不能为空");
                return;
            }

            // 这里可以添加取消订阅逻辑
            log.info("WebSocket取消订阅主题: topic={}", topic);

            // 发送取消订阅确认
            sendMessage(session, createResponse("unsubscribe", "success", "取消订阅成功", Map.of("topic", topic)));

        } catch (Exception e) {
            log.error("处理取消订阅请求失败", e);
            sendError(session, "取消订阅失败: " + e.getMessage());
        }
    }

    /**
     * 处理发布请求
     */
    private void handlePublish(WebSocketSession session, Map<String, Object> messageData) {
        try {
            String topic = (String) messageData.get("topic");
            Object payload = messageData.get("payload");
            Integer qos = (Integer) messageData.get("qos");
            Boolean retain = (Boolean) messageData.get("retain");

            if (topic == null || payload == null) {
                sendError(session, "发布主题和内容不能为空");
                return;
            }

            // 将payload转换为字符串
            String payloadStr = payload instanceof String ? (String) payload : objectMapper.writeValueAsString(payload);

            // 这里可以调用MQTT服务发布消息
            log.info("WebSocket发布消息: topic={}, payload={}, qos={}, retain={}", topic, payloadStr, qos, retain);

            // 发送发布确认
            sendMessage(session, createResponse("publish", "success", "发布成功", Map.of("topic", topic)));

        } catch (Exception e) {
            log.error("处理发布请求失败", e);
            sendError(session, "发布失败: " + e.getMessage());
        }
    }

    /**
     * 处理心跳请求
     */
    private void handlePing(WebSocketSession session, Map<String, Object> messageData) {
        try {
            // 发送pong响应
            sendMessage(session, createResponse("pong", "success", "心跳响应"));
        } catch (Exception e) {
            log.error("处理心跳请求失败", e);
        }
    }

    /**
     * 向所有连接的客户端广播MQTT消息
     */
    public void broadcastMqttMessage(String topic, Object payload) {
        Map<String, Object> message = Map.of(
            "type", "publish",
            "topic", topic,
            "payload", payload,
            "timestamp", System.currentTimeMillis()
        );

        String messageJson;
        try {
            messageJson = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            log.error("序列化MQTT消息失败", e);
            return;
        }

        TextMessage textMessage = new TextMessage(messageJson);
        sessions.values().forEach(session -> {
            try {
                if (session.isOpen()) {
                    session.sendMessage(textMessage);
                }
            } catch (IOException e) {
                log.error("发送MQTT消息到WebSocket失败: sessionId={}", session.getId(), e);
            }
        });
    }

    /**
     * 发送消息到指定会话
     */
    private void sendMessage(WebSocketSession session, Map<String, Object> message) {
        try {
            String messageJson = objectMapper.writeValueAsString(message);
            session.sendMessage(new TextMessage(messageJson));
        } catch (Exception e) {
            log.error("发送WebSocket消息失败: sessionId={}", session.getId(), e);
        }
    }

    /**
     * 发送错误消息
     */
    private void sendError(WebSocketSession session, String errorMessage) {
        sendMessage(session, createResponse("error", "error", errorMessage));
    }

    /**
     * 创建响应消息
     */
    private Map<String, Object> createResponse(String type, String status, String message) {
        return createResponse(type, status, message, null);
    }

    /**
     * 创建响应消息
     */
    private Map<String, Object> createResponse(String type, String status, String message, Map<String, Object> data) {
        Map<String, Object> response = Map.of(
            "type", type,
            "status", status,
            "message", message,
            "timestamp", System.currentTimeMillis()
        );

        if (data != null) {
            response = Map.of(
                "type", type,
                "status", status,
                "message", message,
                "timestamp", System.currentTimeMillis(),
                "data", data
            );
        }

        return response;
    }

    /**
     * 获取当前连接的会话数量
     */
    public int getSessionCount() {
        return sessions.size();
    }

    /**
     * 获取所有会话ID
     */
    public java.util.Set<String> getSessionIds() {
        return sessions.keySet();
    }
} 