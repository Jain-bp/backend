package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备进出方向配置实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("device_direction_config")
public class DeviceDirectionConfig {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备方向：ENTRY-仅进场，EXIT-仅出场，BOTH-进出场
     */
    private Direction direction;

    /**
     * 设备位置描述
     */
    private String location;

    /**
     * 优先级（数字越大优先级越高）
     */
    private Integer priority;

    /**
     * 是否启用：0-禁用，1-启用
     */
    private Boolean enabled;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 设备方向枚举
     */
    public enum Direction {
        ENTRY("仅进场"),
        EXIT("仅出场"),
        BOTH("进出场");

        private final String description;

        Direction(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
} 