// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.order.IRefundOrderService;
import sparkshop.service.vo.admin.order.RefundCheckVo;
import sparkshop.service.vo.admin.order.RefundOrderDetailVo;
import sparkshop.service.vo.admin.order.RefundOrderQueryVo;
import sparkshop.service.vo.admin.order.RefundOrderVo;

@RestController
@RequestMapping("admin/refund")
@Tag(name = "退款管理")
public class RefundOrderController {

    @Autowired
    private IRefundOrderService iRefundOrderService;

    @GetMapping("/index")
    @Operation(summary = "获取退款列表")
    public AjaxResult<PageResult<RefundOrderVo>> index(RefundOrderQueryVo queryVo) {

        return AjaxResult.success(iRefundOrderService.getRefundList(queryVo));
    }

    @GetMapping("/detail")
    @Operation(summary = "获取退款详情")
    public AjaxResult<RefundOrderDetailVo> detail(@RequestParam Integer id, @RequestParam Integer refund) {

        return AjaxResult.success(iRefundOrderService.getRefundDetail(id, refund));
    }

    @PostMapping("/checkRefundGoods")
    @Operation(summary = "退货审核")
    public AjaxResult<Object> checkRefundGoods(@RequestBody RefundCheckVo param) {

        iRefundOrderService.checkRefundGoods(param);
        return AjaxResult.success();
    }

    @PostMapping("/checkRefundMoney")
    @Operation(summary = "退款审核")
    public AjaxResult<Object> checkRefundMoney(@RequestBody RefundCheckVo param) {

        return AjaxResult.success(iRefundOrderService.checkRefundMoney(param));
    }
}
