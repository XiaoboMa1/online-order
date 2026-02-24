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

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sparkshop.service.extend.stock.impl.ComOrderStockStrategy;
import sparkshop.service.extend.stock.impl.SeckillOrderStockStrategy;

/**
 * 库存策略提供者
 */
@Slf4j
@Component
public class StockProvider {

    @Autowired
    private ComOrderStockStrategy comOrderStockStrategy;
    
    @Autowired
    private SeckillOrderStockStrategy seckillOrderStockStrategy;

    /**
     * 根据订单类型获取策略
     * @param type 订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单
     * @return 库存策略实例
     */
    public StockStrategy getStrategy(Integer type) {
        // 订单类型 1:普通订单 2:拼团订单 3:秒杀订单 4:砍价订单
        return switch (type) {
            // 普通订单
            case 1 -> comOrderStockStrategy;
            // 秒杀订单
            case 3 -> seckillOrderStockStrategy;
            default -> throw new IllegalArgumentException("不支持的订单类型: " + type);
        };
    }
}