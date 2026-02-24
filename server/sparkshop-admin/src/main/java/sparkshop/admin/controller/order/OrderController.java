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
import org.springframework.web.bind.annotation.RestController;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.order.IOrderService;
import sparkshop.service.vo.admin.order.DoExpressVo;
import sparkshop.service.vo.admin.order.ExpressInfoVo;
import sparkshop.service.vo.admin.order.OrderDetailDataVo;
import sparkshop.service.vo.admin.order.OrderQueryVo;
import sparkshop.service.vo.admin.order.OrderStatusChangeVo;
import sparkshop.service.vo.admin.order.OrderVo;

import java.util.List;

@RestController
@RequestMapping("admin/order")
@Tag(name = "订单管理")
public class OrderController {

    @Autowired
    IOrderService iOrderService;

    @GetMapping("/index")
    @Operation(summary="获取订单列表")
    public AjaxResult<PageResult<OrderVo>> index(OrderQueryVo queryVo) {

        return AjaxResult.success(iOrderService.getOrderList(queryVo));
    }

    @GetMapping("/detail")
    @Operation(summary="获取订单列表")
    public AjaxResult<OrderDetailDataVo> detail(Integer id) {

        return AjaxResult.success(iOrderService.getOrderDetail(id));
    }

    @GetMapping("/log")
    @Operation(summary="状态变更日志")
    public AjaxResult<List<OrderStatusChangeVo>> log(Integer id) {

        return AjaxResult.success(iOrderService.getOrderStatusLog(id));
    }

    @GetMapping("/exportPage")
    @Operation(summary="获取导出分页")
    public AjaxResult<Object> getExcelPage(OrderQueryVo queryVo) {

        return AjaxResult.success(iOrderService.getExcelPage(queryVo));
    }

    @GetMapping("/export")
    @Operation(summary="导出订单")
    public AjaxResult<List<List<String>>> export(OrderQueryVo queryVo) {

        return AjaxResult.success(iOrderService.exportOrder(queryVo));
    }

    @GetMapping("/express")
    @Operation(summary = "获取发货信息")
    public AjaxResult<ExpressInfoVo> getExpressInfo(Integer id) {

        return AjaxResult.success(iOrderService.getExpressInfo(id));
    }

    @PostMapping("/doExpress")
    @Operation(summary = "处理发货")
    public AjaxResult<Object> doExpress(@RequestBody DoExpressVo doExpressVo) {
        
        iOrderService.doExpress(doExpressVo);
        return AjaxResult.success();
    }
}
