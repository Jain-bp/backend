package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.service.QRCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 二维码控制器
 */
@RestController
@RequestMapping("/qr-code")
@CrossOrigin(origins = "*")
public class QRCodeController {

    @Autowired
    private QRCodeService qrCodeService;

    /**
     * 生成设备进出二维码
     */
    @PostMapping("/generate-device-qr")
    public Result<Map<String, Object>> generateDeviceQR(@RequestBody Map<String, Object> request) {
        try {
            String deviceKey = (String) request.get("deviceKey");
            String deviceName = (String) request.get("deviceName");
            
            if (deviceKey == null || deviceKey.isEmpty()) {
                return Result.error("设备标识不能为空");
            }
            
            Map<String, Object> result = qrCodeService.generateDeviceAccessQR(deviceKey, deviceName);
            return Result.success("生成成功", result);
        } catch (Exception e) {
            return Result.error("生成失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备二维码信息
     */
    @GetMapping("/device-qr/{deviceKey}")
    public Result<Map<String, Object>> getDeviceQR(@PathVariable String deviceKey) {
        try {
            Map<String, Object> result = qrCodeService.getDeviceQRInfo(deviceKey);
            return Result.success("获取成功", result);
        } catch (Exception e) {
            return Result.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 刷新设备二维码
     */
    @PutMapping("/refresh-device-qr/{deviceKey}")
    public Result<Map<String, Object>> refreshDeviceQR(@PathVariable String deviceKey) {
        try {
            Map<String, Object> result = qrCodeService.refreshDeviceQR(deviceKey);
            return Result.success("刷新成功", result);
        } catch (Exception e) {
            return Result.error("刷新失败: " + e.getMessage());
        }
    }
} 