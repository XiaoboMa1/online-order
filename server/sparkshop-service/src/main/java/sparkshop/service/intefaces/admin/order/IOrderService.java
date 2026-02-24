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
import sparkshop.service.vo.admin.order.DoExpressVo;
import sparkshop.service.vo.admin.order.ExpressInfoVo;
import sparkshop.service.vo.admin.order.OrderDetailDataVo;
import sparkshop.service.vo.admin.order.OrderQueryVo;
import sparkshop.service.vo.admin.order.OrderStatusChangeVo;
import sparkshop.service.vo.admin.order.OrderVo;

import java.util.List;

public interface IOrderService {

    /**
     * 获取订单列表
     * @param queryVo OrderQueryVo
     * @return PageResult<OrderVo>
     */
    PageResult<OrderVo> getOrderList(OrderQueryVo queryVo);

    /**
     * 获取订单详情
     * @param id Integer
     * @return OrderDetailDataVo
     */
    OrderDetailDataVo getOrderDetail(Integer id);

    /**
     * 获取状态变更日志
     * @param id Integer
     * @return OrderStatusChangeVo
     */
    List<OrderStatusChangeVo> getOrderStatusLog(Integer id);

    /**
     * 导出订单
     * @param queryVo OrderQueryVo
     * @return List<String>
     */
    long getExcelPage(OrderQueryVo queryVo);

    /**
     * 导出订单
     * @param queryVo OrderQueryVo
     * @return List<String>
     */
    List<List<String>> exportOrder(OrderQueryVo queryVo);

    /**
     * 关闭订单
     * @param orderId Integer
     */
    void closeOrder(Integer orderId);

    /**
     * 获取发货信息
     * @param orderId Integer
     * @return ExpressInfoVo
     */
    ExpressInfoVo getExpressInfo(Integer orderId);

    /**
     * 处理发货
     * @param doExpressVo DoExpressVo
     */
    void doExpress(DoExpressVo doExpressVo);
}
