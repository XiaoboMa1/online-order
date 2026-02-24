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

import org.springframework.stereotype.Component;
import sparkshop.common.exception.BusinessException;
import sparkshop.service.vo.payment.PaymentCreateRequest;

@Component
public class PayByPlatform {

    /**
     * 根据支付平台选择支付
     * @param payProvider IPaymentService
     * @param platform String
     * @param payParam PaymentCreateRequest
     * @param payWay String
     * @return Object
     */
    public Object doPay(IPaymentService payProvider, String platform, PaymentCreateRequest payParam, String payWay) throws Exception {

        // 走余额支付
        if (payWay.equals("balance")) {
            return payProvider.createPcQrOrder(payParam);
        }

        // pc端支付
        if (platform.equals("pc")) {
            return payProvider.createPcQrOrder(payParam);
        }

        // 微信小程序支付
        if (platform.equals("miniapp") && payWay.equals("wechat_pay")) {
            return payProvider.createMiniProgramOrder(payParam);
        }

        // 小程序端支付
        if (platform.equals("h5")) {
            return payProvider.createH5Order(payParam);
        }

        // APP支付
        if (platform.equals("app")) {
            return payProvider.createAppOrder(payParam);
        }

        throw new BusinessException("无支付方式");
    }
}
