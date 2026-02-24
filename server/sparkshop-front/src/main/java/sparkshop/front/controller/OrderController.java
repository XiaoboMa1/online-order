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
import sparkshop.service.intefaces.front.order.IFrontOrderService;
import sparkshop.service.vo.front.order.*;

@RestController
@RequestMapping("api/order")
@Tag(name = "订单接口")
public class OrderController {

    @Autowired
    private IFrontOrderService orderService;

    @PostMapping("/index")
    @Operation(summary = "准备下单")
    public AjaxResult<OrderIndexResponseVo> index(@RequestBody OrderIndexRequestVo param) {

        return AjaxResult.success(orderService.prepareOrderParam(param));
    }

    @PostMapping("/trail")
    @Operation(summary = "试算订单")
    public AjaxResult<OrderTrailResponseVo> trail(@RequestBody OrderTrailRequestVo trailVo) {

        return AjaxResult.success(orderService.doTrial(trailVo));
    }

    @PostMapping("/create")
    @Operation(summary = "创建订单")
    public AjaxResult<Object> create(@RequestBody OrderTrailRequestVo trailVo) {

        return AjaxResult.success(orderService.createOrder(trailVo));
    }

    @GetMapping("/getOrderInfo")
    @Operation(summary = "获取订单信息")
    public AjaxResult<OrderInfoVo> getOrderInfo(@RequestParam String orderNo) {

        return AjaxResult.success(orderService.getOrderInfo(orderNo));
    }

    @GetMapping("/getPayConf")
    @Operation(summary = "获取支付配置")
    public AjaxResult<PayConfigVo> getPayConf() {

        return AjaxResult.success(orderService.getPayConf());
    }
}
