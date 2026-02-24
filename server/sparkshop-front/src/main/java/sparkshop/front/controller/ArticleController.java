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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.entity.article.Article;
import sparkshop.service.intefaces.front.article.IFrontArticleService;

@RestController
@RequestMapping("api/article")
@Tag(name = "文章接口")
public class ArticleController {

    @Autowired
    private IFrontArticleService articleService;

    @GetMapping("/detail")
    @Operation(summary = "文章详情")
    public AjaxResult<Article> getDefaultAddress(Integer id) {

        return AjaxResult.success(articleService.getArticleById(id));
    }
}
