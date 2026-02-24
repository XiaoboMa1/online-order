// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.front.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.intefaces.front.balance.IBalanceRechargeService;
import sparkshop.service.vo.front.balance.BalanceRechargeRequestVo;

@RestController
@RequestMapping("api/balance")
@Tag(name = "余额充值接口")
public class BalanceController {

    @Autowired
    private IBalanceRechargeService balanceRechargeService;

    @Operation(summary = "创建余额充值订单")
    @PostMapping("recharge")
    public AjaxResult<Object> createRechargeOrder(@RequestBody BalanceRechargeRequestVo requestVo) {

        return AjaxResult.success(balanceRechargeService.createRechargeOrder(requestVo));
    }
}
