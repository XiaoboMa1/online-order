// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.admin.finance;

import sparkshop.common.core.PageResult;
import sparkshop.service.vo.admin.user.UserBalanceRechargeQueryVo;
import sparkshop.service.vo.admin.user.UserBalanceRechargeVo;

public interface IFinanceService {

    /**
     * 获取余额充值记录
     * @param queryVo UserBalanceRechargeQueryVo
     * @return PageResult<UserBalanceRechargeVo>
     */
    PageResult<UserBalanceRechargeVo> getUserBalanceRechargeLog(UserBalanceRechargeQueryVo queryVo);
}
