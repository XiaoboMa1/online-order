// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.payment.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.service.extend.payment.IPaymentManagerService;
import sparkshop.service.extend.payment.IPaymentService;
import sparkshop.service.extend.payment.PaymentServiceFactory;
import sparkshop.service.vo.payment.PaymentCreateRequest;
import sparkshop.service.vo.payment.RefundRequest;

/**
 * 支付管理服务实现
 * 提供统一的支付服务入口
 */
@Slf4j
@Service
public class PaymentManagerServiceImpl implements IPaymentManagerService {

    @Autowired
    private PaymentServiceFactory paymentServiceFactory;

    /**
     * pc端支付
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 支付创建请求
     * @return String
     */
    @Override
    public String createPcQrOrder(Integer payType, PaymentCreateRequest request) {
        try {

            IPaymentService paymentService = paymentServiceFactory.getPaymentService(payType);
            return paymentService.createPcQrOrder(request);
        } catch (Exception e) {
            log.error("创建PC扫码支付订单失败, payType: {}, outTradeNo: {}", payType, request.getOutTradeNo(), e);
            return "";
        }
    }

    /**
     * H5支付
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 支付创建请求
     * @return String
     */
    @Override
    public String createH5Order(Integer payType, PaymentCreateRequest request) {
        try {

            IPaymentService paymentService = paymentServiceFactory.getPaymentService(payType);
            return paymentService.createH5Order(request);
        } catch (Exception e) {
            log.error("创建H5支付订单失败, payType: {}, outTradeNo: {}", payType, request.getOutTradeNo(), e);
            return "";
        }
    }

    /**
     * 小程序支付
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 支付创建请求
     * @return String
     */
    @Override
    public String createMiniProgramOrder(Integer payType, PaymentCreateRequest request) {
        try {

            IPaymentService paymentService = paymentServiceFactory.getPaymentService(payType);
            return paymentService.createMiniProgramOrder(request);
        } catch (Exception e) {
            log.error("创建小程序支付订单失败, payType: {}, outTradeNo: {}", payType, request.getOutTradeNo(), e);
            return "";
        }
    }

    /**
     * APP支付
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 支付创建请求
     * @return String
     */
    @Override
    public String createAppOrder(Integer payType, PaymentCreateRequest request) {
        try {

            IPaymentService paymentService = paymentServiceFactory.getPaymentService(payType);
            return paymentService.createAppOrder(request);
        } catch (Exception e) {
            log.error("创建APP支付订单失败, payType: {}, outTradeNo: {}", payType, request.getOutTradeNo(), e);
            return "";
        }
    }

    /**
     * 退款
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 退款请求
     * @return String
     */
    @Override
    public String refund(Integer payType, RefundRequest request) {
        try {

            IPaymentService paymentService = paymentServiceFactory.getPaymentService(payType);
            return paymentService.refund(request);
        } catch (Exception e) {
            log.error("退款失败, payType: {}, outRefundNo: {}", payType, request.getOutRefundNo(), e);
            return "";
        }
    }
}