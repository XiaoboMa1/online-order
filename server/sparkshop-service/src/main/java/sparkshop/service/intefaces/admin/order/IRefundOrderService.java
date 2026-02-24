// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.order;

import sparkshop.common.core.PageResult;
import sparkshop.service.vo.admin.order.RefundCheckVo;
import sparkshop.service.vo.admin.order.RefundOrderDetailVo;
import sparkshop.service.vo.admin.order.RefundOrderQueryVo;
import sparkshop.service.vo.admin.order.RefundOrderVo;

import java.util.Map;

/**
 * 管理员退款服务接口
 */
public interface IRefundOrderService {

    /**
     * 获取退款列表
     * @param queryVo 查询参数
     * @return 退款列表
     */
    PageResult<RefundOrderVo> getRefundList(RefundOrderQueryVo queryVo);

    /**
     * 获取退款详情
     * @param orderId 订单ID
     * @param refundId 退款ID
     * @return 退款详情
     */
    RefundOrderDetailVo getRefundDetail(Integer orderId, Integer refundId);

    /**
     * 审核退货
     * @param param 审核参数
     */
    void checkRefundGoods(RefundCheckVo param);

    /**
     * 审核退款
     * @param param 审核参数
     * @return 审核结果
     */
    Map<String, Object> checkRefundMoney(RefundCheckVo param);
}