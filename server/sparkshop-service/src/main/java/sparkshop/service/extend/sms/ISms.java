// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.extend.sms;

import java.util.Map;

/**
 * 短信服务接口
 */
public interface ISms {

    /**
     * 发送短信
     * @param phoneNumbers 手机号码
     * @param templateCode 模板CODE
     * @param templateParam 模板参数
     * @return 发送结果
     */
    boolean sendSms(String phoneNumbers, String templateCode, Map<String, String> templateParam);
}
