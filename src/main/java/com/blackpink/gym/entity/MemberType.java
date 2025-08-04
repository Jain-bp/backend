package com.blackpink.gym.entity;

/**
 * 会员类型枚举
 * 优先级：私教 > 大客户(团包) > 限时 > 计时
 */
public enum MemberType {
    // 计时类型
    TIMING("TIMING", "计时", 4),
    
    // 限时类型
    TIMES("TIMES", "次卡", 3),
    MONTHLY("MONTHLY", "月卡", 3),
    QUARTERLY("QUARTERLY", "季卡", 3),
    YEARLY("YEARLY", "年卡", 3),
    
    // 大客户类型（团包概念）
    GROUP_PACKAGE("GROUP_PACKAGE", "大客户", 2),
    
    // 私教类型（最高优先级，独立私域服务）
    TRAINER("TRAINER", "私教", 1);

    private final String code;
    private final String description;
    private final int priority; // 数字越小优先级越高

    MemberType(String code, String description, int priority) {
        this.code = code;
        this.description = description;
        this.priority = priority;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    /**
     * 判断是否为限时类型
     */
    public boolean isLimitedTime() {
        return this == TIMES || this == MONTHLY || this == QUARTERLY || this == YEARLY;
    }

    /**
     * 判断是否为计时类型
     */
    public boolean isTiming() {
        return this == TIMING;
    }

    /**
     * 判断是否为大客户类型（团包）
     */
    public boolean isGroupPackage() {
        return this == GROUP_PACKAGE;
    }

    /**
     * 判断是否为私教类型
     */
    public boolean isTrainer() {
        return this == TRAINER;
    }

    public static MemberType fromCode(String code) {
        for (MemberType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 根据优先级获取最高优先级的会员类型
     */
    public static MemberType getHighestPriority(MemberType... types) {
        if (types == null || types.length == 0) {
            return TIMING; // 默认计时
        }
        
        MemberType highest = types[0];
        for (MemberType type : types) {
            if (type != null && type.priority < highest.priority) {
                highest = type;
            }
        }
        return highest;
    }
}