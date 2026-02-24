// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 支付配置类
 */
@Data
@Component
@ConfigurationProperties(prefix = "payment")
public class PaymentConfig {

    /**
     * 支付宝配置
     */
    private AlipayConfig alipay;

    /**
     * 微信配置
     */
    private WechatConfig wechat;

    @Data
    public static class AlipayConfig {
        /**
         * 应用ID
         */
        private String appId;

        /**
         * 商户私钥
         */
        private String privateKey;

        /**
         * 支付宝公钥
         */
        private String publicKey;

        /**
         * 网关地址
         */
        private String gatewayUrl;

        /**
         * 签名方式
         */
        private String signType = "RSA2";

        /**
         * 字符编码
         */
        private String charset = "UTF-8";

        /**
         * 格式
         */
        private String format = "json";

        /**
         * 是否沙箱环境
         */
        private Boolean sandbox = false;

        /**
         * 支付成功回调地址
         */
        private String notifyUrl;

        /**
         * 支付成功跳转地址
         */
        private String returnUrl;

        /**
         * 退款成功回调地址
         */
        private String refundNotifyUrl;
    }

    @Data
    public static class WechatConfig {
        /**
         * 应用ID
         */
        private String appId;

        /**
         * 商户号
         */
        private String mchId;

        /**
         * API密钥
         */
        private String apiKey;

        /**
         * API证书路径
         */
        private String certPath;

        /**
         * API证书密钥路径
         */
        private String keyPath;

        /**
         * API证书序列号
         */
        private String merchantSerialNumber;

        /**
         * 微信支付平台证书路径
         */
        private String platformCertPath;

        /**
         * 微信支付V3地址
         */
        private String domain = "api.mch.weixin.qq.com";

        /**
         * 支付成功回调地址
         */
        private String notifyUrl;

        /**
         * 支付成功跳转地址
         */
        private String returnUrl;

        /**
         * 退款成功回调地址
         */
        private String refundNotifyUrl;

        /**
         * 小程序配置
         */
        private MiniProgramConfig miniProgram;

        /**
         * APP配置
         */
        private AppConfig app;

        @Data
        public static class MiniProgramConfig {
            /**
             * 小程序AppID
             */
            private String appId;

            /**
             * 小程序AppSecret
             */
            private String appSecret;
        }

        @Data
        public static class AppConfig {
            /**
             * APP的AppID
             */
            private String appId;

            /**
             * APP的AppSecret
             */
            private String appSecret;
        }
    }
}