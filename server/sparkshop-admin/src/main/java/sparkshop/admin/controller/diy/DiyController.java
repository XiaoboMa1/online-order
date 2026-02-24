// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.diy;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.intefaces.admin.diy.IDiyService;
import sparkshop.service.vo.admin.diy.DiyArticleVo;
import sparkshop.service.vo.admin.diy.DiyGoodsQueryVo;
import sparkshop.service.vo.admin.diy.DiyGoodsVo;
import sparkshop.service.vo.admin.diy.DiySaveVo;
import sparkshop.service.vo.admin.website.ArticleQueryVo;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("admin/diy")
@Tag(name = "diy管理")
public class DiyController {

    @Autowired
    IDiyService iDiyService;

    @GetMapping("/info")
    @Operation(summary = "获取diy数据")
    public AjaxResult<Map<String, String>> info() {

        return AjaxResult.success(iDiyService.getDiyInfo());
    }

    @PostMapping("/getGoodsList")
    @Operation(summary = "获取商品列表")
    public AjaxResult<List<DiyGoodsVo>> goodsList(@RequestBody DiyGoodsQueryVo diyGoodsQueryVo) {

        return AjaxResult.success(iDiyService.getGoodsList(diyGoodsQueryVo));
    }

    @GetMapping("/getArticle")
    @Operation(summary = "获取文章列表")
    public AjaxResult<List<DiyArticleVo>> articleList(ArticleQueryVo articleQueryVo) {

        return AjaxResult.success(iDiyService.getArticleList(articleQueryVo));
    }

    @PostMapping("/edit")
    @Operation(summary = "保存diy配置")
    public AjaxResult<Object>  edit(@RequestBody DiySaveVo diySaveVo) {

        iDiyService.saveDiy(diySaveVo);
        return AjaxResult.success();
    }
}