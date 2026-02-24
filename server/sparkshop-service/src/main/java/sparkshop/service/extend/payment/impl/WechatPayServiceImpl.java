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

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ijpay.core.IJPayHttpResponse;
import com.ijpay.core.enums.AuthTypeEnum;
import com.ijpay.core.enums.RequestMethodEnum;
import com.ijpay.core.kit.PayKit;
import com.ijpay.core.kit.WxPayKit;
import com.ijpay.wxpay.WxPayApi;
import com.ijpay.wxpay.enums.WxDomainEnum;
import com.ijpay.wxpay.enums.v3.BasePayApiEnum;
import com.ijpay.wxpay.model.v3.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sparkshop.common.exception.BusinessException;
import sparkshop.service.helper.ConfigHelper;
import sparkshop.service.extend.payment.IPaymentService;
import sparkshop.service.vo.payment.PaymentCreateRequest;
import sparkshop.service.vo.payment.RefundRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.util.Map;

/**
 * 微信支付服务实现
 */
@Slf4j
@Service
public class WechatPayServiceImpl implements IPaymentService {

    private String serialNo;

    private final Map<String, String> payConfig;

    private final static int OK = 200;

    /**
     * 构造函数注入依赖
     */
    @Autowired
    public WechatPayServiceImpl(ConfigHelper configHelper) {
        this.payConfig = configHelper.get("wechat_pay");
    }

    /**
     * 创建支付订单 - PC扫码支付
     */
    @Override
    public String createPcQrOrder(PaymentCreateRequest request) throws Exception {
        UnifiedOrderModel unifiedOrderModel = buildBaseUnifiedOrderModel(request);
        log.info("统一下单参数 {}", JSONUtil.toJsonStr(unifiedOrderModel));

        IJPayHttpResponse response = callWxPayApi(
                BasePayApiEnum.NATIVE_PAY,
                unifiedOrderModel,
                request.getCertPath()
        );

        return handleApiResponse(response);
    }

    /**
     * 创建支付订单 - H5支付
     */
    @Override
    public String createH5Order(PaymentCreateRequest request) throws Exception {
        UnifiedOrderModel unifiedOrderModel = buildBaseUnifiedOrderModel(request)
                .setScene_info(
                        new SceneInfo()
                                .setPayer_client_ip(request.getClientIp())
                                .setH5_info(new H5Info().setType("Wap")));
        log.info("统一下单参数h5 {}", JSONUtil.toJsonStr(unifiedOrderModel));

        IJPayHttpResponse response = callWxPayApi(
                BasePayApiEnum.H5_PAY,
                unifiedOrderModel,
                request.getCertPath()
        );
        log.info("订单返回h5 {}", response.getStatus());
        
        String body = handleApiResponse(response);
        JSONObject jsonObject = JSONUtil.parseObj(body);
        return jsonObject.get("h5_url").toString() + "&redirect_url=" + URLEncoder.encode(request.getReturnUrl(), StandardCharsets.UTF_8);
    }

    /**
     * 创建支付订单 - 小程序支付
     */
    @Override
    public String createMiniProgramOrder(PaymentCreateRequest request) throws Exception {
        UnifiedOrderModel unifiedOrderModel = buildBaseUnifiedOrderModel(request)
                .setPayer(new Payer().setOpenid(request.getOpenid()));
        log.info("统一下单参数 {}", JSONUtil.toJsonStr(unifiedOrderModel));

        IJPayHttpResponse response = callWxPayApi(
                BasePayApiEnum.JS_API_PAY,
                unifiedOrderModel,
                request.getCertPath()
        );

        String body = handleApiResponse(response);
        JSONObject jsonObject = JSONUtil.parseObj(body);
        String prepayId = jsonObject.getStr("prepay_id");
        Map<String, String> map = WxPayKit.jsApiCreateSign(payConfig.get("wechat_pay_app_id"), prepayId,
                request.getCertPath() + "/" + payConfig.get("wechat_pay_pem"));
        log.info("唤起支付参数:{}", map);
        return JSONUtil.toJsonStr(map);
    }

    /**
     * 创建支付订单 - APP支付
     */
    @Override
    public String createAppOrder(PaymentCreateRequest request) throws Exception {
        UnifiedOrderModel unifiedOrderModel = buildBaseUnifiedOrderModel(request);
        log.info("统一下单参数 {}", JSONUtil.toJsonStr(unifiedOrderModel));

        IJPayHttpResponse response = callWxPayApi(
                BasePayApiEnum.APP_PAY,
                unifiedOrderModel,
                request.getCertPath()
        );

        String body = handleApiResponse(response);
        JSONObject jsonObject = JSONUtil.parseObj(body);
        String prepayId = jsonObject.getStr("prepay_id");
        Map<String, String> map = WxPayKit.appCreateSign(payConfig.get("app_id"), payConfig.get("wechat_pay_mchid"), prepayId,
                request.getCertPath() + "/" +payConfig.get("wechat_pay_pem"));
        return JSONUtil.toJsonStr(map);
    }

