// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.helper;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付工具类
 * 提供支付相关的公共方法
 */
@Component
public class PaymentUtils {

    /**
     * 获取支付方式映射
     * @return 支付方式映射
     */
    public Map<String, Integer> getPayTypeMap() {
        Map<String, Integer> payTypeMap = new HashMap<>();
        payTypeMap.put("wechat_pay", 1);
        payTypeMap.put("alipay", 2);
        payTypeMap.put("balance", 3);
        return payTypeMap;
    }

    /**
     * 根据支付方式ID获取支付方式名称
     * @param payTypeMap 支付方式映射
     * @param payWay 支付方式ID
     * @return 支付方式名称
     */
    public String getPayWayName(Map<String, Integer> payTypeMap, Integer payWay) {
        for (Map.Entry<String, Integer> entry : payTypeMap.entrySet()) {
            if (entry.getValue().equals(payWay)) {
                return entry.getKey();
            }
        }
        return "wechat_pay"; // 默认微信支付
    }

    /**
     * 获取异步通知地址
     * @param domain 域名
     * @return 异步通知地址映射
     */
    public Map<String, String> getNotifyUrlMap(String domain) {
        Map<String, String> notifyUrlMap = new HashMap<>();
        notifyUrlMap.put("wechat_pay", domain + "/api/notify/wechat");
        notifyUrlMap.put("alipay", domain + "/api/notify/alipay");
        return notifyUrlMap;
    }
}