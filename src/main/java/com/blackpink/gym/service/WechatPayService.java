package com.blackpink.gym.service;

import java.math.BigDecimal;

/**
 * 微信支付服务接口
 */
public interface WechatPayService {

    /**
     * 创建支付订单
     * 
     * @param memberNo 会员编号
     * @param orderNo 订单号
     * @param amount 支付金额
     * @param description 商品描述
     * @param body 商品详情
     * @return 微信订单号
     */
    String createPayOrder(String memberNo, String orderNo, BigDecimal amount, String description, String body);

    /**
     * 查询支付状态
     * 
     * @param orderNo 订单号
     * @return 支付状态
     */
    String queryPayStatus(String orderNo);

    /**
     * 处理支付回调
     * 
     * @param callbackData 回调数据
     * @return 处理结果
     */
    boolean handlePayCallback(String callbackData);

    /**
     * 取消支付订单
     * 
     * @param orderNo 订单号
     * @return 是否成功
     */
    boolean cancelPayOrder(String orderNo);

    /**
     * 申请退款
     * 
     * @param orderNo 订单号
     * @param refundAmount 退款金额
     * @param reason 退款原因
     * @return 退款单号
     */
    String refundOrder(String orderNo, BigDecimal refundAmount, String reason);
} 