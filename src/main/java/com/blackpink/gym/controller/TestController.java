package com.blackpink.gym.controller;

import com.blackpink.gym.common.Result;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * 用于验证系统基本功能
 */
@RestController
@RequestMapping("/test")
@CrossOrigin(origins = "*")
public class TestController {

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("BlackPink 24H健身房管理系统运行正常！💪");
    }

    /**
     * 获取系统时间
     */
    @GetMapping("/time")
    public Result<Map<String, Object>> getTime() {
        Map<String, Object> data = new HashMap<>();
        data.put("currentTime", LocalDateTime.now());
        data.put("message", "当前系统时间");
        return Result.success(data);
    }

    /**
     * 测试POST请求
     */
    @PostMapping("/echo")
    public Result<Map<String, Object>> echo(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        response.put("received", request);
        response.put("timestamp", LocalDateTime.now());
        response.put("message", "数据回显成功");
        return Result.success(response);
    }

    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("Hello from TestController!");
    }

    @GetMapping("/device-config-test")
    public Result<String> deviceConfigTest() {
        return Result.success("Device config test endpoint works!");
    }
} 