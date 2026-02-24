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

import sparkshop.service.vo.payment.PaymentCreateRequest;
import sparkshop.service.vo.payment.RefundRequest;

/**
 * 支付管理服务接口
 * 提供统一的支付服务入口
 */
public interface IPaymentManagerService {

    /**
     * 创建支付订单 - PC扫码支付
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 支付创建请求
     * @return 支付创建响应
     */
    String createPcQrOrder(Integer payType, PaymentCreateRequest request);

    /**
     * 创建支付订单 - H5支付
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 支付创建请求
     * @return 支付创建响应
     */
    String createH5Order(Integer payType, PaymentCreateRequest request);

    /**
     * 创建支付订单 - 小程序支付
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 支付创建请求
     * @return 支付创建响应
     */
    String createMiniProgramOrder(Integer payType, PaymentCreateRequest request);

    /**
     * 创建支付订单 - APP支付
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 支付创建请求
     * @return 支付创建响应
     */
    String createAppOrder(Integer payType, PaymentCreateRequest request);

    /**
     * 退款
     * @param payType 支付类型 1:微信 2:支付宝
     * @param request 退款请求
     * @return 退款响应
     */
    String refund(Integer payType, RefundRequest request);
}