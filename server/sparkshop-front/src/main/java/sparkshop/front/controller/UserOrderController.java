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
import sparkshop.service.intefaces.front.order.IUserOrderService;
import sparkshop.service.vo.front.order.*;

@RestController
@RequestMapping("api/userOrder")
@Tag(name = "用户订单接口")
public class UserOrderController {

    @Autowired
    private IUserOrderService userOrderService;

    @GetMapping("/index")
    @Operation(summary = "用户订单列表")
    public AjaxResult<PageResult<UserOrderListResponseVo>> index(UserOrderListRequestVo param) {

        return AjaxResult.success(userOrderService.getUserOrderList(param));
    }

    @GetMapping("/detail")
    @Operation(summary = "订单详情")
    public AjaxResult<UserOrderDetailResponseVo> detail(@RequestParam Integer id) {

        return AjaxResult.success(userOrderService.getOrderDetail(id));
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消订单")
    public AjaxResult<Boolean> cancel(@RequestBody UserOrderCancelRequestVo param) {

        return AjaxResult.success(userOrderService.orderCancel(param.getId()));
    }

    @PostMapping("/goPay")
    @Operation(summary = "去支付")
    public AjaxResult<Object> goPay(@RequestBody UserOrderGoPayRequestVo param) {

        return AjaxResult.success(userOrderService.goPay(param));
    }

    @GetMapping("/received")
    @Operation(summary = "确认收货")
    public AjaxResult<Object> received(@RequestParam Integer id) {

        userOrderService.doReceived(id);
        return AjaxResult.success();
    }

    @PostMapping("/appraise")
    @Operation(summary = "评价")
    public AjaxResult<Object> appraise(@RequestBody UserOrderAppraiseRequestVo param) {

        userOrderService.doAppraise(param);
        return AjaxResult.success();
    }

    @GetMapping("/appraise")
    @Operation(summary = "获取商品评论")
    public AjaxResult<UserOrderAppraiseResponseVo> getAppraise(@RequestParam Integer orderId,
                                                               @RequestParam Integer orderDetailId) {

        return AjaxResult.success(userOrderService.getAppraise(orderId, orderDetailId));
    }

    @GetMapping("/express")
    @Operation(summary = "物流信息")
    public AjaxResult<UserOrderExpressResponseVo> express(@RequestParam Integer id) {

        return AjaxResult.success(userOrderService.getExpressInfo(id));
    }
}
