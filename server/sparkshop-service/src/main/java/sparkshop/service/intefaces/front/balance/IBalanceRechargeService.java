// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.balance;

import sparkshop.service.vo.front.balance.BalanceRechargeRequestVo;
import sparkshop.service.vo.front.balance.BalanceRechargeResponseVo;

/**
 * 余额充值服务接口
 */
public interface IBalanceRechargeService {

    /**
     * 创建余额充值订单
     * @param requestVo 充值请求参数
     * @return 充值响应结果
     */
    Object createRechargeOrder(BalanceRechargeRequestVo requestVo);
}