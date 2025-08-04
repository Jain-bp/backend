package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.service.AccessControlDeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 设备网络配置控制器
 * 支持有线和无线网络配置
 */
@Slf4j
@RestController
@RequestMapping("/device-network")
@RequiredArgsConstructor
public class DeviceNetworkController {

    private final AccessControlDeviceService accessControlDeviceService;
    private final RestTemplate restTemplate;

    /**
     * 配置有线网络
     * @param deviceId 设备ID
     * @param request 网络配置请求
     * @return 配置结果
     */
    @PostMapping("/wired/{deviceId}")
    public Result<String> configureWiredNetwork(@PathVariable Long deviceId, @RequestBody Map<String, Object> request) {
        try {
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            if (device.getEnabled() != 1) {
                return Result.error("设备未启用");
            }
            
            // 构建设备API URL
            String deviceUrl = String.format("http://%s:%d/setNetInfo", 
                    device.getDeviceIp(), device.getDevicePort());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", device.getDevicePassword());
            
            // DHCP模式配置
            Integer isDHCPMod = (Integer) request.get("isDHCPMod");
            formData.add("isDHCPMod", String.valueOf(isDHCPMod));
            
            // 如果是静态IP配置（isDHCPMod = 2），添加其他参数
            if (isDHCPMod == 2) {
                String ip = (String) request.get("ip");
                String gateway = (String) request.get("gateway");
                String dns = (String) request.get("DNS");
                String subnetMask = (String) request.get("subnetMask");
                
                if (ip == null || ip.isEmpty()) {
                    return Result.error("静态IP配置时，IP地址不能为空");
                }
                if (gateway == null || gateway.isEmpty()) {
                    return Result.error("静态IP配置时，网关不能为空");
                }
                if (dns == null || dns.isEmpty()) {
                    return Result.error("静态IP配置时，DNS服务器不能为空");
                }
                
                formData.add("ip", ip);
                formData.add("gateway", gateway);
                formData.add("DNS", dns);
                if (subnetMask != null && !subnetMask.isEmpty()) {
                    formData.add("subnetMask", subnetMask);
                }
            }
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            // 调用设备API
            ResponseEntity<String> response = restTemplate.postForEntity(deviceUrl, requestEntity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("设备有线网络配置成功，设备ID: {}", deviceId);
                
                // 如果是静态IP配置，更新数据库中的设备IP
                if (isDHCPMod == 2) {
                    String newIp = (String) request.get("ip");
                    if (newIp != null && !newIp.equals(device.getDeviceIp())) {
                        device.setDeviceIp(newIp);
                        accessControlDeviceService.updateById(device);
                        log.info("更新设备IP地址: {} -> {}", device.getDeviceIp(), newIp);
                    }
                }
                
                return Result.success("有线网络配置成功", response.getBody());
            } else {
                log.error("设备有线网络配置失败，设备ID: {}, 响应码: {}", deviceId, response.getStatusCode());
                return Result.error("有线网络配置失败");
            }
            
        } catch (Exception e) {
            log.error("设备有线网络配置异常，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return Result.error("有线网络配置异常: " + e.getMessage());
        }
    }

    /**
     * 配置无线网络
     * @param deviceId 设备ID
     * @param request 无线网络配置请求
     * @return 配置结果
     */
    @PostMapping("/wireless/{deviceId}")
    public Result<String> configureWirelessNetwork(@PathVariable Long deviceId, @RequestBody Map<String, Object> request) {
        try {
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            if (device.getEnabled() != 1) {
                return Result.error("设备未启用");
            }
            
            // 构建设备API URL
            String deviceUrl = String.format("http://%s:%d/setWifi", 
                    device.getDeviceIp(), device.getDevicePort());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", device.getDevicePassword());
            
            // 构建WiFi配置JSON
            Map<String, Object> wifiMsg = (Map<String, Object>) request.get("wifiMsg");
            if (wifiMsg == null) {
                return Result.error("WiFi配置信息不能为空");
            }
            
            String ssid = (String) wifiMsg.get("ssId");
            String password = (String) wifiMsg.get("pwd");
            Boolean isDHCPMod = (Boolean) wifiMsg.get("isDHCPMod");
            
            if (ssid == null || ssid.isEmpty()) {
                return Result.error("WiFi名称(SSID)不能为空");
            }
            
            // 构建WiFi配置JSON字符串
            StringBuilder wifiJsonBuilder = new StringBuilder();
            wifiJsonBuilder.append("{");
            wifiJsonBuilder.append("\"ssId\":\"").append(ssid).append("\",");
            wifiJsonBuilder.append("\"pwd\":\"").append(password != null ? password : "").append("\",");
            wifiJsonBuilder.append("\"isDHCPMod\":").append(isDHCPMod != null ? isDHCPMod : true);
            
            // 如果是静态IP配置，添加IP配置参数
            if (isDHCPMod != null && !isDHCPMod) {
                String ip = (String) wifiMsg.get("ip");
                String gateway = (String) wifiMsg.get("gateway");
                String dns = (String) wifiMsg.get("dns");
                String subnetMask = (String) wifiMsg.get("subnetMask");
                
                if (ip == null || ip.isEmpty()) {
                    return Result.error("静态IP配置时，IP地址不能为空");
                }
                if (gateway == null || gateway.isEmpty()) {
                    return Result.error("静态IP配置时，网关不能为空");
                }
                if (dns == null || dns.isEmpty()) {
                    return Result.error("静态IP配置时，DNS服务器不能为空");
                }
                
                wifiJsonBuilder.append(",\"ip\":\"").append(ip).append("\"");
                wifiJsonBuilder.append(",\"gateway\":\"").append(gateway).append("\"");
                wifiJsonBuilder.append(",\"dns\":\"").append(dns).append("\"");
                if (subnetMask != null && !subnetMask.isEmpty()) {
                    wifiJsonBuilder.append(",\"subnetMask\":\"").append(subnetMask).append("\"");
                }
            }
            
            wifiJsonBuilder.append("}");
            
            formData.add("wifiMsg", wifiJsonBuilder.toString());
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            // 调用设备API
            ResponseEntity<String> response = restTemplate.postForEntity(deviceUrl, requestEntity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("设备无线网络配置成功，设备ID: {}", deviceId);
                return Result.success("无线网络配置成功", response.getBody());
            } else {
                log.error("设备无线网络配置失败，设备ID: {}, 响应码: {}", deviceId, response.getStatusCode());
                return Result.error("无线网络配置失败");
            }
            
        } catch (Exception e) {
            log.error("设备无线网络配置异常，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return Result.error("无线网络配置异常: " + e.getMessage());
        }
    }

    /**
     * 获取设备网络状态
     * @param deviceId 设备ID
     * @return 网络状态
     */
    @GetMapping("/status/{deviceId}")
    public Result<String> getNetworkStatus(@PathVariable Long deviceId) {
        try {
            // 获取设备信息
            AccessControlDevice device = accessControlDeviceService.getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            if (device.getEnabled() != 1) {
                return Result.error("设备未启用");
            }
            
            // 构建设备API URL (可以用系统信息接口获取网络状态)
            String deviceUrl = String.format("http://%s:%d/system/info", 
                    device.getDeviceIp(), device.getDevicePort());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建请求参数
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", device.getDevicePassword());
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            // 调用设备API
            ResponseEntity<String> response = restTemplate.postForEntity(deviceUrl, requestEntity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("获取设备网络状态成功，设备ID: {}", deviceId);
                return Result.success("获取网络状态成功", response.getBody());
            } else {
                log.error("获取设备网络状态失败，设备ID: {}, 响应码: {}", deviceId, response.getStatusCode());
                return Result.error("获取网络状态失败");
            }
            
        } catch (Exception e) {
            log.error("获取设备网络状态异常，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return Result.error("获取网络状态异常: " + e.getMessage());
        }
    }

    /**
     * 测试网络连接
     * @param deviceId 设备ID
     * @return 连接测试结果
     */
    @PostMapping("/test/{deviceId}")
    public Result<Boolean> testNetworkConnection(@PathVariable Long deviceId) {
        try {
            boolean connected = accessControlDeviceService.testDeviceConnection(deviceId);
            return Result.success(connected ? "网络连接正常" : "网络连接失败", connected);
        } catch (Exception e) {
            log.error("测试网络连接异常，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return Result.error("测试网络连接异常: " + e.getMessage());
        }
    }
} 