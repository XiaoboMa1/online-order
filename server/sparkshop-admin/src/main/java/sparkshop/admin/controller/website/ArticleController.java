// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.website;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.website.IArticleService;
import sparkshop.service.validate.admin.website.ArticleValidate;
import sparkshop.service.vo.admin.website.ArticleQueryVo;
import sparkshop.service.vo.admin.website.ArticleVo;

@RestController
@RequestMapping("admin/article")
@Tag(name = "文章管理")
public class ArticleController {

    @Autowired
    IArticleService iArticleService;

    @GetMapping("/index")
    @Operation(summary = "文章列表")
    public AjaxResult<PageResult<ArticleVo>> index(ArticleQueryVo queryVo) {

        return AjaxResult.success(iArticleService.getArticleList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加文章")
    public AjaxResult<Object> add(@RequestBody ArticleValidate validate) {

        iArticleService.addArticle(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑文章")
    public AjaxResult<Object> edit(@RequestBody ArticleValidate validate) {

        iArticleService.editArticle(validate);
        return AjaxResult.success();
    }

    @GetMapping("/edit")
    @Operation(summary = "获取文章内容")
    public AjaxResult<ArticleVo> getInfo(Integer id) {

        ArticleVo res = iArticleService.getArticleById(id);
        return AjaxResult.success(res);
    }

    @GetMapping("/del")
    @Operation(summary = "删除文章")
    public AjaxResult<Object> del(Integer id) {

        iArticleService.delArticle(id);
        return AjaxResult.success();
    }
}
