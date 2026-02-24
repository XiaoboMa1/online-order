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
import sparkshop.service.intefaces.front.index.IFrontCategoryService;
import sparkshop.service.vo.front.category.GoodsCategoryVo;

import java.util.List;

@RestController
@RequestMapping("api/category")
@Tag(name = "商品分类接口")
public class CategoryController {

    @Autowired
    private IFrontCategoryService categoryService;

    @GetMapping("/index")
    @Operation(summary = "获取商品分类列表")
    public AjaxResult<List<GoodsCategoryVo>> index() {

        return AjaxResult.success(categoryService.getCategoryList());
    }
}
