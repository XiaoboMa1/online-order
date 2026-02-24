// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.notify;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sparkshop.service.extend.notify.impl.BalanceNotifyStrategyImpl;
import sparkshop.service.extend.notify.impl.OrderNotifyStrategyImpl;

/**
 * 支付通知策略提供者
 */
@Slf4j
@Component
public class NotifyProvider {

    @Autowired
    private OrderNotifyStrategyImpl orderNotifyStrategyImpl;
    
    @Autowired
    private BalanceNotifyStrategyImpl balanceNotifyStrategyImpl;

    /**
     * 根据业务编码获取策略
     * @param businessCode 业务编码
     * @return 支付通知策略实例
     */
    public NotifyStrategy getStrategy(String businessCode) {
        // 根据业务编码判断订单类型
        // 普通订单以P开头，余额充值订单以B开头
        if (businessCode.startsWith("P")) {
            return orderNotifyStrategyImpl;
        }
        
        // 余额充值订单
        if (businessCode.startsWith("B")) {
            return balanceNotifyStrategyImpl;
        }
        
        // 默认返回普通订单策略
        return orderNotifyStrategyImpl;
    }
}