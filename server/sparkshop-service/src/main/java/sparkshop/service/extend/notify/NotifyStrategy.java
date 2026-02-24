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

import cn.hutool.json.JSONObject;

/**
 * 支付通知策略接口
 */
public interface NotifyStrategy {
    
    /**
     * 处理订单支付回调
     * @param data 支付回调数据
     * @param way 支付方式 1:微信 2:支付宝
     * @return 处理结果
     */
    boolean dealOrder(JSONObject data, Integer way);
}