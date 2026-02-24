// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.service.intefaces.front.user;

import sparkshop.common.core.PageResult;
import sparkshop.service.vo.front.user.BalanceLogListRequestVo;
import sparkshop.service.vo.front.user.BalanceLogVo;
import sparkshop.service.vo.front.user.BalanceTotalInfoResponseVo;

/**
 * 余额记录服务接口
 */
public interface IBalanceLogService {

    /**
     * 获取余额记录列表
     * @param param 查询参数
     * @return 余额记录列表
     */
    PageResult<BalanceLogVo> getBalanceList(BalanceLogListRequestVo param);

    /**
     * 获取余额统计信息
     * @return 余额统计信息
     */
    BalanceTotalInfoResponseVo getTotalInfo();
}