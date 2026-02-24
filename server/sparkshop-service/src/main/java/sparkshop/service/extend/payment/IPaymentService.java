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

import com.alipay.api.AlipayApiException;
import sparkshop.service.vo.payment.PaymentCreateRequest;
import sparkshop.service.vo.payment.RefundRequest;

/**
 * 支付服务接口
 * 支持支付宝和微信支付的创建订单和退款操作
 */
public interface IPaymentService {

    /**
     * 创建支付订单 - PC扫码支付
     * @param request 支付创建请求
     * @return 支付创建响应
     */
    String createPcQrOrder(PaymentCreateRequest request) throws Exception;

    /**
     * 创建支付订单 - H5支付
     * @param request 支付创建请求
     * @return 支付创建响应
     */
    String createH5Order(PaymentCreateRequest request) throws Exception;

    /**
     * 创建支付订单 - 小程序支付
     * @param request 支付创建请求
     * @return 支付创建响应
     */
    String createMiniProgramOrder(PaymentCreateRequest request) throws Exception;

    /**
     * 创建支付订单 - APP支付
     * @param request 支付创建请求
     * @return 支付创建响应
     */
    String createAppOrder(PaymentCreateRequest request) throws Exception;

    /**
     * 退款
     * @param request 退款请求
     * @return 退款响应
     */
    String refund(RefundRequest request) throws Exception;
}