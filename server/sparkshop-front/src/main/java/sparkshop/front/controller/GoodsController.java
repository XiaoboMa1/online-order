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
import sparkshop.service.intefaces.front.index.IFrontGoodsService;
import sparkshop.service.vo.front.goods.*;

@RestController
@RequestMapping("api/goods")
@Tag(name = "商品接口")
public class GoodsController {

    @Autowired
    private IFrontGoodsService goodsService;

    @GetMapping("/detail")
    @Operation(summary = "商品详情")
    public AjaxResult<GoodsDetailResponseVo> detail(@Parameter(description = "商品ID") @RequestParam Integer id) {
        
        return AjaxResult.success(goodsService.getGoodsDetail(id));
    }

    @GetMapping("/goodsRuleDetail")
    @Operation(summary = "获取商品规格详情")
    public AjaxResult<GoodsRuleDetailResponseVo> goodsRuleDetail(
            @Parameter(description = "商品ID") @RequestParam Integer goodsId,
            @Parameter(description = "SKU") @RequestParam String sku) {

        return AjaxResult.success( goodsService.getGoodsRuleDetail(goodsId, sku));
    }

    @GetMapping("/getGoodsByCate")
    @Operation(summary = "获取分类下商品")
    public AjaxResult<PageResult<GoodsByCateItemVo>> getGoodsByCate(GoodsByCateQueryVo queryVo) {
        return AjaxResult.success(goodsService.getGoodsByCate(queryVo));
    }
}
