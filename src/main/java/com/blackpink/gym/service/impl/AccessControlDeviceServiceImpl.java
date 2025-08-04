package com.blackpink.gym.service.impl;

import com.blackpink.gym.entity.AccessControlDevice;
import com.blackpink.gym.entity.Member;
import com.blackpink.gym.dto.DevicePersonRequest;
import com.blackpink.gym.dto.DevicePersonResponse;
import com.blackpink.gym.dto.DevicePersonDeleteRequest;
import com.blackpink.gym.dto.DevicePasswordRequest;
import com.blackpink.gym.dto.DeviceApiResponse;
import com.blackpink.gym.common.Result;
import com.blackpink.gym.mapper.AccessControlDeviceMapper;
import com.blackpink.gym.mapper.MemberMapper;
import com.blackpink.gym.service.AccessControlDeviceService;
import com.blackpink.gym.utils.DeviceApiUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 闸机设备服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccessControlDeviceServiceImpl extends ServiceImpl<AccessControlDeviceMapper, AccessControlDevice> 
        implements AccessControlDeviceService {

    private final MemberMapper memberMapper;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<AccessControlDevice> getDeviceList(String deviceName, String deviceIp, Integer status) {
        LambdaQueryWrapper<AccessControlDevice> queryWrapper = new LambdaQueryWrapper<>();
        
        // 添加搜索条件
        if (deviceName != null && !deviceName.trim().isEmpty()) {
            queryWrapper.like(AccessControlDevice::getDeviceName, deviceName.trim());
        }
        if (deviceIp != null && !deviceIp.trim().isEmpty()) {
            queryWrapper.like(AccessControlDevice::getDeviceIp, deviceIp.trim());
        }
        if (status != null) {
            queryWrapper.eq(AccessControlDevice::getStatus, status);
        }
        
        // 按照ID降序排列
        queryWrapper.orderByDesc(AccessControlDevice::getId);
        
        return list(queryWrapper);
    }

    @Override
    public DevicePersonResponse registerPersonToDevice(Long deviceId, DevicePersonRequest request) {
        try {
            AccessControlDevice device = getById(deviceId);
            if (device == null || device.getEnabled() != 1) {
                log.error("设备不存在或未启用: {}", deviceId);
                return createErrorResponse("设备不存在或未启用");
            }

            String url = String.format("http://%s:%d/person/create", 
                    device.getDeviceIp(), device.getDevicePort());
            
            // 设置设备密码
            request.setPass(device.getDevicePassword());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", request.getPass());
            formData.add("person", convertPersonToJson(request.getPerson()));
            
            if (request.getFace1() != null) {
                formData.add("face1", convertFaceToJson(request.getFace1()));
            }
            if (request.getFace2() != null) {
                formData.add("face2", convertFaceToJson(request.getFace2()));
            }
            if (request.getFace3() != null) {
                formData.add("face3", convertFaceToJson(request.getFace3()));
            }
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            ResponseEntity<DevicePersonResponse> response = restTemplate.postForEntity(
                    url, requestEntity, DevicePersonResponse.class);
            
            if (response.getBody() != null && response.getBody().getSuccess()) {
                log.info("人员注册成功，设备ID: {}, 人员ID: {}", deviceId, request.getPerson().getId());
                // 更新设备最后心跳时间
                updateDeviceHeartbeat(deviceId);
            }
            
            return response.getBody();
            
        } catch (Exception e) {
            log.error("人员注册失败，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return createErrorResponse("人员注册失败: " + e.getMessage());
        }
    }

    @Override
    public DevicePersonResponse deletePersonFromDevice(Long deviceId, DevicePersonDeleteRequest request) {
        try {
            AccessControlDevice device = getById(deviceId);
            if (device == null || device.getEnabled() != 1) {
                log.error("设备不存在或未启用: {}", deviceId);
                return createErrorResponse("设备不存在或未启用");
            }

            String url = String.format("http://%s:%d/person/delete", 
                    device.getDeviceIp(), device.getDevicePort());
            
            // 设置设备密码
            request.setPass(device.getDevicePassword());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", request.getPass());
            formData.add("id", request.getId());
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            ResponseEntity<DevicePersonResponse> response = restTemplate.postForEntity(
                    url, requestEntity, DevicePersonResponse.class);
            
            if (response.getBody() != null && response.getBody().getSuccess()) {
                log.info("人员删除成功，设备ID: {}, 人员ID: {}", deviceId, request.getId());
                // 更新设备最后心跳时间
                updateDeviceHeartbeat(deviceId);
            }
            
            return response.getBody();
            
        } catch (Exception e) {
            log.error("人员删除失败，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return createErrorResponse("人员删除失败: " + e.getMessage());
        }
    }

    @Override
    public boolean syncMemberToAllDevices(Long memberId, String faceBase64) {
        try {
            // 获取会员信息
            Member member = memberMapper.selectById(memberId);
            if (member == null) {
                log.error("会员不存在: {}", memberId);
                return false;
            }
            
            // 获取所有启用的设备
            List<AccessControlDevice> devices = getEnabledDevices();
            if (devices.isEmpty()) {
                log.warn("没有启用的设备");
                return true; // 没有设备也算成功
            }
            
            boolean allSuccess = true;
            
            for (AccessControlDevice device : devices) {
                try {
                    // 构建注册请求
                    DevicePersonRequest request = buildMemberRequest(member, faceBase64);
                    
                    // 向设备注册人员
                    DevicePersonResponse response = registerPersonToDevice(device.getId(), request);
                    
                    if (response == null || !response.getSuccess()) {
                        log.error("会员同步失败，设备: {}, 会员: {}, 错误: {}", 
                                device.getDeviceName(), member.getName(),
                                response != null ? response.getMsg() : "未知错误");
                        allSuccess = false;
                    } else {
                        log.info("会员同步成功，设备: {}, 会员: {}", device.getDeviceName(), member.getName());
                    }
                    
                } catch (Exception e) {
                    log.error("会员同步异常，设备: {}, 会员: {}, 错误: {}", 
                            device.getDeviceName(), member.getName(), e.getMessage(), e);
                    allSuccess = false;
                }
            }
            
            return allSuccess;
            
        } catch (Exception e) {
            log.error("会员同步失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean deleteMemberFromAllDevices(Long memberId) {
        try {
            // 获取所有启用的设备
            List<AccessControlDevice> devices = getEnabledDevices();
            if (devices.isEmpty()) {
                log.warn("没有启用的设备");
                return true;
            }
            
            boolean allSuccess = true;
            String personId = String.valueOf(memberId);
            
            for (AccessControlDevice device : devices) {
                try {
                    // 构建删除请求
                    DevicePersonDeleteRequest request = new DevicePersonDeleteRequest();
                    request.setId(personId);
                    
                    // 从设备删除人员
                    DevicePersonResponse response = deletePersonFromDevice(device.getId(), request);
                    
                    if (response == null || !response.getSuccess()) {
                        log.error("会员删除失败，设备: {}, 会员ID: {}, 错误: {}", 
                                device.getDeviceName(), memberId,
                                response != null ? response.getMsg() : "未知错误");
                        allSuccess = false;
                    } else {
                        log.info("会员删除成功，设备: {}, 会员ID: {}", device.getDeviceName(), memberId);
                    }
                    
                } catch (Exception e) {
                    log.error("会员删除异常，设备: {}, 会员ID: {}, 错误: {}", 
                            device.getDeviceName(), memberId, e.getMessage(), e);
                    allSuccess = false;
                }
            }
            
            return allSuccess;
            
        } catch (Exception e) {
            log.error("会员删除失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean testDeviceConnection(Long deviceId) {
        try {
            AccessControlDevice device = getById(deviceId);
            if (device == null) {
                return false;
            }
            
            String url = String.format("http://%s:%d/system/info", 
                    device.getDeviceIp(), device.getDevicePort());
            
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            
            boolean connected = response.getStatusCode() == HttpStatus.OK;
            
            // 更新设备状态
            device.setStatus(connected ? 1 : 0);
            if (connected) {
                device.setLastHeartbeat(LocalDateTime.now());
            }
            updateById(device);
            
            return connected;
            
        } catch (Exception e) {
            log.error("设备连接测试失败，设备ID: {}, 错误: {}", deviceId, e.getMessage());
            
            // 更新设备为离线状态
            AccessControlDevice device = getById(deviceId);
            if (device != null) {
                device.setStatus(0);
                updateById(device);
            }
            
            return false;
        }
    }

    @Override
    public List<AccessControlDevice> getEnabledDevices() {
        return list(new LambdaQueryWrapper<AccessControlDevice>()
                .eq(AccessControlDevice::getEnabled, 1)
                .eq(AccessControlDevice::getDeleted, 0));
    }

    @Override
    public boolean deviceHeartbeat(Long deviceId) {
        return updateDeviceHeartbeat(deviceId);
    }

    @Override
    public boolean openDoor(Long deviceId, Integer type, String content) {
        try {
            AccessControlDevice device = getById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return false;
            }
            
            if (device.getEnabled() != 1) {
                log.error("设备未启用: {}", deviceId);
                return false;
            }
            
            String url = String.format("http://%s:%d/device/openDoorControl", 
                    device.getDeviceIp(), device.getDevicePort());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", device.getDevicePassword());
            formData.add("type", String.valueOf(type != null ? type : 1));
            formData.add("content", content != null ? content : "");
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            
            boolean success = response.getStatusCode() == HttpStatus.OK;
            
            if (success) {
                log.info("开门指令发送成功，设备ID: {}, 设备名称: {}", deviceId, device.getDeviceName());
            } else {
                log.error("开门指令发送失败，设备ID: {}, 响应码: {}", deviceId, response.getStatusCode());
            }
            
            return success;
            
        } catch (Exception e) {
            log.error("开门指令发送异常，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * 构建会员注册请求
     */
    private DevicePersonRequest buildMemberRequest(Member member, String faceBase64) {
        DevicePersonRequest request = new DevicePersonRequest();
        
        DevicePersonRequest.PersonInfo person = new DevicePersonRequest.PersonInfo();
        // 统一使用memberId作为设备的personId
        person.setId(String.valueOf(member.getId()));
        person.setName(member.getName());
        person.setIdcardNum(member.getMemberNumber());
        person.setPhone(member.getPhone());
        person.setTag("健身房会员");
        
        // 设置验证权限，默认开启人脸验证
        person.setFacePermission(2); // 开启人脸验证
        person.setIdCardPermission(2); // 开启刷卡验证
        person.setRole(0); // 长期人员
        
        request.setPerson(person);
        
        // 如果有人脸图片，添加到face1
        if (faceBase64 != null && !faceBase64.isEmpty()) {
            DevicePersonRequest.FaceInfo face1 = new DevicePersonRequest.FaceInfo();
            // 统一使用memberId作为faceId
            face1.setFaceId(String.valueOf(member.getId()));
            face1.setBase64(faceBase64);
            face1.setIsEasyWay(false); // 严格检测
            request.setFace1(face1);
        }
        
        return request;
    }

    /**
     * 将Person对象转换为JSON字符串
     */
    private String convertPersonToJson(DevicePersonRequest.PersonInfo person) {
        // 这里简化处理，实际应该使用JSON库
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":\"").append(person.getId()).append("\",");
        json.append("\"name\":\"").append(person.getName()).append("\",");
        json.append("\"idcardNum\":\"").append(person.getIdcardNum() != null ? person.getIdcardNum() : "").append("\",");
        json.append("\"phone\":\"").append(person.getPhone() != null ? person.getPhone() : "").append("\",");
        json.append("\"tag\":\"").append(person.getTag() != null ? person.getTag() : "").append("\",");
        json.append("\"facePermission\":").append(person.getFacePermission()).append(",");
        json.append("\"idCardPermission\":").append(person.getIdCardPermission()).append(",");
        json.append("\"role\":").append(person.getRole());
        json.append("}");
        return json.toString();
    }

    /**
     * 将Face对象转换为JSON字符串
     */
    private String convertFaceToJson(DevicePersonRequest.FaceInfo face) {
        StringBuilder json = new StringBuilder("{");
        json.append("\"faceId\":\"").append(face.getFaceId()).append("\",");
        if (face.getUrl() != null) {
            json.append("\"url\":\"").append(face.getUrl()).append("\",");
        }
        if (face.getBase64() != null) {
            json.append("\"base64\":\"").append(face.getBase64()).append("\",");
        }
        json.append("\"isEasyWay\":").append(face.getIsEasyWay());
        json.append("}");
        return json.toString();
    }

    /**
     * 更新设备心跳时间
     */
    private boolean updateDeviceHeartbeat(Long deviceId) {
        try {
            AccessControlDevice device = getById(deviceId);
            if (device != null) {
                device.setLastHeartbeat(LocalDateTime.now());
                device.setStatus(1); // 设置为在线
                return updateById(device);
            }
            return false;
        } catch (Exception e) {
            log.error("更新设备心跳失败，设备ID: {}, 错误: {}", deviceId, e.getMessage());
            return false;
        }
    }

    /**
     * 创建错误响应
     */
    private DevicePersonResponse createErrorResponse(String message) {
        DevicePersonResponse response = new DevicePersonResponse();
        response.setCode("ERROR");
        response.setMsg(message);
        response.setResult(0);
        response.setSuccess(false);
        return response;
    }

    @Override
    public Result<String> changeDevicePassword(Long deviceId, DevicePasswordRequest passwordRequest) {
        try {
            AccessControlDevice device = getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            if (device.getEnabled() != 1) {
                return Result.error("设备未启用");
            }
            
            // 验证密码是否一致
            if (!passwordRequest.isPasswordMatch()) {
                return Result.error("新密码与确认密码不一致");
            }
            
            // 验证原密码
            if (!device.getDevicePassword().equals(passwordRequest.getOldPassword())) {
                return Result.error("原密码错误");
            }
            
            String url = String.format("http://%s:%d/device/password", 
                    device.getDeviceIp(), device.getDevicePort());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", passwordRequest.getOldPassword());
            formData.add("newPass", passwordRequest.getNewPassword());
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                // 更新数据库中的设备密码
                device.setDevicePassword(passwordRequest.getNewPassword());
                updateById(device);
                
                log.info("设备密码修改成功，设备ID: {}", deviceId);
                // 更新设备心跳时间
                updateDeviceHeartbeat(deviceId);
                return Result.success("设备密码修改成功");
            } else {
                log.error("设备密码修改失败，设备ID: {}, 响应码: {}", deviceId, response.getStatusCode());
                return Result.error("设备密码修改失败");
            }
            
        } catch (Exception e) {
            log.error("设备密码修改异常，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return Result.error("设备密码修改异常: " + e.getMessage());
        }
    }

    @Override
    public Result<String> rebootDevice(Long deviceId) {
        try {
            AccessControlDevice device = getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            if (device.getEnabled() != 1) {
                return Result.error("设备未启用");
            }
            
            String url = String.format("http://%s:%d/device/reboot", 
                    device.getDeviceIp(), device.getDevicePort());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", device.getDevicePassword());
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("设备重启指令发送成功，设备ID: {}", deviceId);
                // 设置设备为离线状态，等待重启后重新上线
                device.setStatus(0);
                updateById(device);
                return Result.success("设备重启指令发送成功");
            } else {
                log.error("设备重启指令发送失败，设备ID: {}, 响应码: {}", deviceId, response.getStatusCode());
                return Result.error("设备重启指令发送失败");
            }
            
        } catch (Exception e) {
            log.error("设备重启指令发送异常，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return Result.error("设备重启指令发送异常: " + e.getMessage());
        }
    }

    @Override
    public Result<String> resetDeviceToFactory(Long deviceId) {
        try {
            AccessControlDevice device = getById(deviceId);
            if (device == null) {
                return Result.error("设备不存在");
            }
            
            if (device.getEnabled() != 1) {
                return Result.error("设备未启用");
            }
            
            String url = String.format("http://%s:%d/device/factory-reset", 
                    device.getDeviceIp(), device.getDevicePort());
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            
            // 构建form-data请求体
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("pass", device.getDevicePassword());
            
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                log.info("设备恢复出厂设置指令发送成功，设备ID: {}", deviceId);
                // 恢复出厂设置后，设备密码会重置为默认密码
                device.setDevicePassword("123456"); // 默认密码
                device.setStatus(0); // 设置为离线状态
                updateById(device);
                return Result.success("设备恢复出厂设置指令发送成功");
            } else {
                log.error("设备恢复出厂设置指令发送失败，设备ID: {}, 响应码: {}", deviceId, response.getStatusCode());
                return Result.error("设备恢复出厂设置指令发送失败");
            }
            
        } catch (Exception e) {
            log.error("设备恢复出厂设置指令发送异常，设备ID: {}, 错误: {}", deviceId, e.getMessage(), e);
            return Result.error("设备恢复出厂设置指令发送异常: " + e.getMessage());
        }
    }

    @Override
    public String getDeviceSerialNumber(Long deviceId) {
        try {
            AccessControlDevice device = getById(deviceId);
            if (device == null) {
                log.error("设备不存在: {}", deviceId);
                return null;
            }
            
            return getDeviceSerialNumberByIp(device.getDeviceIp(), device.getDevicePort(), device.getDevicePassword());
            
        } catch (Exception e) {
            log.error("获取设备序列号失败，设备ID: {}, 错误: {}", deviceId, e.getMessage());
            return null;
        }
    }

    @Override
    public String getDeviceSerialNumberByIp(String deviceIp, Integer devicePort, String devicePassword) {
        try {
            DeviceApiResponse response = DeviceApiUtils.postToDevice(
                deviceIp, devicePort, "/getDeviceKey", devicePassword, null);
            
            if (response.isSuccess() && response.getData() != null) {
                // 根据设备返回格式，data字段直接就是序列号字符串
                String serialNumber = response.getDataAsString();
                if (serialNumber != null && !serialNumber.trim().isEmpty()) {
                    log.info("获取设备序列号成功: {}", serialNumber);
                    return serialNumber;
                }
            }
            
            log.warn("获取设备序列号失败: {}", response.getErrorMessage());
            return null;
            
        } catch (Exception e) {
            log.error("获取设备序列号异常，设备: {}:{}, 错误: {}", deviceIp, devicePort, e.getMessage(), e);
            return null;
        }
    }
} 