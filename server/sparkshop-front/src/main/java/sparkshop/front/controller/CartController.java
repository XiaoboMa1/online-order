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
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.front.cart.ICartService;
import sparkshop.service.vo.common.ComQueryVo;
import sparkshop.service.vo.front.cart.AddCartRequestVo;
import sparkshop.service.vo.front.cart.AddCartResponseVo;
import sparkshop.service.vo.front.cart.CartListResponseVo;

@RestController
@RequestMapping("api/cart")
@Tag(name = "购物车接口")
public class CartController {

    @Autowired
    private ICartService cartService;

    @GetMapping("/cartNum")
    @Operation(summary = "获取购物车数量")
    public AjaxResult<Long> detail() {

        return AjaxResult.success(cartService.getCartNum());
    }

    @PostMapping("/add")
    @Operation(summary = "添加商品到购物车")
    public AjaxResult<AddCartResponseVo> addCart(@Valid @RequestBody AddCartRequestVo requestVo) {

        AddCartResponseVo responseVo = cartService.addCart(requestVo);
        return AjaxResult.success("添加成功", responseVo);
    }

    @GetMapping("/list")
    @Operation(summary = "获取购物车列表")
    public AjaxResult<PageResult<CartListResponseVo.CartItemVo>> list(ComQueryVo queryVo) {

        return AjaxResult.success(cartService.getCartList(queryVo));
    }
}
