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
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.front.order.IOrderRefundService;
import sparkshop.service.vo.front.order.*;

@RestController
@RequestMapping("api/orderRefund")
@Tag(name = "订单退款接口")
public class OrderRefundController {

    @Autowired
    private IOrderRefundService orderRefundService;

    @GetMapping("/index")
    @Operation(summary = "售后订单列表")
    public AjaxResult<PageResult<OrderRefundListResponseVo>> index(OrderRefundListRequestVo param) {

        return AjaxResult.success(orderRefundService.getRefundList(param));
    }

    @PostMapping("/refundTrail")
    @Operation(summary = "退款试算")
    public AjaxResult<OrderRefundTrailResponseVo> refundTrail(@RequestBody OrderRefundTrailRequestVo param) {

        return AjaxResult.success(orderRefundService.refundTrail(param));
    }

    @PostMapping("/refund")
    @Operation(summary = "申请售后")
    public AjaxResult<Object> refund(@RequestBody OrderRefundRequestVo param) {

        orderRefundService.doRefundOrder(param);
        return AjaxResult.success();
    }

    @GetMapping("/getDetail")
    @Operation(summary = "订单详情")
    public AjaxResult<OrderRefundDetailResponseVo> getDetail(@RequestParam Integer refundId) {

        return AjaxResult.success(orderRefundService.getRefundDetail(refundId));
    }

    @PostMapping("/cancelRefund")
    @Operation(summary = "取消退款")
    public AjaxResult<Object> cancelRefund(@RequestBody OrderRefundCancelRequestVo param) {

        orderRefundService.cancelRefund(param.getId());
        return AjaxResult.success();
    }

    @PostMapping("/refundExpress")
    @Operation(summary = "快递信息查询")
    public AjaxResult<Object> refundExpress(@RequestBody OrderRefundExpressRequestVo param) {

        orderRefundService.doRefundExpress(param);
        return AjaxResult.success();
    }
}