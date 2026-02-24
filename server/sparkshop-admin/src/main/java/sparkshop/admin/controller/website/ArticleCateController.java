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
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.common.core.PageResult;
import sparkshop.service.intefaces.admin.website.IArticleCateService;
import sparkshop.service.validate.admin.website.ArticleCateValidate;
import sparkshop.service.vo.admin.website.ArticleCateVo;
import sparkshop.service.vo.common.ComQueryVo;

@RequestMapping("admin/articleCate")
@RestController
@Tag(name = "文章分类管理")
public class ArticleCateController {

    @Autowired
    IArticleCateService iArticleCateService;

    @GetMapping("/index")
    @Operation(summary = "文章分类列表")
    public AjaxResult<PageResult<ArticleCateVo>> index(ComQueryVo queryVo) {

        return AjaxResult.success(iArticleCateService.getArticleCateList(queryVo));
    }

    @PostMapping("/add")
    @Operation(summary = "添加文章分类")
    public AjaxResult<Object> add(@RequestBody @Valid ArticleCateValidate validate) {

        iArticleCateService.addArticleCate(validate);
        return AjaxResult.success();
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑文章分类")
    public AjaxResult<Object> edit(@RequestBody @Valid ArticleCateValidate validate) {

        iArticleCateService.editArticleCate(validate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除文章分类")
    public AjaxResult<Object> index(Integer id) {

        iArticleCateService.delArticleCate(id);
        return AjaxResult.success();
    }
}
