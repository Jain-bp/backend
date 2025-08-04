package com.blackpink.gym.event;

import com.blackpink.gym.dto.MqttIdentifyRecord;
import com.blackpink.gym.entity.AccessControlDevice;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 识别记录事件
 * 用于解耦MQTT服务和人员管理服务之间的循环依赖
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdentifyRecordEvent {
    
    /**
     * 设备信息
     */
    private AccessControlDevice device;
    
    /**
     * 识别记录
     */
    private MqttIdentifyRecord.PushIdentifyRecordRequest record;
    
    /**
     * MQTT主题
     */
    private String topic;
    
    /**
     * 消息ID
     */
    private String messageId;
} 