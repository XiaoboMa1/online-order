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

import jakarta.servlet.http.HttpServletRequest;

public interface INotifyService {

    /**
     * 微信支付回调
     * @param request HttpServletRequest
     */
    void wechatNotify(HttpServletRequest request) throws Exception;

    /**
     * 支付宝支付回调
     * @param request HttpServletRequest
     * @return String
     */
    String alipayNotify(HttpServletRequest request);
}
