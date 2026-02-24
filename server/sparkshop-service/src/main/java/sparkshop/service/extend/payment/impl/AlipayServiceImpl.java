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

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.AlipayTradePrecreateModel;
import com.alipay.api.domain.AlipayTradeRefundModel;
import com.alipay.api.domain.AlipayTradeWapPayModel;
import com.ijpay.alipay.AliPayApi;
import com.ijpay.alipay.AliPayApiConfig;
import com.ijpay.alipay.AliPayApiConfigKit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.service.extend.payment.IPaymentService;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.vo.payment.PaymentCreateRequest;
import sparkshop.service.vo.payment.RefundRequest;

import java.util.Map;

/**
 * 支付宝支付服务实现
 */
@Slf4j
@Service
public class AlipayServiceImpl implements IPaymentService {

    @Autowired
    private ConfigHelper configHelper;

    /**
     * 注入支付宝配置
     * @return AliPayApiConfig
     */
    public AliPayApiConfig getApiConfig() {
        Map<String, String> alipayConfig = configHelper.get("alipay");
        String appId = alipayConfig.get("alipay_app_id");
        
        try {

            return AliPayApiConfigKit.getApiConfig(appId);
        } catch (Exception ex) {
            AliPayApiConfig config = AliPayApiConfig.builder()
                    .setAppId(appId)
                    .setAliPayPublicKey(alipayConfig.get("alipay_public_key"))
                    .setPrivateKey(alipayConfig.get("alipay_private_key"))
                    .setCharset("UTF-8")
                    .setServiceUrl(alipayConfig.get("alipay_mode").equals("1") ?
                            "https://openapi.alipay.com/gateway.do" : "https://openapi-sandbox.dl.alipaydev.com/gateway.do")
                    .setSignType("RSA2")
                    .build();
            
            // 将配置设置到 AliPayApiConfigKit 中
            AliPayApiConfigKit.putApiConfig(config);
            return config;
        }
    }

    /**
     * 创建支付订单 - PC扫码支付
     */
    @Override
    public String createPcQrOrder(PaymentCreateRequest request) throws Exception {
        // 设置支付宝配置到当前线程
        AliPayApiConfig config = getApiConfig();
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(config);

        AlipayTradePrecreateModel model = new AlipayTradePrecreateModel();
        model.setSubject(request.getSubject());
        model.setTotalAmount(String.valueOf(request.getTotalAmount()));
        model.setOutTradeNo(request.getOutTradeNo());

        String resultStr = AliPayApi.tradePrecreatePayToResponse(model, request.getNotifyUrl()).getBody();
        JSONObject jsonObject = JSONObject.parseObject(resultStr);
        return jsonObject.getJSONObject("alipay_trade_precreate_response").getString("qr_code");
    }

    /**
     * 创建支付订单 - H5支付
     */
    @Override
    public String createH5Order(PaymentCreateRequest request) throws Exception {
        // 设置支付宝配置到当前线程
        AliPayApiConfig config = getApiConfig();
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(config);

        AlipayTradeWapPayModel model = new AlipayTradeWapPayModel();
        model.setSubject(request.getSubject());
        model.setTotalAmount(String.valueOf(request.getTotalAmount()));
        model.setOutTradeNo(request.getOutTradeNo());
        model.setProductCode("QUICK_WAP_PAY");

        return AliPayApi.wapPayStr(model, request.getReturnUrl(), request.getNotifyUrl());
    }

    /**
     * 创建支付订单 - 小程序支付
     */
    @Override
    public String createMiniProgramOrder(PaymentCreateRequest request) {
        // 支付宝小程序支付使用H5支付方式
        return "";
    }

    /**
     * 创建支付订单 - APP支付
     */
    @Override
    public String createAppOrder(PaymentCreateRequest request) throws Exception {
        // 设置支付宝配置到当前线程
        AliPayApiConfig config = getApiConfig();
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(config);

        AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
        model.setSubject(request.getSubject());
        model.setOutTradeNo(request.getOutTradeNo());
        model.setTotalAmount(String.valueOf(request.getTotalAmount()));
        model.setProductCode("QUICK_MSECURITY_PAY");

        return AliPayApi.appPayToResponse(model, request.getNotifyUrl()).getBody();
    }

    /**
     * 退款
     */
    @Override
    public String refund(RefundRequest request) throws Exception {
        // 设置支付宝配置到当前线程
        AliPayApiConfig config = getApiConfig();
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(config);

        AlipayTradeRefundModel model = new AlipayTradeRefundModel();
        model.setOutTradeNo(request.getOutTradeNo());
        model.setTradeNo(request.getOutRefundNo());
        model.setRefundAmount(String.valueOf(request.getRefundAmount()));
        model.setRefundReason("正常退款");
        return AliPayApi.tradeRefundToResponse(model).getBody();
    }
}