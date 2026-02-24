// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.express;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import sparkshop.service.extend.express.impl.AliyunExpress;

/**
 * 物流策略提供者
 */
@Component
public class ExpressProvider {

    @Autowired
    private AliyunExpress aliyunExpress;

    /**
     * 根据名称获取物流服务引擎
     * @param expressName String
     * @return IExpress
     */
    public IExpress getExpress(String expressName) {
        return switch (expressName) {
            case "aliyun" -> aliyunExpress;
            default -> aliyunExpress; // 默认使用阿里云物流
        };
    }
}