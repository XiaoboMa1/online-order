package sparkshop.admin.controller.coupon;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.coupon.ICouponService;
import sparkshop.service.validate.admin.coupon.CouponAddValidate;
import sparkshop.service.vo.admin.coupon.*;
import sparkshop.service.vo.admin.goods.GoodsCouponVo;

import java.util.List;

@RestController
@RequestMapping("admin/coupon")
@Tag(name = "优惠券管理")
public class CouponController {

    @Autowired
    ICouponService iCouponService;

    @GetMapping("/index")
    @Operation(summary = "获取优惠券列表")
    public AjaxResult<PageResult<CouponVo>> index(CouponQueryVo queryVo) {

        return AjaxResult.success(iCouponService.getCouponList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加优惠券")
    public AjaxResult<Object> add(@RequestBody @Valid CouponAddValidate validate) {

        iCouponService.addCoupon(validate);
        return AjaxResult.success();
    }

    @GetMapping("/add")
    @Operation(summary = "优惠券关联的商品")
    public AjaxResult<List<CouponGoodsVo>> goods(Integer id) {

        return AjaxResult.success(iCouponService.getCouponGoods(id));
    }

    @GetMapping("/detail")
    @Operation(summary = "获取商户优惠券列表")
    public AjaxResult<List<GoodsCouponVo>> detail(Integer id) {

        return AjaxResult.success(iCouponService.getCouponDetail(id));
    }

    @GetMapping("/close")
    @Operation(summary = "作废优惠券")
    public AjaxResult<Object> close(@RequestParam("id") Integer id) {

        iCouponService.closeCoupon(id);
        return AjaxResult.success();
    }

    @GetMapping("/log")
    @Operation(summary = "获取某个优惠券领取记录")
    public AjaxResult<PageResult<CouponReceiveLogVo>> log(CouponLogQueryVo queryVo) {

        return AjaxResult.success(iCouponService.getCouponReceiveLog(queryVo));
    }

    @GetMapping("/receiveLog")
    @Operation(summary = "优惠券总体领取记录")
    public AjaxResult<PageResult<CouponReceiveLogVo>> receiveLog(CouponReceiveLogQueryVo queryVo) {

        return AjaxResult.success(iCouponService.getReceiveLogs(queryVo));
    }
}
