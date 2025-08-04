package com.blackpink.gym.service;

import java.util.Map;

/**
 * 设备回调服务接口
 */
public interface DeviceCallbackService {

    /**
     * 处理人脸识别结果回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    Map<String, Object> processFaceRecognitionCallback(Map<String, Object> callbackData);

    /**
     * 处理进出场记录回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    Map<String, Object> processAccessRecordCallback(Map<String, Object> callbackData);

    /**
     * 处理设备状态回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    Map<String, Object> processDeviceStatusCallback(Map<String, Object> callbackData);

    /**
     * 处理设备报警回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    Map<String, Object> processDeviceAlarmCallback(Map<String, Object> callbackData);

    /**
     * 处理人员验证回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    Map<String, Object> processPersonVerificationCallback(Map<String, Object> callbackData);

    /**
     * 处理测试回调
     * 
     * @param testData 测试数据
     * @return 测试结果
     */
    Map<String, Object> processTestCallback(Map<String, Object> testData);

    /**
     * 获取回调统计信息
     * 
     * @return 回调统计信息
     */
    Map<String, Object> getCallbackStats();

    /**
     * 验证回调数据格式
     * 
     * @param callbackData 回调数据
     * @param callbackType 回调类型
     * @return 验证结果
     */
    boolean validateCallbackData(Map<String, Object> callbackData, String callbackType);

    /**
     * 记录回调日志
     * 
     * @param callbackType 回调类型
     * @param callbackData 回调数据
     * @param result 处理结果
     */
    void logCallback(String callbackType, Map<String, Object> callbackData, Map<String, Object> result);
} 