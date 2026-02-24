// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.order;

import sparkshop.common.core.PageResult;
import sparkshop.service.vo.front.order.*;
import sparkshop.service.vo.front.user.UserSimpleDataVo;

public interface IUserOrderService {

    /**
     * 获取当前登录用户信息
     * @return 用户信息
     */
    UserSimpleDataVo getCurrentUserInfo();

    /**
     * 获取用户订单列表
     * @param param 请求参数
     * @return 订单列表
     */
    PageResult<UserOrderListResponseVo> getUserOrderList(UserOrderListRequestVo param);

    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @return 订单详情
     */
    UserOrderDetailResponseVo getOrderDetail(Integer orderId);

    /**
     * 取消订单
     * @param orderId 订单ID
     * @return 操作结果
     */
    Boolean orderCancel(Integer orderId);

    /**
     * 去支付
     * @param param 支付参数
     * @return 支付信息
     */
    Object goPay(UserOrderGoPayRequestVo param);

    /**
     * 确认收货
     * @param orderId 订单ID
     */
    void doReceived(Integer orderId);

    /**
     * 评价订单
     * @param param 评价参数
     */
    void doAppraise(UserOrderAppraiseRequestVo param);

    /**
     * 获取商品评论
     * @param orderId 订单ID
     * @param orderDetailId 订单详情ID
     * @return 评论信息
     */
    UserOrderAppraiseResponseVo getAppraise(Integer orderId, Integer orderDetailId);

    /**
     * 获取物流信息
     * @param orderId 订单ID
     * @return 物流信息
     */
    UserOrderExpressResponseVo getExpressInfo(Integer orderId);
}