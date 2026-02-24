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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.front.user.IBalanceLogService;
import sparkshop.service.vo.front.user.BalanceLogListRequestVo;
import sparkshop.service.vo.front.user.BalanceLogVo;
import sparkshop.service.vo.front.user.BalanceTotalInfoResponseVo;

@RestController
@RequestMapping("api/balanceLog")
@Tag(name = "余额记录接口")
public class BalanceLogController {

    @Autowired
    private IBalanceLogService balanceLogService;

    @GetMapping("/index")
    @Operation(summary = "余额记录")
    public AjaxResult<PageResult<BalanceLogVo>> index(BalanceLogListRequestVo requestVo ) {

        return AjaxResult.success(balanceLogService.getBalanceList(requestVo));
    }

    @GetMapping("/getTotalInfo")
    @Operation(summary = "获取基础信息")
    public AjaxResult<BalanceTotalInfoResponseVo> getTotalInfo() {
        
        return AjaxResult.success(balanceLogService.getTotalInfo());
    }
}
