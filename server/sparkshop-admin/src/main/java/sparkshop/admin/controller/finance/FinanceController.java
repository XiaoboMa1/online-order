// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.finance;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.finance.IFinanceService;
import sparkshop.service.vo.admin.user.UserBalanceRechargeQueryVo;
import sparkshop.service.vo.admin.user.UserBalanceRechargeVo;

@RestController
@RequestMapping("admin/financeLog")
@Tag(name = "财务管理")
public class FinanceController {

    @Autowired
    IFinanceService iFinanceService;

    @GetMapping("/index")
    @Operation(summary = "余额充值记录")
    public AjaxResult<PageResult<UserBalanceRechargeVo>> index(UserBalanceRechargeQueryVo queryVo) {

        return AjaxResult.success(iFinanceService.getUserBalanceRechargeLog(queryVo));
    }
}