// +----------------------------------------------------------------------
// | SparkShop 坚持做优秀的商城系统
// +----------------------------------------------------------------------
// | Copyright (c) 2022~2099 http://sparkshop.cn All rights reserved.
// +----------------------------------------------------------------------
// | Licensed ( http://www.apache.org/licenses/LICENSE-2.0 )
// +----------------------------------------------------------------------
// | Author: NickBai  <1902822973@qq.com>
// +----------------------------------------------------------------------
package sparkshop.admin.controller.goods;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sparkshop.common.core.AjaxResult;
import sparkshop.service.intefaces.admin.goods.IGoodsCateService;
import sparkshop.service.validate.admin.goods.GoodsCateAddValidate;
import sparkshop.service.validate.admin.goods.GoodsCateEditValidate;
import sparkshop.service.vo.admin.goods.GoodsCateInfoVo;
import sparkshop.service.vo.admin.goods.GoodsCateVo;

import java.util.List;

@RequestMapping("admin/goodsCate")
@RestController
@Tag(name = "商品分类管理")
public class GoodsCateController {

    @Autowired
    IGoodsCateService iGoodsCateService;

    @GetMapping("/index")
    @Operation(summary = "商品分类列表")
    public AjaxResult<List<GoodsCateVo>> index() {

        return AjaxResult.success(iGoodsCateService.getCateList());
    }

    @PostMapping("/add")
    @Operation(summary = "添加商品分类")
    public AjaxResult<Object> add(@Validated @RequestBody GoodsCateAddValidate goodsCate) {

        iGoodsCateService.addCate(goodsCate);
        return AjaxResult.success();
    }

    @GetMapping("/edit")
    @Operation(summary = "获取编辑的分类信息")
    public AjaxResult<GoodsCateInfoVo> getCateInfo(Integer id) {

        return AjaxResult.success(iGoodsCateService.getCateInfo(id));
    }

    @PostMapping("/edit")
    @Operation(summary = "编辑商品分类")
    public AjaxResult<Object> edit(@Validated @RequestBody GoodsCateEditValidate goodsCate) {

        iGoodsCateService.editCate(goodsCate);
        return AjaxResult.success();
    }

    @GetMapping("/del")
    @Operation(summary = "删除分类")
    public AjaxResult<Object> del(Integer id) {

        iGoodsCateService.delCate(id);
        return AjaxResult.success();
    }
}
