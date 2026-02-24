// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.payment;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sparkshop.service.exception.PaymentException;
import sparkshop.service.extend.payment.impl.AlipayServiceImpl;
import sparkshop.service.extend.payment.impl.BalanceServiceImpl;
import sparkshop.service.extend.payment.impl.WechatPayServiceImpl;

/**
 * 支付服务工厂类
 * 根据支付类型获取对应的支付服务实现
 */
@Component
public class PaymentServiceFactory {

    @Autowired
    private AlipayServiceImpl alipayService;

    @Autowired
    private WechatPayServiceImpl wechatPayService;

    @Autowired
    private BalanceServiceImpl balanceService;

    /**
     * 支付类型枚举
     */
    @Getter
    public enum PaymentType {
        WECHAT(1, "微信支付"),
        ALIPAY(2, "支付宝支付"),
        BALANCE(3, "余额支付");

        private final Integer code;
        private final String description;

        PaymentType(Integer code, String description) {
            this.code = code;
            this.description = description;
        }

        /**
         * 根据代码获取支付类型
         */
        public static PaymentType getByCode(Integer code) {
            for (PaymentType type : values()) {
                if (type.getCode().equals(code)) {
                    return type;
                }
            }
            throw new PaymentException("PAYMENT_TYPE_NOT_FOUND", "不支持的支付类型: " + code);
        }
    }

    /**
     * 根据支付类型获取支付服务
     * @param payType 支付类型 1:微信 2:支付宝
     * @return 支付服务实例
     */
    public IPaymentService getPaymentService(Integer payType) {
        PaymentType paymentType = PaymentType.getByCode(payType);

        return switch (paymentType) {
            case WECHAT -> wechatPayService;
            case ALIPAY -> alipayService;
            case BALANCE -> balanceService;
            default -> throw new PaymentException("PAYMENT_SERVICE_NOT_FOUND", "未找到对应的支付服务: " + payType);
        };
    }

    /**
     * 获取微信支付服务
     * @return 微信支付服务实例
     */
    public IPaymentService getWechatPayService() {
        return wechatPayService;
    }

    /**
     * 获取支付宝支付服务
     * @return 支付宝支付服务实例
     */
    public IPaymentService getAlipayService() {
        return alipayService;
    }

    /**
     * 检查支付类型是否支持
     * @param payType 支付类型
     * @return 是否支持
     */
    public boolean isSupported(Integer payType) {
        try {
            PaymentType.getByCode(payType);
            return true;
        } catch (PaymentException e) {
            return false;
        }
    }

    /**
     * 获取所有支持的支付类型
     * @return 支付类型数组
     */
    public PaymentType[] getSupportedPaymentTypes() {
        return PaymentType.values();
    }
}