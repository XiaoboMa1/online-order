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

import sparkshop.service.vo.front.order.*;

public interface IFrontOrderService {

    /**
     * 准备下单
     * @param param 订单参数
     * @return OrderIndexResponseVo
     */
    OrderIndexResponseVo prepareOrderParam(OrderIndexRequestVo param);

    /**
     * 试算订单
     * @param trailVo 试算参数
     * @return OrderTrailResponseVo
     */
    OrderTrailResponseVo doTrial(OrderTrailRequestVo trailVo);

    /**
     * 创建订单
     * @param trailVo 试算参数
     * @return OrderTrailResponseVo
     */
    Object createOrder(OrderTrailRequestVo trailVo);

    /**
     * 获取订单信息
     * @param orderNo 订单号
     * @return OrderInfoVo
     */
    OrderInfoVo getOrderInfo(String orderNo);

    /**
     * 获取支付配置
     * @return PayConfigVo
     */
    PayConfigVo getPayConf();
}