// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.stock;

import sparkshop.service.entity.order.Order;

/**
 * 库存策略接口
 */
public interface StockStrategy {
    
    /**
     * 处理库存和销量
     * @param orderInfo 订单信息
     * @return 是否库存不足
     */
    boolean dealStockAndSales(Order orderInfo);
}