    /**
     * 退款
     */
    @Override
    public String refund(RefundRequest request) throws Exception {
        RefundModel refundModel = new RefundModel()
                .setOut_refund_no(request.getOutRefundNo())
                .setAmount(new RefundAmount().setTotal(yuanToFen(request.getPayPrice()))
                        .setRefund(yuanToFen(request.getRefundAmount())).setCurrency("CNY"))
                .setOut_trade_no(request.getOutTradeNo());
        log.info("退款参数 {}", JSONUtil.toJsonStr(refundModel));

        IJPayHttpResponse response = callWxPayApi(
                BasePayApiEnum.REFUND,
                refundModel,
                request.getCertPath()
        );

        return response.getBody();
    }

    /**
     * 金额转换：元转分
     */
    private Integer yuanToFen(BigDecimal yuan) {
        return yuan.multiply(new BigDecimal(100)).setScale(0, RoundingMode.UP).intValue();
    }

    /**
     * 金额转换：分转元
     */
    private BigDecimal fenToYuan(Integer fen) {
        return new BigDecimal(fen).divide(new BigDecimal(100), 2, RoundingMode.DOWN);
    }

    /**
     * 构建基础统一下单模型
     * @param request 支付创建请求
     * @return 统一下单模型
     */
    private UnifiedOrderModel buildBaseUnifiedOrderModel(PaymentCreateRequest request) {
        return new UnifiedOrderModel()
                .setAppid(payConfig.get("wechat_miniapp_id"))
                .setMchid(payConfig.get("wechat_pay_mchid"))
                .setDescription(request.getSubject())
                .setOut_trade_no(request.getOutTradeNo())
                .setNotify_url(request.getNotifyUrl())
                .setAmount(new Amount().setTotal(yuanToFen(request.getTotalAmount())));
    }

    /**
     * 调用微信支付API
     * @param apiEnum 支付API枚举
     * @param requestModel 请求模型
     * @param certPath 证书路径
     * @return API响应
     * @throws Exception 异常
     */
    private IJPayHttpResponse callWxPayApi(BasePayApiEnum apiEnum, Object requestModel, String certPath) throws Exception {
        return WxPayApi.v3(
                RequestMethodEnum.POST,
                WxDomainEnum.CHINA.toString(),
                apiEnum.toString(),
                payConfig.get("wechat_pay_mchid"),
                getSerialNumber(certPath),
                null,
                getKeyPath(certPath, payConfig.get("wechat_pay_pem")),
                JSONUtil.toJsonStr(requestModel),
                AuthTypeEnum.RSA.getCode()
        );
    }

    /**
     * 处理API响应
     * @param response API响应
     * @return 响应内容
     * @throws BusinessException 业务异常
     */
    private String handleApiResponse(IJPayHttpResponse response) throws BusinessException {
        if (response.getStatus() == OK) {
            return response.getBody();
        }
        throw new BusinessException(response.getBody());
    }

    private String getSerialNumber(String path) {
        if (StrUtil.isEmpty(serialNo)) {
            // 获取证书序列号
            X509Certificate certificate = PayKit.getCertificate(getKeyPath(path, payConfig.get("wechat_pay_cert")));
            if (null != certificate) {
                serialNo = certificate.getSerialNumber().toString(16).toUpperCase();
                // 提前两天检查证书是否有效
                boolean isValid = PayKit.checkCertificateIsValid(certificate, payConfig.get("wechat_pay_mchid"), -2);
                log.info("证书是否可用 {} 证书有效期为 {}", isValid, DateUtil.format(certificate.getNotAfter(), DatePattern.NORM_DATETIME_PATTERN));
            }
        }

        return serialNo;
    }

    /**
     * 获取证书路径，确保路径格式正确
     * @param certPath 基础路径
     * @param pemFile 证书文件名
     * @return 正确的证书路径
     */
    private String getKeyPath(String certPath, String pemFile) {
        // 处理路径分隔符，确保正确拼接
        String keyPath;
        if (certPath.endsWith("/") && pemFile.startsWith("/")) {
            // 两个都有斜杠，去掉一个
            keyPath = certPath + pemFile.substring(1);
        } else if (!certPath.endsWith("/") && !pemFile.startsWith("/")) {
            // 两个都没有斜杠，添加一个
            keyPath = certPath + "/" + pemFile;
        } else {
            // 正常情况，直接拼接
            keyPath = certPath + pemFile;
        }
        
        // 确保路径中只有一个斜杠
        if (keyPath.contains("//")) {
            keyPath = keyPath.replace("//", "/");
        }
        
        log.info("微信支付证书路径: {}", keyPath);
        return keyPath;
    }
}