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
import sparkshop.service.entity.website.WebsiteSlider;
import sparkshop.service.intefaces.front.index.IIndexService;
import sparkshop.service.vo.front.index.*;

import java.util.List;

@RestController
@RequestMapping("api/index")
@Tag(name = "首页接口")
public class IndexController {

    @Autowired
    IIndexService indexService;

    @GetMapping("/index")
    @Operation(summary = "获取首页数据")
    public AjaxResult<IndexDataVo> index() {

        return AjaxResult.success(indexService.getIndexData());
    }

    @GetMapping("/getSlider")
    @Operation(summary = "首页幻灯")
    public AjaxResult<List<WebsiteSlider>> slider(Integer position) {

        return AjaxResult.success(indexService.getSlider(position));
    }

    @GetMapping("/getGoodsList")
    @Operation(summary = "首页商品列表")
    public AjaxResult<List<GoodsListVo>> goodsList(GoodsListQueryVo queryVo) {

        return AjaxResult.success(indexService.getGoodsList(queryVo));
    }

    @GetMapping("/getCouponList")
    @Operation(summary = "首页优惠券")
    public AjaxResult<List<CouponListVo>> getCouponList() {

        return AjaxResult.success(indexService.getCouponList());
    }

    @GetMapping("/getArticleList")
    @Operation(summary = "获取文章列表")
    public AjaxResult<List<ArticleListVo>> getArticleList(Integer cateId, Integer num) {

        return AjaxResult.success(indexService.getArticleList(cateId, num));
    }

    @GetMapping("/getSeckillHomeData")
    @Operation(summary = "获取秒杀首页数据")
    public AjaxResult<SeckillHomeDataVo> getSeckillHomeData() {

        return AjaxResult.success(indexService.getSeckillHomeData());
    }

    @GetMapping("/marketingConfig")
    @Operation(summary = "商城配置数据")
    public AjaxResult<IndexConfVo> marketingConfig(Integer goodsId) {

        return AjaxResult.success(indexService.getMarketingConfig(goodsId));
    }

    @PostMapping("/search")
    @Operation(summary = "搜索商品")
    public AjaxResult<SearchResultVo> search(@RequestBody SearchQueryVo queryVo) {

        return AjaxResult.success(indexService.searchGoods(queryVo));
    }
}
