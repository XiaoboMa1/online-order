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

/**
 * 订单退款服务接口
 */
public interface IOrderRefundService {

    /**
     * 获取退款列表
     * @param param 请求参数
     * @return 退款列表
     */
    PageResult<OrderRefundListResponseVo> getRefundList(OrderRefundListRequestVo param);

    /**
     * 获取退款详情
     * @param refundId 退款ID
     * @return 退款详情
     */
    OrderRefundDetailResponseVo getRefundDetail(Integer refundId);

    /**
     * 退款试算
     * @param param 请求参数
     * @return 试算结果
     */
    OrderRefundTrailResponseVo refundTrail(OrderRefundTrailRequestVo param);

    /**
     * 申请退款
     * @param param 请求参数
     */
    void doRefundOrder(OrderRefundRequestVo param);

    /**
     * 取消退款
     * @param id 退款ID
     */
    void cancelRefund(Integer id);

    /**
     * 提交退货快递信息
     * @param param 请求参数
     */
    void doRefundExpress(OrderRefundExpressRequestVo param);
}