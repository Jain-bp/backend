package com.blackpink.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户进出场记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("member_entry_exit_records")
public class MemberEntryExitRecord {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会员编号
     */
    private String memberNo;

    /**
     * 会员姓名
     */
    private String memberName;

    /**
     * 设备ID
     */
    private Long deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备序列号
     */
    private String deviceSerialNumber;

    /**
     * 设备IP地址
     */
    private String deviceIp;

    /**
     * 记录类型：ENTRY-进场，EXIT-出场
     */
    private RecordType recordType;

    /**
     * 识别方式：face, card, finger等
     */
    private String identifyType;

    /**
     * 识别结果：SUCCESS-成功，FAILED-失败，STRANGER-陌生人
     */
    private IdentifyResult identifyResult;

    /**
     * 时间段判断：WITHIN-时间段内，OUTSIDE-时间段外，UNKNOWN-未判断
     */
    private PassTimeType passTimeType;

    /**
     * 有效期判断：VALID-有效期内，INVALID-有效期外，UNKNOWN-未判断
     */
    private PermissionTimeType permissionTimeType;

    /**
     * 活体判断：SUCCESS-成功，FAILED-失败，UNKNOWN-未判断
     */
    private AliveType aliveType;

    /**
     * 口罩状态：WEARING-佩戴，NOT_WEARING-未佩戴，UNKNOWN-未检测
     */
    private MaskState maskState;

    /**
     * 体温
     */
    private BigDecimal temperature;

    /**
     * 现场照片路径
     */
    private String photoPath;

    /**
     * 记录时间（设备时间）
     */
    private LocalDateTime recordTime;

    /**
     * 完整的回调数据
     */
    private String callbackData;

    /**
     * 在场时长（分钟，仅EXIT记录有效）
     */
    private Integer durationMinutes;

    /**
     * 计费金额
     */
    private BigDecimal billingAmount;

    /**
     * 计费类型
     */
    private BillingType billingType;

    /**
     * 是否已处理计费：0-未处理，1-已处理
     */
    private Boolean processed;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 记录类型枚举
     */
    public enum RecordType {
        ENTRY("进场"),
        EXIT("出场");

        private final String description;

        RecordType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 识别结果枚举
     */
    public enum IdentifyResult {
        SUCCESS("成功"),
        FAILED("失败"),
        STRANGER("陌生人");

        private final String description;

        IdentifyResult(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 时间段判断枚举
     */
    public enum PassTimeType {
        WITHIN("时间段内"),
        OUTSIDE("时间段外"),
        UNKNOWN("未判断");

        private final String description;

        PassTimeType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 有效期判断枚举
     */
    public enum PermissionTimeType {
        VALID("有效期内"),
        INVALID("有效期外"),
        UNKNOWN("未判断");

        private final String description;

        PermissionTimeType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 活体判断枚举
     */
    public enum AliveType {
        SUCCESS("成功"),
        FAILED("失败"),
        UNKNOWN("未判断");

        private final String description;

        AliveType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 口罩状态枚举
     */
    public enum MaskState {
        WEARING("佩戴"),
        NOT_WEARING("未佩戴"),
        UNKNOWN("未检测");

        private final String description;

        MaskState(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 计费类型枚举
     */
    public enum BillingType {
        MINUTE("按分钟计费"),
        TIMES("按次计费"),
        MONTH("月卡"),
        YEAR("年卡"),
        FREE("免费");

        private final String description;

        BillingType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
} 