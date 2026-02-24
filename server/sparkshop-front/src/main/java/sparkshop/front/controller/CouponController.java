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
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.front.coupon.IFrontCouponService;
import sparkshop.service.vo.front.coupon.*;

import java.util.List;

@RestController
@RequestMapping("api/coupon")
@Tag(name = "优惠券接口")
public class CouponController {

    @Autowired
    private IFrontCouponService couponService;

    @GetMapping("/getCanReceiveList")
    @Operation(summary = "获取商品可领取优惠券")
    public AjaxResult<List<GoodsCouponResponseVo>> getCanReceiveList(
            @Parameter(description = "商品ID") @RequestParam Integer goodsId) {

        return AjaxResult.success(couponService.getCanReceiveList(goodsId));
    }

    @PostMapping("/getMyValidCoupon")
    @Operation(summary = "获取我的可用优惠券")
    public AjaxResult<List<MyValidCouponResponseVo>> getMyValidCoupon(
            @Parameter(description = "请求参数") @RequestBody MyValidCouponRequestVo requestVo) {

        return AjaxResult.success(couponService.getMyValidCoupon(requestVo));
    }

    @PostMapping("/receive")
    @Operation(summary = "用户领取优惠券")
    public AjaxResult<Object> receive(@RequestBody ReceiveCouponVo receiveCouponVo) {

        couponService.receive(receiveCouponVo.getId());
        return AjaxResult.success();
    }

    @GetMapping("/list")
    @Operation(summary = "获取全部可领取的优惠券列表")
    public AjaxResult<PageResult<GoodsCouponResponseVo>> list(CouponListRequestVo requestVo) {

        return AjaxResult.success(couponService.getCouponList(requestVo));
    }

    @GetMapping("/myCouponList")
    @Operation(summary = "获取我的优惠券列表")
    public AjaxResult<PageResult<MyCouponListResponseVo>> getMyCouponList(MyCouponListRequestVo requestVo) {

        return AjaxResult.success(couponService.getMyCouponList(requestVo));
    }
}
